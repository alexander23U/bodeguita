package com.mibodeguita.api.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/** Usuario que inicia sesión en el sistema (la contraseña se guarda cifrada con BCrypt). */
@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String username;

    @Column(nullable = false, length = 100)
    private String password;

    @Column(name = "nombre_completo", nullable = false, length = 120)
    private String nombreCompleto;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Rol rol;

    @Column(nullable = false)
    private Boolean activo = true;

    /** Correo (p. ej. Gmail) para recuperar la contraseña. */
    @Column(unique = true, length = 120)
    private String email;

    /** Código de recuperación cifrado con BCrypt (nunca en texto plano). */
    @Column(name = "codigo_recuperacion", length = 100)
    private String codigoRecuperacion;

    @Column(name = "codigo_expira")
    private LocalDateTime codigoExpira;

    @Column(name = "intentos_codigo")
    private Integer intentosCodigo;

    public Usuario() { }

    public Usuario(String username, String password, String nombreCompleto, Rol rol) {
        this.username = username;
        this.password = password;
        this.nombreCompleto = nombreCompleto;
        this.rol = rol;
        this.activo = true;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }
    public Rol getRol() { return rol; }
    public void setRol(Rol rol) { this.rol = rol; }
    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getCodigoRecuperacion() { return codigoRecuperacion; }
    public void setCodigoRecuperacion(String codigoRecuperacion) { this.codigoRecuperacion = codigoRecuperacion; }
    public LocalDateTime getCodigoExpira() { return codigoExpira; }
    public void setCodigoExpira(LocalDateTime codigoExpira) { this.codigoExpira = codigoExpira; }
    public Integer getIntentosCodigo() { return intentosCodigo; }
    public void setIntentosCodigo(Integer intentosCodigo) { this.intentosCodigo = intentosCodigo; }

    /** Limpia el código de recuperación (después de usarlo o si expira). */
    public void limpiarRecuperacion() {
        this.codigoRecuperacion = null;
        this.codigoExpira = null;
        this.intentosCodigo = null;
    }
}
