package br.com.startups.backend.modules.entidade.service;

import org.springframework.stereotype.Component;

import br.com.startups.backend.exceptions.BusinessException;
import br.com.startups.backend.modules.entidade.entity.Entidade;
import br.com.startups.backend.modules.entidade.repository.EntidadeRelacaoRepository;
import br.com.startups.backend.modules.entidade.repository.EntidadeRepository;

/**
 * Busca a entidade referenciada por outro cadastro. Várias FKs do modelo exigem um papel ativo
 * ("RE = nn"): o projeto pertence a uma startup (02), o histórico e o atendimento têm um analista (07).
 */
@Component
public class EntidadeFinder {

    private final EntidadeRepository entidadeRepository;
    private final EntidadeRelacaoRepository relacaoRepository;

    public EntidadeFinder(EntidadeRepository entidadeRepository, EntidadeRelacaoRepository relacaoRepository) {
        this.entidadeRepository = entidadeRepository;
        this.relacaoRepository = relacaoRepository;
    }

    public Entidade require(Integer code) {
        return entidadeRepository.findById(code).orElseThrow(
                () -> new BusinessException("A entidade %d não está cadastrada.".formatted(code)));
    }

    /** @param roleLabel nome do papel na mensagem. Ex.: "Startup" */
    public Entidade requireWithRole(Integer code, int role, String roleLabel) {
        Entidade entidade = require(code);

        if (!relacaoRepository.hasActiveRole(code, role)) {
            throw new BusinessException("A entidade %d (%s) não tem o papel %s ativo."
                    .formatted(code, entidade.getDescription(), roleLabel));
        }

        return entidade;
    }
}
