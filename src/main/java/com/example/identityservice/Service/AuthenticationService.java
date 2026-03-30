package com.example.identityservice.Service;

import java.text.ParseException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.StringJoiner;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import com.example.identityservice.Exception.AppException;
import com.example.identityservice.Exception.ErrorCode;
import com.example.identityservice.dto.request.AuthenticationRequest;
import com.example.identityservice.dto.request.IntrospectRequest;
import com.example.identityservice.dto.request.LogoutRequest;
import com.example.identityservice.dto.request.RefreshRequest;
import com.example.identityservice.dto.response.AuthenticationResponse;
import com.example.identityservice.dto.response.IntrospectResponse;
import com.example.identityservice.entity.InvalidateToken;
import com.example.identityservice.entity.User;
import com.example.identityservice.repository.InvalidateTokenRepository;
import com.example.identityservice.repository.UserRepository;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthenticationService {
  UserRepository userRepository;
  InvalidateTokenRepository invalidateTokenRepository;

  @NonFinal
  @Value("${jwt.signerKey}")
  protected String SIGNER_KEY;

  @NonFinal
  @Value("${jwt.valid-duration}")
  protected long VALID_DURATION;

  @NonFinal
  @Value("${jwt.refreshable-duration}")
  protected long REFRESHABLE_DURATION;

  public IntrospectResponse introspect(IntrospectRequest request)
      throws JOSEException, ParseException {
    var token = request.getToken();
    boolean isValid = true;

    try {
      verifyToken(token, false);
      // kiểm tra đúng token và còn thời hạn hay k va da logout chua
    } catch (AppException e) {
      isValid = false;
    }
    return IntrospectResponse.builder().valid(isValid).build();
  }

  public AuthenticationResponse authenticate(AuthenticationRequest request) {
    log.info("SignKey : {}", SIGNER_KEY);
    var user =
        userRepository
            .findByUsername(request.getUsername())
            .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));
    PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(10);
    // mã hóa plaintext để so sánh pass
    boolean authenticated = passwordEncoder.matches(request.getPassword(), user.getPassword());

    if (!authenticated) throw new AppException(ErrorCode.UNAUTHENTICATED);
    //        thêm thư viện token
    var token = generateToken(user);
    return AuthenticationResponse.builder().token(token).authenticated(true).build();
  }

  // logout
  public void logout(LogoutRequest request) throws ParseException, JOSEException {
    try {
      var signToken = verifyToken(request.getToken(), true);
      // lay id token ra tu token
      String jit = signToken.getJWTClaimsSet().getJWTID();
      Date expiryTime = signToken.getJWTClaimsSet().getExpirationTime();

      InvalidateToken invalidateToken =
          InvalidateToken.builder().id(jit).expiryTime(expiryTime).build();
      invalidateTokenRepository.save(invalidateToken);
    } catch (AppException e) {
      log.info("token already expired");
    }
  }

  // refresh token
  public AuthenticationResponse refreshToken(RefreshRequest request)
      throws ParseException, JOSEException {
    // kieem tra hieu luc token
    var signedJwt = verifyToken(request.getToken(), true);

    var jit = signedJwt.getJWTClaimsSet().getJWTID();
    var expiryTime = signedJwt.getJWTClaimsSet().getExpirationTime();
    InvalidateToken invalidateToken =
        InvalidateToken.builder().id(jit).expiryTime(expiryTime).build();
    invalidateTokenRepository.save(invalidateToken);
    // lay thong tin username user
    var username = signedJwt.getJWTClaimsSet().getSubject();
    var user =
        userRepository
            .findByUsername(username)
            .orElseThrow(() -> new AppException(ErrorCode.UNAUTHENTICATED));
    // tao lai token tu thong tin user lay dc va tra ve token refresh
    var token = generateToken(user);
    return AuthenticationResponse.builder().token(token).authenticated(true).build();
  }

  private SignedJWT verifyToken(String token, boolean isRefresh)
      throws JOSEException, ParseException {
    JWSVerifier verifier = new MACVerifier(SIGNER_KEY.getBytes());

    SignedJWT signedJWT = SignedJWT.parse(token);
    // xem token này hết hạn hay chưa
    Date expiryTime =
        (isRefresh)
            ? new Date(
                signedJWT
                    .getJWTClaimsSet()
                    .getIssueTime()
                    .toInstant()
                    .plus(REFRESHABLE_DURATION, ChronoUnit.SECONDS)
                    .toEpochMilli())
            : signedJWT.getJWTClaimsSet().getExpirationTime();
    // trả về true false nếu token dc xác thực đúng
    var verified = signedJWT.verify(verifier);
    // if token k dc verify thi tra ve unauthenticated
    if (!(verified && expiryTime.after(new Date())))
      throw new AppException(ErrorCode.UNAUTHENTICATED);
    // check neu co id token nam trong invalidateToken thi token do da logout nen quang ra
    // unauthenticated
    if (invalidateTokenRepository.existsById(signedJWT.getJWTClaimsSet().getJWTID()))
      throw new AppException(ErrorCode.UNAUTHENTICATED);
    // tra ve thong tin token de cho viec logout
    return signedJWT;
  }

  // tạo token
  private String generateToken(User user) {
    log.info("user : {}", user.getRoles());
    // header chứa thuật toán dùng
    // build header
    JWSHeader header = new JWSHeader(JWSAlgorithm.HS512);
    //        data trong body gọi là claim ,body gửi đi trong token
    // build payload = claimsset = username , issue, thời gian issue, tg hết hạn
    JWTClaimsSet jwtClaimsSet =
        new JWTClaimsSet.Builder()
            .subject(user.getUsername())
            // issue cho bt ai là người issue thuongwf  là mình hay là domain
            .issuer("thaidui.com")
            // thời gian issua
            .issueTime(new Date())
            // đến thời gian này
            .expirationTime(
                new Date(Instant.now().plus(VALID_DURATION, ChronoUnit.SECONDS).toEpochMilli()))
            .jwtID(UUID.randomUUID().toString())
            //                claim có thể là userid nếu cần
            // claim scope chứa danh sách role
            .claim("scope", buildScrope(user))
            .build();

    // tạo payload
    Payload payload = new Payload(jwtClaimsSet.toJSONObject());
    JWSObject jwsObject = new JWSObject(header, payload);
    //        kí token
    try {
      jwsObject.sign(new MACSigner(SIGNER_KEY.getBytes()));
      return jwsObject.serialize();
    } catch (JOSEException e) {
      log.error("can not create token", e);
      throw new RuntimeException(e);
    }
  }

  private String buildScrope(User user) {
    // stringjoiner để nối chuỗi bằng delimiter
    StringJoiner stringJoiner = new StringJoiner(" ");

    if (!CollectionUtils.isEmpty(user.getRoles()))
      user.getRoles()
          .forEach(
              role -> {
                stringJoiner.add("ROLE_" + role.getName());
                if (!CollectionUtils.isEmpty(role.getPermissions()))
                  role.getPermissions()
                      .forEach(permission -> stringJoiner.add(permission.getName()));
              });
    return stringJoiner.toString();
  }
}
