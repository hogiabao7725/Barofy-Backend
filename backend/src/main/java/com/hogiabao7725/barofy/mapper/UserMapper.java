package com.hogiabao7725.barofy.mapper;

import com.hogiabao7725.barofy.dto.response.UserDetailResponse;
import com.hogiabao7725.barofy.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "id", expression = "java(user.getId() != null ? user.getId().toString() : null)")
    UserDetailResponse toUserDetailResponse(User user);
}
