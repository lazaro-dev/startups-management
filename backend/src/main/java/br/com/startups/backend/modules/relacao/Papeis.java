package br.com.startups.backend.modules.relacao;

import java.util.Collection;
import java.util.Set;

/** Códigos dos papéis (RELACAO) com significado para as regras e permissões do sistema. */
public final class Papeis {

    public static final int USUARIO = 1;
    public static final int STARTUP = 2;
    public static final int RESPONSAVEL = 3;
    public static final int INVESTIDOR = 4;
    public static final int GERENTE = 5;
    public static final int COORDENADOR = 6;
    public static final int ANALISTA = 7;
    public static final int ADMINISTRADOR_SISTEMA = 99;

    /** Papéis que permitem entrar no sistema. */
    public static final Set<Integer> ACESSO = Set.of(USUARIO, ADMINISTRADOR_SISTEMA);

    private static final String AUTHORITY_PREFIX = "PAPEL_";

    private Papeis() {
    }

    /** Nome da permissão do Spring Security para o papel. Ex.: {@code PAPEL_99}. */
    public static String authority(int code) {
        return AUTHORITY_PREFIX + code;
    }

    public static boolean podeAcessar(Collection<Integer> activeRoles) {
        return activeRoles.stream().anyMatch(ACESSO::contains);
    }
}
