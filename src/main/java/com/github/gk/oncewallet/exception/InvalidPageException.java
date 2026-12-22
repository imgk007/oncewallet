package com.github.gk.oncewallet.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InvalidPageException extends RuntimeException {
  public InvalidPageException(int page) {
    super("Page must be 0 or more, received: " + page);
  }
}
