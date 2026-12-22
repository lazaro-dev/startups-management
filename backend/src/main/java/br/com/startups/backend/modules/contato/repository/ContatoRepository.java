package br.com.startups.backend.modules.contato.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;

import br.com.startups.backend.common.crud.BaseRepository;
import br.com.startups.backend.modules.contato.entity.Contato;
import br.com.startups.backend.modules.contato.entity.ContatoId;

public interface ContatoRepository extends BaseRepository<Contato, ContatoId> {

    @Override
    @EntityGraph(attributePaths = "endereco.entidade")
    Page<Contato> findAll(Specification<Contato> specification, Pageable pageable);

    @Query("""
            select coalesce(max(c.id.code), 0) + 1
            from Contato c
            where c.id.entityCode = :entityCode and c.id.addressCode = :addressCode
            """)
    int nextCode(Integer entityCode, Integer addressCode);
}
