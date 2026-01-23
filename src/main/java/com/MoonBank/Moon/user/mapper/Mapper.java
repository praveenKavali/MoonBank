package com.MoonBank.Moon.user.mapper;

import com.MoonBank.Moon.user.dto.UserInfoRequest;
import com.MoonBank.Moon.user.dto.UserInfoResponse;
import com.MoonBank.Moon.user.entity.UserInfo;

//convert data between different layers
public class Mapper {
    /**
     * convert userInfo to user response
     *
     * @param userInfo that from database
     * @return UserInfoResponse
     * Convert Entity -> Response DTO
     */
    public static UserInfoResponse convertToResponse(UserInfo userInfo) {
        return UserInfoResponse.builder()
                .id(userInfo.getId())
                .email(userInfo.getEmail())
                .role(userInfo.getRole())
                .moonAc(userInfo.getMoonAc())
                .build();
    }

    /**
     * convert User input to user details
     *
     * @param request user provide that
     * @return UserInfo
     * Convert Request -> Entity
     */
    public static UserInfo convertToEntity(UserInfoRequest request) {
        return UserInfo.builder()
                .email(request.getEmail())
                .password(request.getPassword()) // raw password here
                .role(request.getRole())
                .build();
    }
}
