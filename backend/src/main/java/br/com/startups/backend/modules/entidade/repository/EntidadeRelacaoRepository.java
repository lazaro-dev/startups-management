package br.com.startups.backend.modules.entidade.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import br.com.startups.backend.modules.entidade.entity.EntidadeRelacao;
import br.com.startups.backend.modules.entidade.entity.EntidadeRelacaoId;

public interface EntidadeRelacaoRepository extends JpaRepository<EntidadeRelacao, EntidadeRelacaoId> {

    @EntityGraph(attributePaths = { "relacao", "responsible" })
    List<EntidadeRelacao> findByIdEntityCodeOrderByIdRelationCode(Integer entityCode);

    @Query("""
            select count(er) > 0
            from EntidadeRelacao er
            where er.id.entityCode = :entityCode
              and er.id.relationCode = :relationCode
              and er.cancelDate is null
            """)
    boolean hasActiveRole(Integer entityCode, Integer relationCode);

    /** Códigos dos papéis ativos da entidade: as permissões do usuário logado. */
    @Query("""
            select er.id.relationCode
            from EntidadeRelacao er
            where er.id.entityCode = :entityCode
              and er.cancelDate is null
            order by er.id.relationCode
            """)
    List<Integer> findActiveRoleCodes(Integer entityCode);

    /** Limpa a sessão depois, para que nenhum papel apagado continue carregado. */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from EntidadeRelacao er where er.id.entityCode = :entityCode")
    void deleteByEntityCode(Integer entityCode);
}
