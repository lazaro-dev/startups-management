package br.com.startups.backend.common.lookup;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.NoRepositoryBean;

import br.com.startups.backend.common.crud.BaseRepository;

@NoRepositoryBean
public interface LookupRepository<E extends LookupEntity> extends BaseRepository<E, Integer> {

    @Query("select coalesce(max(e.code), 0) + 1 from #{#entityName} e")
    int nextCode();
}
