package com.hogiabao7725.barofy.mapper;

import com.hogiabao7725.barofy.dto.auth.request.RegisterRequest;
import com.hogiabao7725.barofy.dto.auth.response.RegisterResponse;
import com.hogiabao7725.barofy.dto.user.response.UserSummaryResponse;
import com.hogiabao7725.barofy.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "passwordHash", ignore = true)
    @Mapping(target = "imageKey", ignore = true)
    @Mapping(target = "stripeCustomerId", ignore = true)
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "status", ignore = true)
    User toEntity(RegisterRequest request);

    @Mapping(target = "imageUrl", source = "imageUrl")
    RegisterResponse toResponse(User user, String imageUrl);

    @Mapping(target = "imageUrl", source = "imageUrl")
    UserSummaryResponse toSummaryResponse(User user, String imageUrl);
}
