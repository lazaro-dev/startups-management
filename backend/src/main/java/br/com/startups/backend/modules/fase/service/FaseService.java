package br.com.startups.backend.modules.fase.service;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import br.com.startups.backend.common.lookup.LookupService;
import br.com.startups.backend.modules.fase.dto.FaseDTO;
import br.com.startups.backend.modules.fase.dto.FaseRequestDTO;
import br.com.startups.backend.modules.fase.entity.Fase;
import br.com.startups.backend.modules.fase.repository.FaseRepository;

@Service
public class FaseService extends LookupService<Fase, FaseRequestDTO, FaseDTO> {

    private static final int MAX_CODE = 99;

    public FaseService(FaseRepository repository) {
        super(repository, "Fase", MAX_CODE, Fase::new);
    }

    @Override
    protected Sort defaultSort() {
        return Sort.by("position", "code");
    }

    @Override
    protected void applyChanges(Fase fase, FaseRequestDTO request) {
        super.applyChanges(fase, request);
        fase.setPosition(request.position());
        fase.setCriteria(trimToNull(request.criteria()));
    }

    @Override
    protected FaseDTO toResponse(Fase entity) {
        return new FaseDTO(
                entity.getCode(),
                entity.getDescription(),
                entity.getPosition(),
                entity.getCriteria());
    }

    private static String trimToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
