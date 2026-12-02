package com.mibodeguita.api.dto;

import com.mibodeguita.api.entity.Cliente;

public record ClienteResponse(
        Long id,
        String numeroDocumento,
        String tipoDocumento,
        String nombres,
        String apellidos,
        String nombreCompleto,
        String telefono,
        String email,
        String direccion,
        boolean tieneCuenta) {

    public static ClienteResponse desde(Cliente c) {
        return new ClienteResponse(c.getId(), c.getNumeroDocumento(), c.tieneRuc() ? "RUC" : "DNI",
                c.getNombres(), c.getApellidos(), c.getNombreCompleto(),
                c.getTelefono(), c.getEmail(), c.getDireccion(), c.getUsuario() != null);
    }
}
