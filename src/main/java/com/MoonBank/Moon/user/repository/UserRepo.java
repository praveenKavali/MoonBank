package com.MoonBank.Moon.user.repository;

import com.MoonBank.Moon.user.entity.UserInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

//it will make changes in database for user entity
@Repository
public interface UserRepo extends JpaRepository<UserInfo, Integer> {
    /**
     * Finds user by email
     *
     * @param email to search in database
     * @return user details
     */
    Optional<UserInfo> findByEmail(String email);
}
