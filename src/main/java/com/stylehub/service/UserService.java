package com.stylehub.service;

import java.util.List;
import java.util.Optional;

import com.stylehub.entity.User;


public interface UserService {


    User saveUser(User user);


    Optional<User> getUserById(Long id);


    Optional<User> getUserByEmail(String email);


    List<User> getAllUsers();


    void deleteUser(Long id);


    boolean existsByEmail(String email);


    boolean existsByPhoneNumber(String phoneNumber);


}