package io.github.douglaasph.agroslot.service;

import io.github.douglaasph.agroslot.bucket.BucketFile;
import io.github.douglaasph.agroslot.bucket.BucketService;
import io.github.douglaasph.agroslot.client.MlServiceClient;
import io.github.douglaasph.agroslot.client.MlServiceRepresentation;
import io.github.douglaasph.agroslot.dto.plantationHistory.PlantHistoryResponse;
import io.github.douglaasph.agroslot.model.Doencas;
import io.github.douglaasph.agroslot.model.Plant;
import io.github.douglaasph.agroslot.model.PlantHistory;
import io.github.douglaasph.agroslot.model.PlantStatus;
import io.github.douglaasph.agroslot.repository.PlantHistoryRepository;
import io.github.douglaasph.agroslot.repository.PlantRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.UUID;

@Service
public class PlantHistoryService {
    private static final double CONFIDENCE_THRESHOLD_DOENTE = 75.0;

    private final PlantHistoryRepository plantHistoryRepository;
    private final PlantRepository plantRepository;
    private final BucketService bucketService;
    private final MlServiceClient mlServiceClient;

    public PlantHistoryService(
            PlantHistoryRepository plantHistoryRepository,
            PlantRepository plantRepository,
            BucketService bucketService,
            MlServiceClient mlServiceClient
    ) {
        this.plantHistoryRepository = plantHistoryRepository;
        this.plantRepository = plantRepository;
        this.bucketService = bucketService;
        this.mlServiceClient = mlServiceClient;
    }

    @Transactional(readOnly = true)
    public List<PlantHistoryResponse> getAllImages(Integer plantId, String userId) {
        findOwnedPlant(plantId, userId);

        return plantHistoryRepository.findByPlantaIdOrderByUploadDateDesc(plantId).stream()
                .map(h -> new PlantHistoryResponse(
                        h.getId(),
                        bucketService.getUrl(h.getFotoUrl()),
                        h.getPredicao(),
                        h.getNivelSaudePredicao(),
                        h.getUploadDate()
                ))
                .toList();    }

    @Transactional
    public PlantHistory createHistoryWithImage(Integer plantId, MultipartFile file, String userId) {
        MediaType mediaType = resolveType(file);

        Plant plant = findOwnedPlant(plantId, userId);

        MlServiceRepresentation resultMlService;
        try {
            var responseEntity = mlServiceClient.getPredict(file);
            resultMlService = responseEntity != null ? responseEntity.getBody() : null;

            if (resultMlService == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "O serviço de Machine Learning retornou uma resposta vazia."
                );
            }
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Falha ao comunicar com o microsserviço de Machine Learning.",
                    e);
        }

        String s3Key = uploadImageToStorage(file, mediaType);

        PlantHistory history = new PlantHistory();
        history.setPlanta(plant);
        history.setFotoUrl(s3Key);
        history.setNivelSaudePredicao(resultMlService.getConfidencePercentage());
        history.setPredicao(resultMlService.getPredictedClass());

        if (resultMlService.getPredictedClass() == Doencas.PLANTA_SAUDAVEL) {
            plant.setStatus(PlantStatus.SAUDAVEL);
        } else {
            if (resultMlService.getConfidencePercentage() < CONFIDENCE_THRESHOLD_DOENTE) {
                plant.setStatus(PlantStatus.ATENCAO);
            } else {
                plant.setStatus(PlantStatus.DOENTE);
            }
        }

        return plantHistoryRepository.save(history);
    }

    @Transactional
    public void deleteHistory(Integer id, String userId) {
        Integer numericUserId = parseUserId(userId);

        PlantHistory history = plantHistoryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Histórico da planta não encontrado."));

        Integer ownerId = history.getPlanta().getPlantacao().getUsuario().getId();
        if (!ownerId.equals(numericUserId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Histórico da planta não encontrado.");
        }

        String fileName = history.getFotoUrl();

        plantHistoryRepository.delete(history);

        if (fileName != null && !fileName.isBlank()) {
            bucketService.delete(fileName);
        }
    }

    private MediaType resolveType(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "O arquivo de imagem não pode estar vazio.");
        }

        String contentType = file.getContentType();
        if (contentType == null || contentType.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Content-Type do arquivo não informado.");
        }

        MediaType mediaType;
        try {
            mediaType = MediaType.parseMediaType(contentType);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Content-Type do arquivo inválido.",
                    e);
        }

        if (!MediaType.IMAGE_PNG.isCompatibleWith(mediaType) && !MediaType.IMAGE_JPEG.isCompatibleWith(mediaType)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Apenas arquivos de imagem nos formatos PNG ou JPEG são permitidos.");
        }

        return mediaType;
    }

    private String extensionFor(MediaType type) {
        return MediaType.IMAGE_PNG.equals(type) ? ".png" : ".jpg";
    }

    private String uploadImageToStorage(MultipartFile file, MediaType type) {
        String s3Key = UUID.randomUUID() + extensionFor(type);

        try (InputStream is = file.getInputStream()) {
            bucketService.upload(new BucketFile(s3Key, is, type, file.getSize()));
        } catch (IOException e) {
            throw new UncheckedIOException("Erro ao ler o arquivo enviado", e);
        }

        return s3Key;
    }

    private Plant findOwnedPlant(Integer plantId, String userId) {
        Integer numericUserId = parseUserId(userId);
        return plantRepository
                .findByIdAndPlantacao_Usuario_Id(plantId, numericUserId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Planta não encontrada."));
    }

    private Integer parseUserId(String userId) {
        try {
            return Integer.parseInt(userId);
        } catch (NumberFormatException exception) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Identidade do usuário autenticado inválida.");
        }
    }
}
