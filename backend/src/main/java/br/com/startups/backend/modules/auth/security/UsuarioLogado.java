package br.com.startups.backend.modules.auth.security;

import java.util.Optional;
import java.util.Set;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import br.com.startups.backend.modules.relacao.Papeis;

/**
 * Usuário da requisição atual, montado a partir do token.
 *
 * @param code  código da entidade (ENNCODG)
 * @param roles papéis ativos, lidos do banco a cada requisição
 */
public record UsuarioLogado(Integer code, String login, Set<Integer> roles) {

    public boolean isAdmin() {
        return roles.contains(Papeis.ADMINISTRADOR_SISTEMA);
    }

    /** Vazio quando a requisição não tem um usuário logado (ex.: carga inicial ou testes). */
    public static Optional<UsuarioLogado> atual() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        return authentication != null && authentication.getPrincipal() instanceof UsuarioLogado usuario
                ? Optional.of(usuario)
                : Optional.empty();
    }
}
