package br.com.startups.backend.modules.logradouro.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;

import br.com.startups.backend.common.crud.BaseRepository;
import br.com.startups.backend.modules.logradouro.entity.Logradouro;

public interface LogradouroRepository extends BaseRepository<Logradouro, String> {

    /** Traz os dados relacionados na mesma consulta, em vez de várias consultas por linha da listagem. */
    @Override
    @EntityGraph(attributePaths = { "tipo", "bairro", "bairro.cidade" })
    Page<Logradouro> findAll(Specification<Logradouro> specification, Pageable pageable);
}
