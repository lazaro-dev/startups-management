package br.com.startups.backend.modules.atendimento.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.startups.backend.common.crud.CrudController;
import br.com.startups.backend.modules.atendimento.dto.AtendimentoDTO;
import br.com.startups.backend.modules.atendimento.dto.AtendimentoRequestDTO;
import br.com.startups.backend.modules.atendimento.entity.AtendimentoId;
import br.com.startups.backend.modules.atendimento.service.AtendimentoService;

@RestController
@RequestMapping("/atendimentos")
public class AtendimentoController extends CrudController<AtendimentoId, AtendimentoRequestDTO, AtendimentoDTO> {

    public AtendimentoController(AtendimentoService service) {
        super(service);
    }
}
