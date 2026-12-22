package br.com.startups.backend.modules.email.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;

import br.com.startups.backend.common.crud.BaseRepository;
import br.com.startups.backend.modules.email.entity.Email;
import br.com.startups.backend.modules.email.entity.EmailId;

public interface EmailRepository extends BaseRepository<Email, EmailId> {

    @Override
    @EntityGraph(attributePaths = "entidade")
    Page<Email> findAll(Specification<Email> specification, Pageable pageable);

    /** O código é texto ("01"), por isso a conversão para achar o maior. */
    @Query("""
            select coalesce(max(cast(e.id.code as Integer)), 0) + 1
            from Email e
            where e.id.entityCode = :entityCode
            """)
    int nextCode(Integer entityCode);

    @Query("""
            select count(e) > 0
            from Email e
            where e.id.entityCode = :entityCode and e.address = :address and e.id.code <> :code
            """)
    boolean existsDuplicate(Integer entityCode, String address, String code);
}
