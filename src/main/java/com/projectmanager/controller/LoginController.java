package com.projectmanager.controller;

import com.projectmanager.dao.DataAccessException;
import com.projectmanager.model.User;
import com.projectmanager.service.AuthException;
import com.projectmanager.service.AuthService;
import com.projectmanager.service.InvalidDomainException;

public class LoginController {

    private final AuthService authService;
    private final LoginView view;

    public LoginController(AuthService authService, LoginView view) {
        this.authService = authService;
        this.view = view;
    }

    public void handleLoginButton(String email, String password) {
        try {
            User user = authService.login(email, password);
            view.onLoginSuccess(user);
        } catch (InvalidDomainException e) {
            view.showDomainError();
        } catch (AuthException e) {
            view.showError(e.getMessage());
        } catch (DataAccessException e) {
            view.showError("Помилка бази даних: " + e.getMessage());
        }
    }
}
