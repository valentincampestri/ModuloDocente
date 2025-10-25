package com.campusconnect.portaldocente.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Usuario del sistema.
 */
@Entity
@Table(name = "usuarios")
public class Usuario {

    /** Identificador externo del docente (provenido por Core/Auth). */
    @Id
    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    /** Correo electrónico institucional. */
    @NotNull
    @Email
    @Size(max = 255)
    @Column(name = "email", nullable = false, length = 255, unique = true)
    private String email;

    /** Nombre completo. */
    @NotNull
    @Size(min = 1, max = 255)
    @Column(name = "nombre", nullable = false, length = 255)
    private String nombre;

    /** Estado de activación del docente. */
    @Column(name = "activo", nullable = false)
    private boolean activo;

    @Column(name = "password")
    private String password;

    @Column(name = "dni", nullable = false)
    private int dni;

    @Column(name = "rol_Usuario" )
    private String rolUsuario;

    public Long getUserId() { return usuarioId; }
    public void setDocenteId(Long userId) { this.usuarioId = userId; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRolUsuario() { return rolUsuario; }
    public void setRolUsuario(String rolUsuario) { this.rolUsuario = rolUsuario; }

    public int getDni() { return dni; }
    public void setDni(int dni) { this.dni = dni; }
}
