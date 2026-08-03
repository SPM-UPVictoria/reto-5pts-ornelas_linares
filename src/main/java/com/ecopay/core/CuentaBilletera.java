package com.ecopay.core;

public class CuentaBilletera extends CuentaBase implements OperableLealtad {
    private int puntosLealtad;

    public CuentaBilletera(String numeroCuenta, String titular, double saldoInicial, int puntosIniciales) 
            throws TransaccionInvalidaException {
        super(numeroCuenta, titular, saldoInicial);
        if (puntosIniciales < 0) {
            throw new TransaccionInvalidaException("Los puntos iniciales no pueden ser negativos.");
        }
        this.puntosLealtad = puntosIniciales;
    }

    @Override
    public void depositar(double monto) throws TransaccionInvalidaException {
        if (monto <= 0.0) {
            throw new TransaccionInvalidaException("El monto a depositar debe ser mayor a cero.");
        }
        this.saldo += monto;
    }

    @Override
    public void retirar(double monto) throws TransaccionInvalidaException {
        if (monto <= 0.0) {
            throw new TransaccionInvalidaException("El monto a retirar debe ser mayor a cero.");
        }
        if (monto > this.saldo) {
            throw new TransaccionInvalidaException("Saldo insuficiente.");
        }
        this.saldo -= monto;
    }

    @Override
    public int calcularPuntosBase(double monto) throws TransaccionInvalidaException {
        if (monto <= 0.0) {
            throw new TransaccionInvalidaException("El monto debe ser mayor a cero.");
        }
        return (int) (monto / 10.0);
    }

    @Override
    public int calcularBonoVIP(double monto) {
        return (monto >= 1000.0) ? 50 : 0;
    }

    public void realizarCompra(double monto) throws TransaccionInvalidaException {
        retirar(monto);
        int base = calcularPuntosBase(monto);
        int vip = calcularBonoVIP(monto);
        this.puntosLealtad += (base + vip);
    }

    public void transferir(CuentaBase cuentaDestino, double monto) throws TransaccionInvalidaException {
        if (cuentaDestino == null) {
            throw new TransaccionInvalidaException("La cuenta destino no existe.");
        }
        if (this == cuentaDestino) {
            throw new TransaccionInvalidaException("No se permite auto-transferencia.");
        }
        this.retirar(monto);
        cuentaDestino.depositar(monto);
    }

    @Override
    public void canjearPuntosPorSaldo(int puntosACanjear) throws TransaccionInvalidaException {
        if (puntosACanjear <= 0) {
            throw new TransaccionInvalidaException("Cantidad de puntos invalida.");
        }
        if (puntosACanjear % 10 != 0) {
            throw new TransaccionInvalidaException("El canje debe ser en múltiplos de 10.");
        }
        if (puntosACanjear > this.puntosLealtad) {
            throw new TransaccionInvalidaException("Puntos insuficientes.");
        }

        double abono = puntosACanjear / 10.0;
        this.puntosLealtad -= puntosACanjear;
        this.saldo += abono;
    }

    public int getPuntosLealtad() {
        return puntosLealtad;
    }
}