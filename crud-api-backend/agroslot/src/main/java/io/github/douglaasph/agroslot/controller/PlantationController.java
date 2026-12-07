package io.github.douglaasph.agroslot.controller;

import java.net.URI;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.github.douglaasph.agroslot.dto.CreatePlantationRequest;
import io.github.douglaasph.agroslot.dto.PlantationResponse;
import io.github.douglaasph.agroslot.dto.UpdatePlantationRequest;
import io.github.douglaasph.agroslot.service.PlantationService;
import jakarta.validation.Valid;

@RestController()
@RequestMapping({ "/plantation" })
@RequiredArgsConstructor
public class PlantationController {
    private final PlantationService plantationService;

    @PostMapping
    public ResponseEntity<PlantationResponse> create(
            @RequestBody @Valid CreatePlantationRequest req,
            Authentication authentication) {
                
        PlantationResponse response = plantationService.create(
                req.getNome(), 
                req.getColunas(), 
                req.getLinhas(), 
                authentication.getName());

        URI location = URI.create("/plantation/" + response.getId());
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    public ResponseEntity<List<PlantationResponse>> list(Authentication authentication) {
        return ResponseEntity.ok(
                plantationService.findAllByUser(
                        authentication.getName()
                )
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<PlantationResponse> getById(
            @PathVariable String id,
            Authentication authentication) {
        return ResponseEntity.ok(
                plantationService.findByIdAndUser(
                        id,
                        authentication.getName()
                )
        );
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<PlantationResponse> update(
            @PathVariable Integer id,
            @RequestBody @Valid UpdatePlantationRequest req,
            Authentication authentication) {
        return ResponseEntity.ok(
                plantationService.update(
                        id,
                        authentication.getName(),
                        req.getNome(),
                        req.getColunas(),
                        req.getLinhas()
                )
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Integer id,
            Authentication authentication) {
        plantationService.delete(id, authentication.getName());

        return ResponseEntity.noContent().build();
    }
}
