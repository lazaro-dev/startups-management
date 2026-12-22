package br.com.startups.backend.modules.endereco.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.startups.backend.common.crud.CrudController;
import br.com.startups.backend.modules.endereco.dto.EnderecoDTO;
import br.com.startups.backend.modules.endereco.dto.EnderecoRequestDTO;
import br.com.startups.backend.modules.endereco.entity.EnderecoId;
import br.com.startups.backend.modules.endereco.service.EnderecoService;

@RestController
@RequestMapping("/enderecos")
public class EnderecoController extends CrudController<EnderecoId, EnderecoRequestDTO, EnderecoDTO> {

    public EnderecoController(EnderecoService service) {
        super(service);
    }
}
