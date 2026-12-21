package tn.reboistn.user.exception;

import org.springframework.http.HttpStatus;

/** Erreur métier avec son code HTTP (400, 404, 409). */
public class ApiException extends RuntimeException {

    private final HttpStatus status;

    public ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
