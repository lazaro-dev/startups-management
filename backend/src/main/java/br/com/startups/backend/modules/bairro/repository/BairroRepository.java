package br.com.startups.backend.modules.bairro.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;

import br.com.startups.backend.common.crud.BaseRepository;
import br.com.startups.backend.modules.bairro.entity.Bairro;
import br.com.startups.backend.modules.bairro.entity.BairroId;

public interface BairroRepository extends BaseRepository<Bairro, BairroId> {

    /** Traz a cidade na mesma consulta, em vez de uma consulta por linha da listagem. */
    @Override
    @EntityGraph(attributePaths = "cidade")
    Page<Bairro> findAll(Specification<Bairro> specification, Pageable pageable);

    @Query("""
            select coalesce(max(b.id.code), 0) + 1
            from Bairro b
            where b.id.uf = :uf and b.id.cityCode = :cityCode
            """)
    int nextCode(String uf, Integer cityCode);
}
