package br.com.startups.backend.common.lookup;

import java.util.List;
import java.util.function.Supplier;

import org.springframework.data.domain.Sort;

import br.com.startups.backend.common.crud.CrudService;

/** CRUD dos cadastros básicos, com código sequencial gerado automaticamente. */
public abstract class LookupService<E extends LookupEntity, REQ extends LookupRequest, RES>
        extends CrudService<E, Integer, REQ, RES> {

    private final LookupRepository<E> lookupRepository;
    private final String resourceName;
    private final int maxCode;
    private final Supplier<E> entityFactory;

    /** @param maxCode maior código que cabe na coluna. Ex.: 99 para N(2) */
    protected LookupService(
            LookupRepository<E> repository,
            String resourceName,
            int maxCode,
            Supplier<E> entityFactory) {
        super(repository);
        this.lookupRepository = repository;
        this.resourceName = resourceName;
        this.maxCode = maxCode;
        this.entityFactory = entityFactory;
    }

    @Override
    protected String resourceName() {
        return resourceName;
    }

    @Override
    protected List<String> searchFields() {
        return List.of("code", "description");
    }

    @Override
    protected Sort defaultSort() {
        return Sort.by("code");
    }

    @Override
    protected Integer extractId(REQ request) {
        return null;
    }

    @Override
    protected Integer generateId(REQ request) {
        return requireWithinLimit(lookupRepository.nextCode(), maxCode);
    }

    @Override
    protected E newEntity(Integer code) {
        E entity = entityFactory.get();
        entity.setCode(code);
        return entity;
    }

    @Override
    protected void applyChanges(E entity, REQ request) {
        entity.setDescription(request.description().trim());
    }
}
