package com.mibodeguita.api.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Venta (cabecera del comprobante). Sus detalles se guardan en cascada.
 */
@Entity
@Table(name = "ventas",
       uniqueConstraints = @UniqueConstraint(name = "uk_venta_serie_numero", columnNames = {"serie", "numero"}))
@NamedQueries({
    @NamedQuery(
        name = "Venta.buscarPorCliente",
        query = "SELECT v FROM Venta v WHERE v.cliente.id = :clienteId ORDER BY v.fecha DESC"
    ),
    @NamedQuery(
        name = "Venta.buscarPorVendedor",
        query = "SELECT v FROM Venta v WHERE v.usuario.username = :username ORDER BY v.fecha DESC"
    )
})
public class Venta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_comprobante", nullable = false, length = 10)
    private TipoComprobante tipoComprobante;

    /** Serie del comprobante: B001 (boleta), F001 (factura), T001 (ticket). */
    @Column(nullable = false, length = 4)
    private String serie;

    /** Número correlativo dentro de la serie. */
    @Column(nullable = false)
    private Integer numero;

    @Column(nullable = false)
    private LocalDateTime fecha;

    /** Puede ser null en ventas rápidas (ticket o boleta menor a S/ 700). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    /** Vendedor que registró la venta. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    /** Valor de venta sin IGV. */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal = BigDecimal.ZERO;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal igv = BigDecimal.ZERO;

    /** Importe total (incluye IGV). */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal total = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private EstadoVenta estado = EstadoVenta.REGISTRADA;

    @OneToMany(mappedBy = "venta", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetalleVenta> detalles = new ArrayList<>();

    @PrePersist
    void alRegistrar() {
        if (this.fecha == null) this.fecha = LocalDateTime.now();
        if (this.estado == null) this.estado = EstadoVenta.REGISTRADA;
    }

    /** Mantiene sincronizados ambos lados de la relación. */
    public void agregarDetalle(DetalleVenta detalle) {
        detalle.setVenta(this);
        this.detalles.add(detalle);
    }

    public String getNumeroComprobante() {
        return serie + "-" + String.format("%08d", numero);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public TipoComprobante getTipoComprobante() { return tipoComprobante; }
    public void setTipoComprobante(TipoComprobante tipoComprobante) { this.tipoComprobante = tipoComprobante; }
    public String getSerie() { return serie; }
    public void setSerie(String serie) { this.serie = serie; }
    public Integer getNumero() { return numero; }
    public void setNumero(Integer numero) { this.numero = numero; }
    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }
    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
    public BigDecimal getIgv() { return igv; }
    public void setIgv(BigDecimal igv) { this.igv = igv; }
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }
    public EstadoVenta getEstado() { return estado; }
    public void setEstado(EstadoVenta estado) { this.estado = estado; }
    public List<DetalleVenta> getDetalles() { return detalles; }
}
