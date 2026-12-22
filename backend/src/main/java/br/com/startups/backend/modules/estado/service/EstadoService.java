package br.com.startups.backend.modules.estado.service;

import java.util.List;
import java.util.Locale;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import br.com.startups.backend.common.crud.CrudService;
import br.com.startups.backend.modules.estado.dto.EstadoDTO;
import br.com.startups.backend.modules.estado.dto.EstadoRequestDTO;
import br.com.startups.backend.modules.estado.entity.Estado;
import br.com.startups.backend.modules.estado.repository.EstadoRepository;

@Service
public class EstadoService extends CrudService<Estado, String, EstadoRequestDTO, EstadoDTO> {

    public EstadoService(EstadoRepository repository) {
        super(repository);
    }

    @Override
    protected String resourceName() {
        return "Estado";
    }

    @Override
    protected List<String> searchFields() {
        return List.of("uf", "description");
    }

    @Override
    protected Sort defaultSort() {
        return Sort.by("uf");
    }

    @Override
    protected String extractId(EstadoRequestDTO request) {
        return request.uf();
    }

    @Override
    protected String normalizeId(String uf) {
        return uf.trim().toUpperCase(Locale.ROOT);
    }

    @Override
    protected Estado newEntity(String uf) {
        Estado estado = new Estado();
        estado.setUf(uf);
        return estado;
    }

    @Override
    protected void applyChanges(Estado estado, EstadoRequestDTO request) {
        estado.setDescription(request.description().trim());
    }

    @Override
    protected EstadoDTO toResponse(Estado estado) {
        return new EstadoDTO(estado.getUf(), estado.getDescription());
    }
}
