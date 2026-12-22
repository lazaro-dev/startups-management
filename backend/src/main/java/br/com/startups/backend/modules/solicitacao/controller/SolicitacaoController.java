package br.com.startups.backend.modules.solicitacao.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.startups.backend.common.crud.CrudController;
import br.com.startups.backend.modules.solicitacao.dto.SolicitacaoDTO;
import br.com.startups.backend.modules.solicitacao.dto.SolicitacaoRequestDTO;
import br.com.startups.backend.modules.solicitacao.service.SolicitacaoService;

@RestController
@RequestMapping("/solicitacoes")
public class SolicitacaoController extends CrudController<Integer, SolicitacaoRequestDTO, SolicitacaoDTO> {

    public SolicitacaoController(SolicitacaoService service) {
        super(service);
    }
}
