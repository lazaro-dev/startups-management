package br.com.startups.backend.modules.cidade.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.startups.backend.common.crud.CrudController;
import br.com.startups.backend.modules.cidade.dto.CidadeDTO;
import br.com.startups.backend.modules.cidade.dto.CidadeRequestDTO;
import br.com.startups.backend.modules.cidade.entity.CidadeId;
import br.com.startups.backend.modules.cidade.service.CidadeService;

@RestController
@RequestMapping("/cidades")
public class CidadeController extends CrudController<CidadeId, CidadeRequestDTO, CidadeDTO> {

    public CidadeController(CidadeService service) {
        super(service);
    }
}
