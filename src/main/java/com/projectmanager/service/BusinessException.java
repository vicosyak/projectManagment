package com.projectmanager.service;

/** Порушення бізнес-правила (доступ, методологія, валідація); повідомлення призначене для користувача. */
public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public BusinessException(String message) {
        super(message);
    }
}
