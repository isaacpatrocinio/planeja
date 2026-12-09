package br.com.isaacpatrocinio.planeja_api.dominio.usuario.dto;

public record AuthResponse(
        String token,
        String tipo,
        Long expiraEm,
        String nomeUsuario
) {
}