package com.stylehub.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.stylehub.entity.User;
import com.stylehub.repository.UserRepository;
import com.stylehub.service.UserService;

import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {


    private final UserRepository userRepository;


    @Override
    public User saveUser(User user) {

        return userRepository.save(user);
    }


    @Override
    public Optional<User> getUserById(Long id) {

        return userRepository.findById(id);
    }


    @Override
    public Optional<User> getUserByEmail(String email) {

        return userRepository.findByEmail(email);
    }


    @Override
    public List<User> getAllUsers() {

        return userRepository.findAll();
    }


    @Override
    public void deleteUser(Long id) {

        userRepository.deleteById(id);
    }


    @Override
    public boolean existsByEmail(String email) {

        return userRepository.existsByEmail(email);
    }


    @Override
    public boolean existsByPhoneNumber(String phoneNumber) {

        return userRepository.existsByPhoneNumber(phoneNumber);
    }

}