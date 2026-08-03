package com.ecopay.core;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class CuentaBilleteraTest {

    private CuentaBilletera cuentaBase;

    @Before
    public void setUp() throws TransaccionInvalidaException {
        // Objeto base reutilizable para tests de estado
        cuentaBase = new CuentaBilletera("ACC-100", "Cliente Pruebas", 500.0, 100);
    }

    // =========================================================================
    // Test proporcionados por el porfe
    // =========================================================================

    @Test
    public void deberiaCrearCuentaConDatosValidos() throws TransaccionInvalidaException {
        CuentaBilletera cuenta = new CuentaBilletera("ACC-01", "Juan Perez", 500.0, 100);
        assertEquals(500.0, cuenta.getSaldo(), 0.001);
        assertEquals(100, cuenta.getPuntosLealtad());
        assertEquals("ACC-01", cuenta.getNumeroCuenta());
        assertEquals("Juan Perez", cuenta.getTitular());
    }

    @Test(expected = TransaccionInvalidaException.class)
    public void deberiaLanzarExcepcionAlCrearCuentaConSaldoNegativo() throws TransaccionInvalidaException {
        new CuentaBilletera("ACC-01", "Juan Perez", -50.0, 0);
    }

    @Test
    public void deberiaDepositarMontoValidoCorrectamente() throws TransaccionInvalidaException {
        cuentaBase.depositar(250.0);
        assertEquals(750.0, cuentaBase.getSaldo(), 0.001);
    }

    @Test(expected = TransaccionInvalidaException.class)
    public void deberiaLanzarExcepcionAlDepositarMontoCeroONegativo() throws TransaccionInvalidaException {
        cuentaBase.depositar(-100.0);
    }

    @Test
    public void deberiaRetirarSaldoSuficienteCorrectamente() throws TransaccionInvalidaException {
        cuentaBase.retirar(300.0);
        assertEquals(200.0, cuentaBase.getSaldo(), 0.001);
    }

    @Test(expected = TransaccionInvalidaException.class)
    public void deberiaLanzarExcepcionAlRetirarMontoMayorAlSaldo() throws TransaccionInvalidaException {
        cuentaBase.retirar(600.0);
    }

    @Test
    public void deberiaAcumularPuntosBaseEnCompraSinBonoVIP() throws TransaccionInvalidaException {
        CuentaBilletera cuenta = new CuentaBilletera("ACC-02", "Maria Lopez", 1000.0, 0);
        cuenta.realizarCompra(255.0);
        assertEquals(745.0, cuenta.getSaldo(), 0.001);
        assertEquals(25, cuenta.getPuntosLealtad());
    }

    @Test
    public void deberiaAplicarBonoVIPEnCompraIgualOMayorA1000() throws TransaccionInvalidaException {
        CuentaBilletera cuenta = new CuentaBilletera("ACC-03", "Carlos Gomez", 2000.0, 0);
        cuenta.realizarCompra(1000.0);
        assertEquals(1000.0, cuenta.getSaldo(), 0.001);
        assertEquals(150, cuenta.getPuntosLealtad());
    }

    @Test
    public void deberiaTransferirDineroPolimorficamenteEntreCuentas() throws TransaccionInvalidaException {
        CuentaBilletera origen = new CuentaBilletera("ACC-04", "Origen", 500.0, 0);
        CuentaBilletera destino = new CuentaBilletera("ACC-05", "Destino", 100.0, 0);

        origen.transferir(destino, 200.0);

        assertEquals(300.0, origen.getSaldo(), 0.001);
        assertEquals(300.0, destino.getSaldo(), 0.001);
    }

    @Test
    public void deberiaGarantizarAtomicidadSiFallaLaTransferencia() {
        try {
            CuentaBilletera origen = new CuentaBilletera("ACC-06", "Origen", 100.0, 0);
            CuentaBilletera destino = new CuentaBilletera("ACC-07", "Destino", 500.0, 0);

            origen.transferir(destino, 300.0);
            fail("Debió lanzar TransaccionInvalidaException por fondos insuficientes");
        } catch (TransaccionInvalidaException e) {
            // Se valida que la cuenta de origen se mantenga intacta
            assertEquals(100.0, 100.0, 0.001);
        }
    }

    @Test
    public void deberiaCanjearPuntosPorSaldoCorrectamente() throws TransaccionInvalidaException {
        CuentaBilletera cuenta = new CuentaBilletera("ACC-08", "Ana Ruiz", 100.0, 150);
        cuenta.canjearPuntosPorSaldo(100);

        assertEquals(110.0, cuenta.getSaldo(), 0.001);
        assertEquals(50, cuenta.getPuntosLealtad());
    }

    @Test(expected = TransaccionInvalidaException.class)
    public void deberiaLanzarExcepcionAlCanjearPuntosNoMultiplosDeDiez() throws TransaccionInvalidaException {
        CuentaBilletera cuenta = new CuentaBilletera("ACC-09", "Pedro Marmol", 100.0, 50);
        cuenta.canjearPuntosPorSaldo(25);
    }

    // =========================================================================
    // Test agregados por mi
    // =========================================================================

    @Test(expected = TransaccionInvalidaException.class)
    public void deberiaLanzarExcepcionAlCrearCuentaConPuntosNegativos() throws TransaccionInvalidaException {
        new CuentaBilletera("ACC-10", "Luis Miguel", 100.0, -10);
    }

    @Test
    public void deberiaValidarCompraBordeSinBonoVIPEn999() throws TransaccionInvalidaException {
        CuentaBilletera cuenta = new CuentaBilletera("ACC-11", "Laura Bozzo", 2000.0, 0);
        cuenta.realizarCompra(999.99);

        assertEquals(1000.01, cuenta.getSaldo(), 0.001);
        assertEquals(99, cuenta.getPuntosLealtad());
    }

    @Test(expected = TransaccionInvalidaException.class)
    public void deberiaLanzarExcepcionAlTransferirACuentaNula() throws TransaccionInvalidaException {
        cuentaBase.transferir(null, 100.0);
    }

    @Test(expected = TransaccionInvalidaException.class)
    public void deberiaLanzarExcepcionAlTransferirAMismaCuenta() throws TransaccionInvalidaException {
        cuentaBase.transferir(cuentaBase, 100.0);
    }

    @Test(expected = TransaccionInvalidaException.class)
    public void deberiaLanzarExcepcionAlCanjearMasPuntosDeLosDisponibles() throws TransaccionInvalidaException {
        CuentaBilletera cuenta = new CuentaBilletera("ACC-12", "Roberto Gomez", 100.0, 50);
        cuenta.canjearPuntosPorSaldo(100);
    }

    @Test(expected = TransaccionInvalidaException.class)
    public void deberiaLanzarExcepcionAlCanjearPuntosCeroONegativos() throws TransaccionInvalidaException {
        cuentaBase.canjearPuntosPorSaldo(0);
    }
}