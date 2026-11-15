package com.projectmanager.controller;

import com.projectmanager.model.User;

public interface LoginView {
    void onLoginSuccess(User user);
    void showDomainError();
    void showError(String message);
}
