package com.MoonBank.Moon.userTest.mapperTest;

import com.MoonBank.Moon.user.dto.UserInfoRequest;
import com.MoonBank.Moon.user.dto.UserInfoResponse;
import com.MoonBank.Moon.user.entity.Roles;
import com.MoonBank.Moon.user.entity.UserInfo;
import com.MoonBank.Moon.user.mapper.Mapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class MapperTest {

    @DisplayName("Tests for convertToResponse method")
    @Test
    void testConvertResponse(){
        UserInfo user = UserInfo.builder()
                .id(1)
                .email("praveen@gmail.com")
                .role(Roles.USER)
                .password("pra123")
                .build();
        UserInfoResponse response = Mapper.convertToResponse(user);
        assertEquals(1, response.getId());
        assertEquals("praveen@gmail.com", response.getEmail());
        assertEquals(Roles.USER, response.getRole());
    }

    @DisplayName("Tests for convertToEntity method")
    @Test
    void testConvertToEntity(){
        UserInfoRequest request = UserInfoRequest.builder()
                .email("praveen@gmail.com")
                .password("pra123")
                .role(Roles.USER)
                .build();
        UserInfo user = Mapper.convertToEntity(request);
        assertEquals("praveen@gmail.com", user.getEmail());
        assertEquals("pra123", user.getPassword());
        assertEquals(Roles.USER, user.getRole());
    }
}
