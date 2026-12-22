package br.com.startups.backend.modules.tipologradouro.service;

import org.springframework.stereotype.Service;

import br.com.startups.backend.common.lookup.LookupDTO;
import br.com.startups.backend.common.lookup.LookupService;
import br.com.startups.backend.modules.tipologradouro.dto.TipoLogradouroRequestDTO;
import br.com.startups.backend.modules.tipologradouro.entity.TipoLogradouro;
import br.com.startups.backend.modules.tipologradouro.repository.TipoLogradouroRepository;

@Service
public class TipoLogradouroService extends LookupService<TipoLogradouro, TipoLogradouroRequestDTO, LookupDTO> {

    private static final int MAX_CODE = 999;

    public TipoLogradouroService(TipoLogradouroRepository repository) {
        super(repository, "Tipo de Logradouro", MAX_CODE, TipoLogradouro::new);
    }

    @Override
    protected LookupDTO toResponse(TipoLogradouro entity) {
        return LookupDTO.from(entity);
    }
}
