package br.com.startups.backend.config;

import java.nio.charset.StandardCharsets;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.web.servlet.HandlerExceptionResolver;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

import br.com.startups.backend.modules.auth.security.SecurityProperties;
import br.com.startups.backend.modules.auth.security.UsuarioLogadoConverter;
import br.com.startups.backend.modules.relacao.Papeis;

/**
 * API sem sessão: cada requisição traz o token JWT em {@code Authorization: Bearer}.
 *
 * <ul>
 * <li>Livre: login, health e a foto das entidades (as tags {@code <img>} não enviam o token).</li>
 * <li>Leitura (GET): qualquer usuário logado.</li>
 * <li>Histórico e atendimentos: Gerente (05), Coordenador (06) e Analista (07).</li>
 * <li>Projetos, agendas e solicitações: Gerente e Coordenador.</li>
 * <li>Demais alterações (cadastros): só o Administrador do Sistema (99), que pode tudo.</li>
 * </ul>
 */
@Configuration
@EnableConfigurationProperties(SecurityProperties.class)
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            UsuarioLogadoConverter usuarioLogadoConverter,
            @Qualifier("handlerExceptionResolver") HandlerExceptionResolver exceptionResolver) throws Exception {

        // Os erros de segurança seguem o mesmo formato (ErrorResponse) dos erros da aplicação.
        AuthenticationEntryPoint unauthorized =
                (request, response, ex) -> exceptionResolver.resolveException(request, response, null, ex);
        AccessDeniedHandler forbidden =
                (request, response, ex) -> exceptionResolver.resolveException(request, response, null, ex);

        return http
                .cors(Customizer.withDefaults())
                .csrf(csrf -> csrf.disable())
                .httpBasic(basic -> basic.disable())
                .formLogin(form -> form.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/auth/login").permitAll()
                        .requestMatchers("/health", "/error").permitAll()
                        .requestMatchers(HttpMethod.GET, "/entidades/*/foto").permitAll()
                        .requestMatchers("/auth/**").authenticated()
                        .requestMatchers(HttpMethod.GET, "/**").authenticated()
                        .requestMatchers("/historicos/**", "/atendimentos/**")
                        .hasAnyAuthority(authorities(Papeis.GERENTE, Papeis.COORDENADOR, Papeis.ANALISTA))
                        .requestMatchers("/projetos/**", "/agendas/**", "/solicitacoes/**")
                        .hasAnyAuthority(authorities(Papeis.GERENTE, Papeis.COORDENADOR))
                        .anyRequest().hasAuthority(Papeis.authority(Papeis.ADMINISTRADOR_SISTEMA)))
                .oauth2ResourceServer(resourceServer -> resourceServer
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(usuarioLogadoConverter))
                        .authenticationEntryPoint(unauthorized)
                        .accessDeniedHandler(forbidden))
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(unauthorized)
                        .accessDeniedHandler(forbidden))
                .build();
    }

    /** Permissões dos papéis informados, sempre incluindo o Administrador do Sistema. */
    private static String[] authorities(int... roles) {
        String[] authorities = new String[roles.length + 1];
        authorities[0] = Papeis.authority(Papeis.ADMINISTRADOR_SISTEMA);
        for (int i = 0; i < roles.length; i++) {
            authorities[i + 1] = Papeis.authority(roles[i]);
        }
        return authorities;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public JwtEncoder jwtEncoder(SecurityProperties properties) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(secretKey(properties)));
    }

    @Bean
    public JwtDecoder jwtDecoder(SecurityProperties properties) {
        return NimbusJwtDecoder.withSecretKey(secretKey(properties)).macAlgorithm(MacAlgorithm.HS256).build();
    }

    private static SecretKey secretKey(SecurityProperties properties) {
        return new SecretKeySpec(properties.jwtSecret().getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }
}
