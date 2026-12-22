package br.com.startups.backend.modules.projeto.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.startups.backend.common.crud.CrudController;
import br.com.startups.backend.modules.projeto.dto.ProjetoDTO;
import br.com.startups.backend.modules.projeto.dto.ProjetoRequestDTO;
import br.com.startups.backend.modules.projeto.entity.ProjetoId;
import br.com.startups.backend.modules.projeto.service.ProjetoService;

@RestController
@RequestMapping("/projetos")
public class ProjetoController extends CrudController<ProjetoId, ProjetoRequestDTO, ProjetoDTO> {

    public ProjetoController(ProjetoService service) {
        super(service);
    }
}
