package br.com.startups.backend.modules.logradouro.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.startups.backend.common.crud.CrudController;
import br.com.startups.backend.modules.logradouro.dto.LogradouroDTO;
import br.com.startups.backend.modules.logradouro.dto.LogradouroRequestDTO;
import br.com.startups.backend.modules.logradouro.service.LogradouroService;

@RestController
@RequestMapping("/logradouros")
public class LogradouroController extends CrudController<String, LogradouroRequestDTO, LogradouroDTO> {

    public LogradouroController(LogradouroService service) {
        super(service);
    }
}
