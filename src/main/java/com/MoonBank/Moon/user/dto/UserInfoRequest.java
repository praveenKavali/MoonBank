package com.MoonBank.Moon.user.dto;

import com.MoonBank.Moon.user.entity.Roles;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Information that user sends
 * <p>
 * user only enter email, password, and role(default will be user)
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserInfoRequest {
    //    this is the information user sends when they register for the Moon Bank.
    private String email;
    private String password;
    private Roles role;
}
