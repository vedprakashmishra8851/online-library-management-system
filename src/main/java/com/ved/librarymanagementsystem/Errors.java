package com.ved.librarymanagementsystem;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

final class Errors {
    static ResponseStatusException bad(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
