package com.MoonBank.Moon.user.entity;

import com.MoonBank.Moon.account.entity.MoonAc;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * entity used to create a table in database
 * <p>
 * It extends(@link UserDetails) which is helpful in spring security
 * it has 6 un-implemented methods
 */
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserInfo implements UserDetails {

    /**
     * here we just need 2 thing to register user email and password
     * if default role will be USER, if you want to be admin you need some manual
     * work or need to enter a special code during registration
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Email(message = "Email should be valid")
    private String email;
    @NotBlank
    private String password;
    @Enumerated(EnumType.STRING)
    private Roles role;
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "account_id")
    private MoonAc moonAc;

    //get all the authorities
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + this.role.name()));
    }

    @Override
    public @Nullable String getPassword() {
        return this.password;
    }

    @Override
    public String getUsername() {
        return this.email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
