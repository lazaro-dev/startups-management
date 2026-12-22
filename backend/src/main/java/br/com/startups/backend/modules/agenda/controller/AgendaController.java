package br.com.startups.backend.modules.agenda.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.startups.backend.common.crud.CrudController;
import br.com.startups.backend.modules.agenda.dto.AgendaDTO;
import br.com.startups.backend.modules.agenda.dto.AgendaRequestDTO;
import br.com.startups.backend.modules.agenda.service.AgendaService;

@RestController
@RequestMapping("/agendas")
public class AgendaController extends CrudController<Integer, AgendaRequestDTO, AgendaDTO> {

    public AgendaController(AgendaService service) {
        super(service);
    }
}
