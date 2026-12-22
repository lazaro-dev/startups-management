package br.com.startups.backend.common.crud;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.transaction.annotation.Transactional;

import br.com.startups.backend.common.dto.PageResponse;
import br.com.startups.backend.exceptions.BusinessException;
import br.com.startups.backend.exceptions.ConflictException;
import br.com.startups.backend.exceptions.ResourceNotFoundException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;

/**
 * Fluxo padrão de CRUD (Template Method). Cada módulo informa apenas o que é específico dele:
 * mapeamento entidade/DTO, chave, campos de pesquisa e ordenação.
 *
 * @param <E>   entidade JPA
 * @param <ID>  tipo da chave primária
 * @param <REQ> DTO de requisição
 * @param <RES> DTO de resposta
 */
@RequiredArgsConstructor
public abstract class CrudService<E, ID, REQ, RES> {

    private static final int MAX_PAGE_SIZE = 100;

    protected final BaseRepository<E, ID> repository;

    @PersistenceContext
    private EntityManager entityManager;

    /** Nome do cadastro usado nas mensagens de erro. Ex.: "Estado". */
    protected abstract String resourceName();

    /** Atributos da entidade considerados na pesquisa textual. Aceita caminhos: "cidade.description". */
    protected abstract List<String> searchFields();

    protected abstract Sort defaultSort();

    /** Filtros exatos aceitos na listagem: parâmetro da URL e atributo da entidade. Ex.: "uf" e "id.uf". */
    protected Map<String, String> filterFields() {
        return Map.of();
    }

    /** Filtro que não é uma simples igualdade, como uma subconsulta. Ex.: entidades com um papel. */
    protected Specification<E> customFilter(Map<String, String> params) {
        return null;
    }

    /** Adapta o texto pesquisado ao formato gravado no banco. Ex.: CEP sem hífen. */
    protected String normalizeSearch(String term) {
        return term;
    }

    /** Chave informada na requisição, ou {@code null} quando ela é gerada por {@link #generateId}. */
    protected abstract ID extractId(REQ request);

    /** Cria a entidade já com a chave; os demais campos são preenchidos por {@link #applyChanges}. */
    protected abstract E newEntity(ID id);

    protected abstract void applyChanges(E entity, REQ request);

    protected abstract RES toResponse(E entity);

    /** Gera a chave quando a requisição não a informa. */
    protected ID generateId(REQ request) {
        throw new BusinessException("O código do registro de %s é obrigatório.".formatted(resourceName()));
    }

    /** Padroniza a chave antes de consultar o banco. Ex.: UF em maiúsculas. */
    protected ID normalizeId(ID id) {
        return id;
    }

    @Transactional(readOnly = true)
    public PageResponse<RES> search(String term, int page, int size, Map<String, String> params) {
        Pageable pageable = PageRequest.of(
                Math.max(page, 1) - 1,
                Math.clamp(size, 1, MAX_PAGE_SIZE),
                defaultSort());

        Map<String, String> filters = activeFilters(params);

        // Com filtro, os registros já são de um mesmo pai: pesquisar também nos campos dele (que têm
        // caminho com ponto) traria todos. Ex.: "pe" entre as cidades de PE.
        List<String> fields = filters.isEmpty()
                ? searchFields()
                : searchFields().stream().filter(field -> !field.contains(".")).toList();

        Specification<E> specification = SearchSpecification
                .<E>containsIn(normalizeSearch(term), fields)
                .and(SearchSpecification.equalTo(filters));
        Specification<E> custom = customFilter(params);

        if (custom != null) {
            specification = specification.and(custom);
        }

        return PageResponse.from(repository.findAll(specification, pageable).map(this::toResponse));
    }

    @Transactional(readOnly = true)
    public RES findById(ID id) {
        return toResponse(getOrThrow(normalizeId(id)));
    }

    @Transactional
    public RES create(REQ request) {
        ID id = requestId(request);

        if (id != null && repository.existsById(id)) {
            throw new ConflictException(
                    "Já existe um registro de %s com o código %s.".formatted(resourceName(), id));
        }

        E entity = newEntity(id != null ? id : generateId(request));
        applyChanges(entity, request);

        // persist em vez de save: com a chave já preenchida, save faria um merge e poderia
        // sobrescrever um registro criado ao mesmo tempo com o mesmo código.
        entityManager.persist(entity);

        return toResponse(entity);
    }

    @Transactional
    public RES update(ID id, REQ request) {
        ID normalizedId = normalizeId(id);
        ID requestId = requestId(request);

        if (requestId != null && !requestId.equals(normalizedId)) {
            throw new BusinessException("O código na URL deve ser igual ao código informado nos dados.");
        }

        E entity = getOrThrow(normalizedId);
        applyChanges(entity, request);

        return toResponse(repository.save(entity));
    }

    @Transactional
    public void delete(ID id) {
        ID normalizedId = normalizeId(id);
        E entity = getOrThrow(normalizedId);

        try {
            repository.delete(entity);
            // Força o DELETE agora para identificar aqui a violação de chave estrangeira.
            repository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictException(
                    "O registro de %s com o código %s está em uso e não pode ser excluído."
                            .formatted(resourceName(), normalizedId));
        }
    }

    protected E getOrThrow(ID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Nenhum registro de %s encontrado com o código %s.".formatted(resourceName(), id)));
    }

    /** Impede gravar um código sequencial que não cabe na coluna. */
    protected int requireWithinLimit(int code, int maxCode) {
        if (code > maxCode) {
            throw new BusinessException(
                    "O cadastro de %s atingiu o código máximo (%d).".formatted(resourceName(), maxCode));
        }

        return code;
    }

    /** Filtros preenchidos na requisição, já com o atributo da entidade como chave. */
    private Map<String, String> activeFilters(Map<String, String> params) {
        Map<String, String> filters = new LinkedHashMap<>();

        filterFields().forEach((param, field) -> {
            String value = params.get(param);

            if (value != null && !value.isBlank()) {
                filters.put(field, value.trim());
            }
        });

        return filters;
    }

    private ID requestId(REQ request) {
        ID id = extractId(request);
        return id == null ? null : normalizeId(id);
    }
}
