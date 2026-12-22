package br.com.startups.backend.modules.entidade.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;

import br.com.startups.backend.common.lookup.LookupRepository;
import br.com.startups.backend.modules.entidade.entity.Entidade;

public interface EntidadeRepository extends LookupRepository<Entidade> {

    /** Traz o segmento na mesma consulta, em vez de uma consulta por linha da listagem. */
    @Override
    @EntityGraph(attributePaths = "segmento")
    Page<Entidade> findAll(Specification<Entidade> specification, Pageable pageable);

    boolean existsByCpfAndCodeNot(String cpf, Integer code);

    boolean existsByCnpjAndCodeNot(String cnpj, Integer code);

    boolean existsByLoginAndCodeNot(String login, Integer code);

    Optional<Entidade> findByLogin(String login);
}
