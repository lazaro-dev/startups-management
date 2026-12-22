package br.com.startups.backend.modules.cidade.repository;

import org.springframework.data.jpa.repository.Query;

import br.com.startups.backend.common.crud.BaseRepository;
import br.com.startups.backend.modules.cidade.entity.Cidade;
import br.com.startups.backend.modules.cidade.entity.CidadeId;

public interface CidadeRepository extends BaseRepository<Cidade, CidadeId> {

    @Query("select coalesce(max(c.id.code), 0) + 1 from Cidade c where c.id.uf = :uf")
    int nextCode(String uf);
}
