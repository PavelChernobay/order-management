package org.example.orderservice.exception;

public class PasswordsDoNotMatcherException extends RuntimeException {

    public PasswordsDoNotMatcherException() {
        super("Password do no match");
    }

}
