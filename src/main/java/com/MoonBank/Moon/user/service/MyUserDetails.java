package com.MoonBank.Moon.user.service;

import com.MoonBank.Moon.user.entity.UserInfo;
import com.MoonBank.Moon.user.repository.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * implements UserDetailsService to load user-specific data
 * <p>
 * It will be used in authentication process
 * UserDetailsService has a method loadUserByUsername which is overridden here
 * to fetch user details from the database using email as username
 *
 */
@Service
public class MyUserDetails implements UserDetailsService {
    @Autowired
    private UserRepo repo;

    /**
     * Finds the user details using (username) email from repository
     *
     * @param username(email) to find the user from database
     * @return UserDetails which contains username(email) and password
     * @throws UsernameNotFoundException if user not found
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        System.out.println("Debug: Attempting to load user by username: [" + username + "]");
        UserInfo userInfo = repo.findByEmail(username).orElse(null);
        if (userInfo != null) {
            return userInfo;
        }
        throw new UsernameNotFoundException("User not found with email: " + username);
    }
}
