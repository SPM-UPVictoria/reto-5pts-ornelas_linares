package com.ecopay.core;

public abstract class CuentaBase {
    protected String numeroCuenta;
    protected String titular;
    protected double saldo;

    public CuentaBase(String numeroCuenta, String titular, double saldoInicial) throws TransaccionInvalidaException {
        if (saldoInicial < 0.0) {
            throw new TransaccionInvalidaException("El saldo inicial no puede ser negativo.");
        }
        this.numeroCuenta = numeroCuenta;
        this.titular = titular;
        this.saldo = saldoInicial;
    }

    public abstract void depositar(double monto) throws TransaccionInvalidaException;
    public abstract void retirar(double monto) throws TransaccionInvalidaException;

    public String getNumeroCuenta() { return numeroCuenta; }
    public String getTitular() { return titular; }
    public double getSaldo() { return saldo; }
}