package com.pe.automotriz_helene_back.exeption;

public class FacialRecognitionException extends RuntimeException{

    public FacialRecognitionException(String message) {
        super(message);
    }

    public FacialRecognitionException(String message, Throwable cause) {
        super(message, cause);
    }

}
