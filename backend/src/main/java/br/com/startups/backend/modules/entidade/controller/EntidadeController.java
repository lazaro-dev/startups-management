package br.com.startups.backend.modules.entidade.controller;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import br.com.startups.backend.common.crud.CrudController;
import br.com.startups.backend.common.image.ImageFiles;
import br.com.startups.backend.modules.entidade.dto.EntidadeDTO;
import br.com.startups.backend.modules.entidade.dto.EntidadeRequestDTO;
import br.com.startups.backend.modules.entidade.service.EntidadeService;

@RestController
@RequestMapping("/entidades")
public class EntidadeController extends CrudController<Integer, EntidadeRequestDTO, EntidadeDTO> {

    private final EntidadeService service;

    public EntidadeController(EntidadeService service) {
        super(service);
        this.service = service;
    }

    /** O navegador confere a cada exibição se a foto mudou (no-cache), já que a URL é sempre a mesma. */
    @GetMapping("/{code}/foto")
    public ResponseEntity<byte[]> findPhoto(@PathVariable Integer code) {
        byte[] photo = service.findPhoto(code);

        return ResponseEntity.ok()
                .contentType(ImageFiles.mediaTypeOf(photo))
                .cacheControl(CacheControl.noCache())
                .body(photo);
    }

    @PutMapping(path = "/{code}/foto", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void savePhoto(@PathVariable Integer code, @RequestParam("file") MultipartFile file) {
        service.savePhoto(code, ImageFiles.read(file));
    }

    @DeleteMapping("/{code}/foto")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePhoto(@PathVariable Integer code) {
        service.savePhoto(code, null);
    }
}
