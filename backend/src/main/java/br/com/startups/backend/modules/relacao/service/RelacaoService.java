package br.com.startups.backend.modules.relacao.service;

import org.springframework.stereotype.Service;

import br.com.startups.backend.common.lookup.LookupDTO;
import br.com.startups.backend.common.lookup.LookupService;
import br.com.startups.backend.modules.relacao.dto.RelacaoRequestDTO;
import br.com.startups.backend.modules.relacao.entity.Relacao;
import br.com.startups.backend.modules.relacao.repository.RelacaoRepository;

@Service
public class RelacaoService extends LookupService<Relacao, RelacaoRequestDTO, LookupDTO> {

    private static final int MAX_CODE = 99;

    public RelacaoService(RelacaoRepository repository) {
        super(repository, "Relação", MAX_CODE, Relacao::new);
    }

    /** Os códigos dos papéis têm significado para as permissões, então são informados no cadastro. */
    @Override
    protected Integer extractId(RelacaoRequestDTO request) {
        return request.code();
    }

    @Override
    protected LookupDTO toResponse(Relacao entity) {
        return LookupDTO.from(entity);
    }
}
