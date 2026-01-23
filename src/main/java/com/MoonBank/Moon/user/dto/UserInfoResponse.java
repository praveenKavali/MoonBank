package com.MoonBank.Moon.user.dto;

import com.MoonBank.Moon.account.entity.MoonAc;
import com.MoonBank.Moon.user.entity.Roles;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Information that user get
 * <p>
 * They will get id, email, role
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserInfoResponse {
    //    this the data that will be stored in the database
    private int id;
    private String email;
    private Roles role;
    private MoonAc moonAc;
}
