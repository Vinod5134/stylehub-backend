package com.stylehub.service;

import com.stylehub.entity.User;

public interface EmailService {

    void sendVerificationEmail(User user);

    void sendPasswordResetEmail(User user);

}
