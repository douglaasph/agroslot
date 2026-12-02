package io.github.douglaasph.agroslot.controller;

import io.github.douglaasph.agroslot.bucket.BucketService;
import io.github.douglaasph.agroslot.dto.plantationHistory.PlantHistoryResponse;
import io.github.douglaasph.agroslot.model.PlantHistory;
import io.github.douglaasph.agroslot.service.PlantHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/planthistory")
@RequiredArgsConstructor
public class PlantHistoryController {
    private final PlantHistoryService service;
    private final BucketService bucketService;

    @PostMapping(value = "/{plantId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PlantHistoryResponse> create(
            @PathVariable Integer plantId,
            @RequestParam("file") MultipartFile file,
            Authentication authentication
    ) {
        PlantHistory history = service.createHistoryWithImage(
                plantId,
                file,
                authentication.getName()
        );

        PlantHistoryResponse response = new PlantHistoryResponse(
                history.getId(),
                bucketService.getUrl(history.getFotoUrl()),
                history.getPredicao(),
                history.getNivelSaudePredicao(),
                history.getUploadDate()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping(value = "/{plantId}")
    public ResponseEntity<List<PlantHistoryResponse>> getAllImages(
            @PathVariable Integer plantId,
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                service.getAllImages(
                        plantId,
                        authentication.getName()
                )
        );
    }


    @DeleteMapping(value = "/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Integer id,
            Authentication authentication
    ) {
        service.deleteHistory(
                id,
                authentication.getName()
        );
        return ResponseEntity.noContent().build();
    }
}
