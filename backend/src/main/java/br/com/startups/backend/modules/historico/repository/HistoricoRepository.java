package br.com.startups.backend.modules.historico.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;

import br.com.startups.backend.common.crud.BaseRepository;
import br.com.startups.backend.modules.historico.entity.Historico;

public interface HistoricoRepository extends BaseRepository<Historico, Integer> {

    @Override
    @EntityGraph(attributePaths = { "projeto.startup", "fase", "analyst" })
    Page<Historico> findAll(Specification<Historico> specification, Pageable pageable);

    @Query("select coalesce(max(h.code), 0) + 1 from Historico h")
    int nextCode();
}
