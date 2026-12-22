package br.com.startups.backend.modules.tipologradouro.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.startups.backend.common.crud.CrudController;
import br.com.startups.backend.common.lookup.LookupDTO;
import br.com.startups.backend.modules.tipologradouro.dto.TipoLogradouroRequestDTO;
import br.com.startups.backend.modules.tipologradouro.service.TipoLogradouroService;

@RestController
@RequestMapping("/tipos-logradouro")
public class TipoLogradouroController extends CrudController<Integer, TipoLogradouroRequestDTO, LookupDTO> {

    public TipoLogradouroController(TipoLogradouroService service) {
        super(service);
    }
}
