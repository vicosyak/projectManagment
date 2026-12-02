package com.projectmanager.service;

import com.projectmanager.model.User;

public class InvalidDomainException extends AuthException {

    private static final long serialVersionUID = 1L;

    public InvalidDomainException() {
        super("Доступ дозволено лише для корпоративних акаунтів @" + User.CORPORATE_DOMAIN);
    }
}
