package com.MoonBank.Moon.user.entity;

/**
 * Roles for user
 * <p>
 * admin - can Get, Post, Update, Delete, GetAllUsers(only extra authority)
 * user - can Get, Post, Update, Delete
 */
public enum Roles {
    // here we define 2 roles, two has same authorities except admin can see all users
    ADMIN,
    USER;
}
