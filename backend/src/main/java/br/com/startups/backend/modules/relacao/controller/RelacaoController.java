package br.com.startups.backend.modules.relacao.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.startups.backend.common.crud.CrudController;
import br.com.startups.backend.common.lookup.LookupDTO;
import br.com.startups.backend.modules.relacao.dto.RelacaoRequestDTO;
import br.com.startups.backend.modules.relacao.service.RelacaoService;

@RestController
@RequestMapping("/relacoes")
public class RelacaoController extends CrudController<Integer, RelacaoRequestDTO, LookupDTO> {

    public RelacaoController(RelacaoService service) {
        super(service);
    }
}
