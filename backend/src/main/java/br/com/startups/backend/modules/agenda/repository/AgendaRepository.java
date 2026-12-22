package br.com.startups.backend.modules.agenda.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;

import br.com.startups.backend.common.lookup.LookupRepository;
import br.com.startups.backend.modules.agenda.entity.Agenda;

public interface AgendaRepository extends LookupRepository<Agenda> {

    @Override
    @EntityGraph(attributePaths = "solucao")
    Page<Agenda> findAll(Specification<Agenda> specification, Pageable pageable);
}
