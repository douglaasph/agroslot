package io.github.douglaasph.agroslot.service;

import java.util.List;
import java.util.Optional;

import io.github.douglaasph.agroslot.dto.PlantationResponse;
import io.github.douglaasph.agroslot.repository.PlantRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import io.github.douglaasph.agroslot.model.Plantation;
import io.github.douglaasph.agroslot.repository.PlantationRepository;

@Service
public class PlantationService {
    private final PlantationRepository plantationRepository;
    private final UserService userService;
    private final PlantRepository plantRepository;

    public PlantationService(
            PlantationRepository plantationRepository,
            UserService userService,
            PlantRepository plantRepository
    ) {
        this.plantationRepository = plantationRepository;
        this.userService = userService;
        this.plantRepository = plantRepository;
    }

    public PlantationResponse create(
        String nome, 
        Integer colunas, 
        Integer linhas, 
        String userId) {

        Plantation plantation = new Plantation();
        plantation.setNome(nome);
        plantation.setColunas(colunas);
        plantation.setLinhas(linhas);
        plantation.setCapacidade(calcularCapacidade(linhas, colunas));
        plantation.setUsuario(
                userService.findUserById(userId));

        Plantation created = plantationRepository.save(plantation);
        return PlantationResponse.from(created, 0L);
    }

    public List<PlantationResponse> findAllByUser(String userId) {
        Integer numericUserId = parseUserId(userId);

        return plantationRepository.findByUsuarioId(numericUserId)
                .stream()
                .map(plantation -> PlantationResponse.from(
                        plantation,
                        countOccupiedSlots(plantation.getId())))
                .toList();
    }

    public PlantationResponse findByIdAndUser(String id, String userId) {
        Integer numericPlantationId = parseIntegerId(id);
        Integer numericUserId = parseUserId(userId);

        Plantation plantation = plantationRepository.findByIdAndUsuarioId(numericPlantationId, numericUserId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Plantation not found"));

        long slotsOcupados = countOccupiedSlots(plantation.getId());

        return PlantationResponse.from(plantation, slotsOcupados);
    }

    @Transactional
    public PlantationResponse update(
        Integer plantationId,
        String userId,
        String nome,
        Integer colunas,
        Integer linhas
    ) {

        Plantation plantation = findOwnedPlantation(plantationId, userId);

        if (nome != null && !nome.isBlank()) {
            plantation.setNome(nome.trim());
        }

        if (colunas != null) {
            plantation.setColunas(colunas);
        }

        if (linhas != null) {
            plantation.setLinhas(linhas);
        }

        plantation.setCapacidade(
                calcularCapacidade(
                        plantation.getLinhas(),
                        plantation.getColunas()));

        Plantation updated = plantationRepository.save(plantation);

        long slotsOcupados = countOccupiedSlots(updated.getId());

        return PlantationResponse.from(updated, slotsOcupados);
    }

    @Transactional
    public void delete(Integer plantationId, String userId) {
        Plantation plantation = findOwnedPlantation(plantationId, userId);
        plantationRepository.delete(plantation);
    }

    private Plantation findOwnedPlantation(Integer plantationId, String userId) {
        Integer numericUserId = parseUserId(userId);

        return plantationRepository
                .findByIdAndUsuarioId(plantationId, numericUserId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Plantação não encontrada."));
    }

    private Long countOccupiedSlots(Integer plantationId) {
        return plantRepository.countByPlantacao_Id(plantationId);
    }

    private Integer calcularCapacidade(Integer linhas, Integer colunas) {
        if (linhas == null || colunas == null
                || linhas <= 0 || colunas <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Linhas e colunas devem ser maiores que zero.");
        }

        try {
            return Math.multiplyExact(linhas, colunas);
        } catch (ArithmeticException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A capacidade calculada excede o limite permitido.");
        }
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

    private Integer parseIntegerId(String id) {
        try {
            return Integer.parseInt(id);
        } catch (NumberFormatException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "ID da plantação inválido.");
        }
    }
}
