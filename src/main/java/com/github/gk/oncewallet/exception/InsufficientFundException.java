package com.github.gk.oncewallet.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.UNPROCESSABLE_CONTENT)
public class InsufficientFundException extends RuntimeException {
    public InsufficientFundException() {
        super("Insufficient fund, please check amount before transferring");
    }
}
