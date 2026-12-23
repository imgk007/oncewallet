package com.github.gk.oncewallet.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InvalidHolderNameException extends RuntimeException {
    public InvalidHolderNameException() {
        super("Valid Holder Name is required!");
    }
}
