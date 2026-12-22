package br.com.startups.backend.modules.auth.security;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configurações do login ({@code app.security.*}).
 *
 * @param jwtSecret     chave HMAC que assina os tokens: pelo menos 32 caracteres
 * @param tokenValidity tempo até o token expirar e o usuário precisar entrar de novo
 */
@ConfigurationProperties("app.security")
public record SecurityProperties(String jwtSecret, Duration tokenValidity) {

    public SecurityProperties {
        if (jwtSecret == null || jwtSecret.length() < 32) {
            throw new IllegalStateException("app.security.jwt-secret deve ter pelo menos 32 caracteres.");
        }

        if (tokenValidity == null) {
            tokenValidity = Duration.ofHours(8);
        }
    }
}
