package com.ecopay.core;

public class TransaccionInvalidaException extends Exception {
    public TransaccionInvalidaException(String mensaje) {
        super(mensaje);
    }
}