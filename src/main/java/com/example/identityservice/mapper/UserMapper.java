package com.example.identityservice.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import com.example.identityservice.dto.request.UserCreationRequest;
import com.example.identityservice.dto.request.UserUpdateRequest;
import com.example.identityservice.dto.response.UserResponse;
import com.example.identityservice.entity.User;

@Mapper(componentModel = "spring")
public interface UserMapper {
  User toUser(UserCreationRequest request);

  // @MappingTarget là map data request vào user
  @Mapping(target = "roles", ignore = true)
  void updateUser(@MappingTarget User user, UserUpdateRequest request);

  // mapstuct ho trợ mapping các field khong dóng nhau
  // ví dụ cho source la firstname thành lastname
  //    @Mapping(source = "firstname",target = "lastname");
  // ignore field
  UserResponse toUserResponse(User user);
}
