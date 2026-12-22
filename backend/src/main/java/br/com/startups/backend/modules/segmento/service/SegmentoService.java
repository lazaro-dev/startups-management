package br.com.startups.backend.modules.segmento.service;

import org.springframework.stereotype.Service;

import br.com.startups.backend.common.lookup.LookupDTO;
import br.com.startups.backend.common.lookup.LookupService;
import br.com.startups.backend.modules.segmento.dto.SegmentoRequestDTO;
import br.com.startups.backend.modules.segmento.entity.Segmento;
import br.com.startups.backend.modules.segmento.repository.SegmentoRepository;

@Service
public class SegmentoService extends LookupService<Segmento, SegmentoRequestDTO, LookupDTO> {

    private static final int MAX_CODE = 99;

    public SegmentoService(SegmentoRepository repository) {
        super(repository, "Segmento", MAX_CODE, Segmento::new);
    }

    @Override
    protected LookupDTO toResponse(Segmento entity) {
        return LookupDTO.from(entity);
    }
}
