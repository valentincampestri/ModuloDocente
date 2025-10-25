package com.campusconnect.portaldocente.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO de Pedido en la Tienda (espejo externo). No persistente.
 */
public class PedidoTienda {

    private Long id;

    private Long docenteId;

    private LocalDateTime fecha;

    private String item;

    private Integer cantidad;

    private BigDecimal precioUnitario;

    private BigDecimal total;

    private String campus;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getDocenteId() { return docenteId; }
    public void setDocenteId(Long docenteId) { this.docenteId = docenteId; }

    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }

    public String getItem() { return item; }
    public void setItem(String item) { this.item = item; }

    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }

    public BigDecimal getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(BigDecimal precioUnitario) { this.precioUnitario = precioUnitario; }

    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }

    public String getCampus() { return campus; }
    public void setCampus(String campus) { this.campus = campus; }
}
