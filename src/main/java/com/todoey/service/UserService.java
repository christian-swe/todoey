package com.todoey.service;

import com.todoey.model.User;

/**
 * UserService interface — defines user management operations.
 * Implemented by UserServiceImpl.
 */
public interface UserService {

    /**
     * Registers a new user. Encodes the password with BCrypt before saving.
     * Throws an exception if username or email is already taken.
     */
    void registerUser(String username, String email, String password);

    /**
     * Finds a user by username. Used by controllers to get the current user entity.
     */
    User findByUsername(String username);

    /**
     * Returns true if a username is already registered.
     */
    boolean usernameExists(String username);

    /**
     * Returns true if an email is already registered.
     */
    boolean emailExists(String email);
}
