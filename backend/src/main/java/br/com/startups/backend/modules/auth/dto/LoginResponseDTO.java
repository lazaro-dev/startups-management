package br.com.startups.backend.modules.auth.dto;

import java.time.Instant;

/** @param token enviar em {@code Authorization: Bearer <token>} até {@code expiresAt} */
public record LoginResponseDTO(String token, Instant expiresAt, UsuarioDTO user) {
}
