package br.com.startups.backend.modules.bairro.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.startups.backend.common.crud.CrudController;
import br.com.startups.backend.modules.bairro.dto.BairroDTO;
import br.com.startups.backend.modules.bairro.dto.BairroRequestDTO;
import br.com.startups.backend.modules.bairro.entity.BairroId;
import br.com.startups.backend.modules.bairro.service.BairroService;

@RestController
@RequestMapping("/bairros")
public class BairroController extends CrudController<BairroId, BairroRequestDTO, BairroDTO> {

    public BairroController(BairroService service) {
        super(service);
    }
}
