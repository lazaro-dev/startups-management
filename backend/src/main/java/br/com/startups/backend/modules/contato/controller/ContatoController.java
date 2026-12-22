package br.com.startups.backend.modules.contato.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.startups.backend.common.crud.CrudController;
import br.com.startups.backend.modules.contato.dto.ContatoDTO;
import br.com.startups.backend.modules.contato.dto.ContatoRequestDTO;
import br.com.startups.backend.modules.contato.entity.ContatoId;
import br.com.startups.backend.modules.contato.service.ContatoService;

@RestController
@RequestMapping("/contatos")
public class ContatoController extends CrudController<ContatoId, ContatoRequestDTO, ContatoDTO> {

    public ContatoController(ContatoService service) {
        super(service);
    }
}
