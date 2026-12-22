package br.com.startups.backend.modules.solucao.service;

import org.springframework.stereotype.Service;

import br.com.startups.backend.common.lookup.LookupDTO;
import br.com.startups.backend.common.lookup.LookupService;
import br.com.startups.backend.modules.solucao.dto.SolucaoRequestDTO;
import br.com.startups.backend.modules.solucao.entity.Solucao;
import br.com.startups.backend.modules.solucao.repository.SolucaoRepository;

@Service
public class SolucaoService extends LookupService<Solucao, SolucaoRequestDTO, LookupDTO> {

    private static final int MAX_CODE = 99;

    public SolucaoService(SolucaoRepository repository) {
        super(repository, "Solução", MAX_CODE, Solucao::new);
    }

    @Override
    protected LookupDTO toResponse(Solucao entity) {
        return LookupDTO.from(entity);
    }
}
