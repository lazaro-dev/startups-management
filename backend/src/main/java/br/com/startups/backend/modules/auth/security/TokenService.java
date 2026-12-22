package br.com.startups.backend.modules.auth.security;

import java.time.Instant;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import br.com.startups.backend.modules.entidade.entity.Entidade;

/**
 * Emite o token JWT do login. O token guarda só o código e o login; os papéis são lidos do banco a
 * cada requisição, então cancelar um papel vale na hora.
 */
@Service
public class TokenService {

    public static final String ISSUER = "startup-platform";
    public static final String LOGIN_CLAIM = "login";

    private final JwtEncoder encoder;
    private final SecurityProperties properties;

    public TokenService(JwtEncoder encoder, SecurityProperties properties) {
        this.encoder = encoder;
        this.properties = properties;
    }

    public Token issue(Entidade entidade) {
        Instant now = Instant.now();
        Instant expiresAt = now.plus(properties.tokenValidity());

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(ISSUER)
                .subject(entidade.getCode().toString())
                .claim(LOGIN_CLAIM, entidade.getLogin())
                .issuedAt(now)
                .expiresAt(expiresAt)
                .build();

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String value = encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();

        return new Token(value, expiresAt);
    }

    public record Token(String value, Instant expiresAt) {
    }
}
