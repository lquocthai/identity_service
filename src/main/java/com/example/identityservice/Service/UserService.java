package com.example.identityservice.Service;

import java.util.HashSet;
import java.util.List;

import com.example.identityservice.constant.PredefinedRole;
import com.example.identityservice.entity.Role;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PostAuthorize;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.identityservice.Exception.AppException;
import com.example.identityservice.Exception.ErrorCode;
import com.example.identityservice.dto.request.UserCreationRequest;
import com.example.identityservice.dto.request.UserUpdateRequest;
import com.example.identityservice.dto.response.UserResponse;
import com.example.identityservice.entity.User;
import com.example.identityservice.mapper.UserMapper;
import com.example.identityservice.repository.RoleRepository;
import com.example.identityservice.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;

// thường service không trả về entity cho controller mà trả về dto khác
// (bởi vì chúng ta có thể chỉ muốn trả về một số obj nhất định không phải trả về hết 1 entity)
// vd chỉ trả tường tên id của user khng trả về cả entity có cả password
// nên tạo thêm response trong dto
// service gọi tới repository
@Service
@RequiredArgsConstructor // khai báo constructor cho các biến khai báo final (thay thế cho
// autowired)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class UserService {
  UserRepository userRepository;
  RoleRepository roleRepository;
  UserMapper userMapper;
  PasswordEncoder passwordEncoder;

  public UserResponse createRequest(UserCreationRequest request) {
    log.info("Service : create user");
    // concurrent (xu li neu co nhiu request tao user cung mot luc thi lieu condition check username
    // con dung hay khong)
    // cai JMeter de test (gia lap concurrent request den server )
    // da xu li concurrent roi nen khong can thiet check nua nen comment di
//    if (userRepository.existsByUsername(request.getUsername()))
//      throw new AppException(ErrorCode.USER_EXISTED);
    //        if(userRepository.existsByUsername(request.getUsername()))
    //            throw new RuntimeException("ErrorCode.USER_EXISTED"); -> với những exception này
    // thì sẽ rơi vào exception chu biết
    // exception tự viết
    // mapstuct
    User user = userMapper.toUser(request);
    // ma hoa bycrypt password
    user.setPassword(passwordEncoder.encode(user.getPassword()));
    // hashset implement set
    HashSet<Role> roles = new HashSet<>();
    roleRepository.findById(PredefinedRole.USER_ROLE).ifPresent(roles::add);
    user.setRoles(roles);
    try{
      user = userRepository.save(user);
    } catch (DataIntegrityViolationException e) {
      throw new AppException(ErrorCode.USER_EXISTED);
    }
    return userMapper.toUserResponse(userRepository.save(user));
  }

  @PreAuthorize("hasRole('ADMIN')")
  // có thể dùng hasAuthority khác vs hasRole là hasRole phải có ROLE_ trước ví dụ ROLE_ADMIN
  // annotation phân quyền => trc luc goi ham nay phai co role la admin
  // PreAuthorize sử dụng nhiều hơn
  public List<UserResponse> getAllUsers() {
    log.info("In method getUsers");
    return userRepository.findAll().stream().map(userMapper::toUserResponse).toList();
  }

  // kiểm tra đúng user mình đang đăng nhập thì cho phép nó trả về k thì chặn lại
  @PostAuthorize("returnObject.username == authentication.name")
  // method này dc gọi sau đó mới kiểm tra role admin nếu k có thì k trả về
  // => kiểm tra sau khi method thực hiên xong nếu thỏa thì mới trả về neeus k thỏa thì sẽ chặn lại
  public UserResponse getUserById(String id) {
    log.info("In method getUserById");
    return userMapper.toUserResponse(
        userRepository.findById(id).orElseThrow(() -> new RuntimeException("User not found")));
  }

  //  SecurityContextHolder lay thong tin dang nhap
  public UserResponse getMyInfo() {
    var context = SecurityContextHolder.getContext();
    String name = context.getAuthentication().getName();
    User user =
        userRepository
            .findByUsername(name)
            .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));
    return userMapper.toUserResponse(user);
  }

  public UserResponse updateUser(String userId, UserUpdateRequest request) {
    User user =
        userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
    userMapper.updateUser(user, request);
    user.setPassword(passwordEncoder.encode(user.getPassword()));
    var roles = roleRepository.findAllById(request.getRoles());
    user.setRoles(new HashSet<>(roles));
    return userMapper.toUserResponse(userRepository.save(user));
    // tạo hay update hay xóa thì save repository lại
  }

  public void deleteUser(String userId) {
    if (!userRepository.existsById(userId)) throw new AppException(ErrorCode.USER_NOT_EXISTED);
    userRepository.deleteById(userId);
  }
}
