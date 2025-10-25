package com.campusconnect.portaldocente.domain.ports.billetera;

import java.math.BigDecimal;

/**
 * Puerto para gestión de billetera/cuenta (saldo, cargas).
 * Por ahora mock local; en futuro integración con servicio de billetera.
 */
public interface CuentaPort {

    /**
     * Obtiene el saldo de la cuenta del docente.
     */
    BigDecimal obtenerSaldo(Long docenteId);

    /**
     * Realiza una recarga de saldo.
     */
    void recargarSaldo(Long docenteId, BigDecimal monto);
}
