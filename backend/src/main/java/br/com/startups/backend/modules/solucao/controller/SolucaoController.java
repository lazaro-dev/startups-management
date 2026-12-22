package br.com.startups.backend.modules.solucao.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.startups.backend.common.crud.CrudController;
import br.com.startups.backend.common.lookup.LookupDTO;
import br.com.startups.backend.modules.solucao.dto.SolucaoRequestDTO;
import br.com.startups.backend.modules.solucao.service.SolucaoService;

@RestController
@RequestMapping("/solucoes")
public class SolucaoController extends CrudController<Integer, SolucaoRequestDTO, LookupDTO> {

    public SolucaoController(SolucaoService service) {
        super(service);
    }
}
