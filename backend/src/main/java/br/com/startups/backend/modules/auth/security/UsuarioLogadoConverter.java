package br.com.startups.backend.modules.auth.security;

import java.util.List;
import java.util.Set;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.stereotype.Component;

import br.com.startups.backend.modules.entidade.repository.EntidadeRelacaoRepository;
import br.com.startups.backend.modules.relacao.Papeis;

/**
 * Converte o token validado em {@link UsuarioLogado}, com os papéis ativos como permissões
 * ({@code PAPEL_1}, {@code PAPEL_99}...). Quem perdeu o acesso depois do login é recusado.
 */
@Component
public class UsuarioLogadoConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    private final EntidadeRelacaoRepository relacaoRepository;

    public UsuarioLogadoConverter(EntidadeRelacaoRepository relacaoRepository) {
        this.relacaoRepository = relacaoRepository;
    }

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        Integer code = Integer.valueOf(jwt.getSubject());
        Set<Integer> roles = Set.copyOf(relacaoRepository.findActiveRoleCodes(code));

        if (!Papeis.podeAcessar(roles)) {
            throw new InvalidBearerTokenException("O usuário não tem mais acesso ao sistema.");
        }

        List<SimpleGrantedAuthority> authorities = roles.stream()
                .map(role -> new SimpleGrantedAuthority(Papeis.authority(role)))
                .toList();

        UsuarioLogado usuario = new UsuarioLogado(code, jwt.getClaimAsString(TokenService.LOGIN_CLAIM), roles);

        return UsernamePasswordAuthenticationToken.authenticated(usuario, jwt, authorities);
    }
}
