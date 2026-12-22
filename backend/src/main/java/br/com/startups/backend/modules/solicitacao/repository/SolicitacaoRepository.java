package br.com.startups.backend.modules.solicitacao.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;

import br.com.startups.backend.common.lookup.LookupRepository;
import br.com.startups.backend.modules.solicitacao.entity.Solicitacao;

public interface SolicitacaoRepository extends LookupRepository<Solicitacao> {

    @Override
    @EntityGraph(attributePaths = "projeto.startup")
    Page<Solicitacao> findAll(Specification<Solicitacao> specification, Pageable pageable);
}
