package br.com.startups.backend.modules.endereco.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;

import br.com.startups.backend.common.crud.BaseRepository;
import br.com.startups.backend.modules.endereco.entity.Endereco;
import br.com.startups.backend.modules.endereco.entity.EnderecoId;

public interface EnderecoRepository extends BaseRepository<Endereco, EnderecoId> {

    /** Entidade, rua, bairro e cidade na mesma consulta, para montar o endereço por extenso. */
    @Override
    @EntityGraph(attributePaths = { "entidade", "logradouro.tipo", "logradouro.bairro.cidade" })
    Page<Endereco> findAll(Specification<Endereco> specification, Pageable pageable);

    @Query("select coalesce(max(e.id.code), 0) + 1 from Endereco e where e.id.entityCode = :entityCode")
    int nextCode(Integer entityCode);
}
