package br.com.startups.backend.modules.projeto.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;

import br.com.startups.backend.common.crud.BaseRepository;
import br.com.startups.backend.modules.projeto.entity.Projeto;
import br.com.startups.backend.modules.projeto.entity.ProjetoId;

public interface ProjetoRepository extends BaseRepository<Projeto, ProjetoId> {

    @Override
    @EntityGraph(attributePaths = "startup.segmento")
    Page<Projeto> findAll(Specification<Projeto> specification, Pageable pageable);

    @Query("select coalesce(max(p.id.code), 0) + 1 from Projeto p where p.id.startupCode = :startupCode")
    int nextCode(Integer startupCode);
}
