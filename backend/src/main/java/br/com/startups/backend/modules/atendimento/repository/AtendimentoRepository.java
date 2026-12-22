package br.com.startups.backend.modules.atendimento.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;

import br.com.startups.backend.common.crud.BaseRepository;
import br.com.startups.backend.modules.atendimento.entity.Atendimento;
import br.com.startups.backend.modules.atendimento.entity.AtendimentoId;

public interface AtendimentoRepository extends BaseRepository<Atendimento, AtendimentoId> {

    @Override
    @EntityGraph(attributePaths = { "solicitacao.projeto.startup", "agenda.solucao", "analyst" })
    Page<Atendimento> findAll(Specification<Atendimento> specification, Pageable pageable);

    @Query("select coalesce(max(a.id.code), 0) + 1 from Atendimento a where a.id.requestCode = :requestCode")
    int nextCode(Integer requestCode);
}
