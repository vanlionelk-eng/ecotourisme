package com.inptic.ecotourisme.exception;

/** Exception métier : le message est affiché tel quel à l'utilisateur (en français). */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
