package br.com.startups.backend.modules.segmento.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.startups.backend.common.crud.CrudController;
import br.com.startups.backend.common.lookup.LookupDTO;
import br.com.startups.backend.modules.segmento.dto.SegmentoRequestDTO;
import br.com.startups.backend.modules.segmento.service.SegmentoService;

@RestController
@RequestMapping("/segmentos")
public class SegmentoController extends CrudController<Integer, SegmentoRequestDTO, LookupDTO> {

    public SegmentoController(SegmentoService service) {
        super(service);
    }
}
