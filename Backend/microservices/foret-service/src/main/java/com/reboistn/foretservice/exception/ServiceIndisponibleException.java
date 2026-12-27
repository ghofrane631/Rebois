package com.reboistn.foretservice.exception;

/** Un autre microservice ne répond pas : traduit en 503 par GlobalExceptionHandler. */
public class ServiceIndisponibleException extends RuntimeException {

    public ServiceIndisponibleException(String message) {
        super(message);
    }
}
