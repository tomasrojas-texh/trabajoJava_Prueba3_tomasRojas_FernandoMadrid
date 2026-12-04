package com.taller.exception;

public class RepuestoException extends Exception {

    public RepuestoException(String mensaje) {
        super(mensaje);
    }

    public RepuestoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
