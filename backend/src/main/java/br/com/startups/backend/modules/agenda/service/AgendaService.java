package br.com.startups.backend.modules.agenda.service;

import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import br.com.startups.backend.common.lookup.LookupService;
import br.com.startups.backend.common.text.Texts;
import br.com.startups.backend.exceptions.BusinessException;
import br.com.startups.backend.modules.agenda.dto.AgendaDTO;
import br.com.startups.backend.modules.agenda.dto.AgendaRequestDTO;
import br.com.startups.backend.modules.agenda.entity.Agenda;
import br.com.startups.backend.modules.agenda.repository.AgendaRepository;
import br.com.startups.backend.modules.solucao.repository.SolucaoRepository;

@Service
public class AgendaService extends LookupService<Agenda, AgendaRequestDTO, AgendaDTO> {

    private static final int MAX_CODE = 99999;

    private final SolucaoRepository solucaoRepository;

    public AgendaService(AgendaRepository repository, SolucaoRepository solucaoRepository) {
        super(repository, "Agenda", MAX_CODE, Agenda::new);
        this.solucaoRepository = solucaoRepository;
    }

    @Override
    protected List<String> searchFields() {
        return List.of("code", "description", "solucao.description");
    }

    @Override
    protected Map<String, String> filterFields() {
        return Map.of("solutionCode", "solucao.code");
    }

    @Override
    protected Sort defaultSort() {
        return Sort.by(Sort.Direction.DESC, "startDate", "code");
    }

    @Override
    protected void applyChanges(Agenda agenda, AgendaRequestDTO request) {
        if (request.startDate() != null && request.endDate() != null
                && request.endDate().isBefore(request.startDate())) {
            throw new BusinessException("A data final não pode ser anterior à data inicial.");
        }

        super.applyChanges(agenda, request);
        agenda.setSolucao(solucaoRepository.findById(request.solutionCode())
                .orElseThrow(() -> new BusinessException("A solução informada não está cadastrada.")));
        agenda.setStartDate(request.startDate());
        agenda.setEndDate(request.endDate());
        agenda.setNotes(Texts.trimToNull(request.notes()));
    }

    @Override
    protected AgendaDTO toResponse(Agenda agenda) {
        return AgendaDTO.from(agenda);
    }
}
