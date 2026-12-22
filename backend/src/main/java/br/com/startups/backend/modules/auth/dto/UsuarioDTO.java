package br.com.startups.backend.modules.auth.dto;

import java.util.List;

import br.com.startups.backend.modules.entidade.entity.Entidade;

/**
 * Usuário logado, como o frontend precisa dele.
 *
 * @param roles códigos dos papéis ativos, que definem as permissões
 */
public record UsuarioDTO(Integer code, String name, String login, List<Integer> roles, boolean hasPhoto) {

    public static UsuarioDTO from(Entidade entidade, List<Integer> roles) {
        String name = entidade.getNickname() != null ? entidade.getNickname() : entidade.getDescription();

        return new UsuarioDTO(entidade.getCode(), name, entidade.getLogin(), roles, entidade.isHasPhoto());
    }
}
