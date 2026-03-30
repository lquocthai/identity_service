package com.example.identityservice.configuration;

import java.util.HashSet;

import com.example.identityservice.constant.PredefinedRole;
import com.example.identityservice.repository.RoleRepository;
import lombok.experimental.NonFinal;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.identityservice.entity.User;
import com.example.identityservice.entity.Role;
import com.example.identityservice.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;

@RequiredArgsConstructor // khai báo constructor cho các biến khai báo final (thay thế cho
// autowired)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Configuration
@Slf4j
// annotation giup log
public class ApplicationInitConfig {
  private PasswordEncoder passwordEncoder;
  @NonFinal
  static final String ADMIN_USER_NAME = "admin";

  @NonFinal
  static final String ADMIN_PASSWORD = "admin";
  @Bean
  // annotation giup deu kien de init cai bean len hay khong
  // bean nay chi init len khi spring.datasource.driverClassName = com.mysql.cj.jdbc.Driver
  @ConditionalOnProperty(
      prefix = "spring",
      value = "datasource.driver-class-name",
      havingValue = "com.mysql.cj.jdbc.Driver")
  ApplicationRunner applicationRunner(UserRepository userRepository, RoleRepository roleRepository) {
    log.info("init application run");
    return args -> {
      if (userRepository.findByUsername("admin").isEmpty()) {
        roleRepository.save(Role.builder()
                .name(PredefinedRole.USER_ROLE)
                .description("User role")
                .build());

        Role adminRole = roleRepository.save(Role.builder()
                .name(PredefinedRole.ADMIN_ROLE)
                .description("Admin role")
                .build());

        var roles = new HashSet<Role>();
        roles.add(adminRole);
        User user =
            User.builder()
                .username("admin")
                .password(passwordEncoder.encode("admin"))
//                                        .roles(roles)
                .build();
        userRepository.save(user);
        log.warn("admin user has been created with default password : admin, please change it");
      }
    };
  }
}
