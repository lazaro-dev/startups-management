package br.com.startups.backend.common.crud;

import org.springframework.transaction.annotation.Transactional;

import br.com.startups.backend.exceptions.BusinessException;

/**
 * CRUD de registros que pertencem a outro (1 para N) e têm chave composta: a chave do pai mais um código
 * sequencial dentro dele. Ex.: cidades de um estado, bairros de uma cidade.
 *
 * @param <P> tipo da chave do registro pai
 */
public abstract class ChildCrudService<E, ID, P, REQ, RES> extends CrudService<E, ID, REQ, RES> {

    private final int maxCode;

    /** @param maxCode maior código que cabe na coluna. Ex.: 9999 para N(4) */
    protected ChildCrudService(BaseRepository<E, ID> repository, int maxCode) {
        super(repository);
        this.maxCode = maxCode;
    }

    /** Chave do pai informada na requisição. */
    protected abstract P requestParentId(REQ request);

    /** Chave do pai contida na chave do registro. */
    protected abstract P parentIdOf(ID id);

    protected abstract int nextCode(P parentId);

    protected abstract ID newId(P parentId, int code);

    @Override
    protected ID extractId(REQ request) {
        return null;
    }

    @Override
    protected ID generateId(REQ request) {
        P parentId = requestParentId(request);
        return newId(parentId, requireWithinLimit(nextCode(parentId), maxCode));
    }

    @Override
    @Transactional
    public RES update(ID id, REQ request) {
        if (!requestParentId(request).equals(parentIdOf(id))) {
            throw new BusinessException(
                    "O registro de %s não pode ser transferido, pois isso mudaria o código dele."
                            .formatted(resourceName()));
        }

        return super.update(id, request);
    }
}
