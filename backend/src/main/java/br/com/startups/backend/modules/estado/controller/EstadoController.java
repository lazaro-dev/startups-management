package br.com.startups.backend.modules.estado.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.startups.backend.common.crud.CrudController;
import br.com.startups.backend.modules.estado.dto.EstadoDTO;
import br.com.startups.backend.modules.estado.dto.EstadoRequestDTO;
import br.com.startups.backend.modules.estado.service.EstadoService;

@RestController
@RequestMapping("/estados")
public class EstadoController extends CrudController<String, EstadoRequestDTO, EstadoDTO> {

    public EstadoController(EstadoService service) {
        super(service);
    }
}
