package com.mibodeguita.api.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Producto del minimarket.
 *
 * NAMED QUERIES (JPQL con nombre): se declaran sobre la entidad y Spring Data
 * las enlaza con el método del repositorio que tenga el mismo nombre.
 */
@Entity
@Table(name = "productos")
@NamedQueries({
    @NamedQuery(
        name = "Producto.buscarPorCategoria",
        query = "SELECT p FROM Producto p WHERE p.categoria.id = :categoriaId AND p.activo = true ORDER BY p.nombre"
    ),
    @NamedQuery(
        name = "Producto.buscarPorRangoDePrecio",
        query = "SELECT p FROM Producto p WHERE p.precio BETWEEN :minimo AND :maximo AND p.activo = true ORDER BY p.precio"
    )
})
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Código interno o de barras (único). */
    @Column(nullable = false, unique = true, length = 30)
    private String codigo;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(length = 255)
    private String descripcion;

    /** Precio de venta al público (incluye IGV). */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;

    /** Precio de oferta (opcional). Si existe, es el que se cobra. */
    @Column(name = "precio_oferta", precision = 10, scale = 2)
    private BigDecimal precioOferta;

    @Column(nullable = false)
    private Integer stock;

    /** Cuando el stock llega a este valor se debe reponer. */
    @Column(name = "stock_minimo", nullable = false)
    private Integer stockMinimo;

    @Column(nullable = false)
    private Boolean activo = true;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    @Column(name = "fecha_registro", nullable = false, updatable = false)
    private LocalDateTime fechaRegistro;

    /** Nombre del archivo de la foto guardada en la carpeta uploads/productos. */
    @Column(length = 120)
    private String imagen;

    @PrePersist
    void alRegistrar() {
        this.fechaRegistro = LocalDateTime.now();
        if (this.activo == null) this.activo = true;
    }

    /** Regla de negocio de la propia entidad. */
    public boolean isStockBajo() {
        return stock != null && stockMinimo != null && stock <= stockMinimo;
    }

    public boolean tieneOferta() {
        return precioOferta != null && precio != null && precioOferta.compareTo(precio) < 0;
    }

    /** Precio que realmente se cobra (oferta si la hay). */
    public BigDecimal getPrecioFinal() {
        return tieneOferta() ? precioOferta : precio;
    }

    /** Porcentaje de descuento redondeado (ej. 15 = -15%). */
    public int getPorcentajeDescuento() {
        if (!tieneOferta()) return 0;
        return BigDecimal.ONE.subtract(precioOferta.divide(precio, 4, java.math.RoundingMode.HALF_UP))
                .multiply(BigDecimal.valueOf(100)).setScale(0, java.math.RoundingMode.HALF_UP).intValue();
    }

    public Producto() { }

    public Producto(String codigo, String nombre, String descripcion, BigDecimal precio,
                    Integer stock, Integer stockMinimo, Categoria categoria) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precio = precio;
        this.stock = stock;
        this.stockMinimo = stockMinimo;
        this.categoria = categoria;
        this.activo = true;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { this.precio = precio; }
    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }
    public Integer getStockMinimo() { return stockMinimo; }
    public void setStockMinimo(Integer stockMinimo) { this.stockMinimo = stockMinimo; }
    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }
    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }
    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public BigDecimal getPrecioOferta() { return precioOferta; }
    public void setPrecioOferta(BigDecimal precioOferta) { this.precioOferta = precioOferta; }
    public String getImagen() { return imagen; }
    public void setImagen(String imagen) { this.imagen = imagen; }
}
