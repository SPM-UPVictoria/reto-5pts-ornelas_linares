package com.ecopay.core;

public interface OperableLealtad {
    int calcularPuntosBase(double monto) throws TransaccionInvalidaException;
    int calcularBonoVIP(double monto);
    void canjearPuntosPorSaldo(int puntosACanjear) throws TransaccionInvalidaException;
}