package tn.esprit.backend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import tn.esprit.backend.dto.request.ProjetDetailleRequestDTO;
import tn.esprit.backend.dto.request.ProjetDetailleUpdateDTO;
import tn.esprit.backend.dto.response.ProjetDetailleResponseDTO;
import tn.esprit.backend.service.IProjetDetailleService;

import java.util.List;

@RestController
@RequestMapping("/projet-detaille")
@RequiredArgsConstructor
@CrossOrigin("*")
public class ProjetDetailleController {

    private final IProjetDetailleService projetDetailleService;

    @PostMapping("/add")
    public ProjetDetailleResponseDTO addProjetDetaille(
            @Valid @RequestBody ProjetDetailleRequestDTO dto) {
        return projetDetailleService.addProjetDetaille(dto);
    }

    @PutMapping("/update")
    public ProjetDetailleResponseDTO updateProjetDetaille(
            @Valid @RequestBody ProjetDetailleUpdateDTO dto) {
        return projetDetailleService.updateProjetDetaille(dto);
    }

    @DeleteMapping("/delete/{id}")
    public void deleteProjetDetaille(@PathVariable Long id) {
        projetDetailleService.deleteProjetDetaille(id);
    }

    @GetMapping("/get/{id}")
    public ProjetDetailleResponseDTO getProjetDetailleById(
            @PathVariable Long id) {
        return projetDetailleService.getProjetDetailleById(id);
    }

    @GetMapping("/all")
    public List<ProjetDetailleResponseDTO> getAllProjetsDetailles() {
        return projetDetailleService.getAllProjetsDetailles();
    }

    @GetMapping("/by-projet/{projetId}")
    public List<ProjetDetailleResponseDTO> getProjetDetaillesByProjet(
            @PathVariable Long projetId) {
        return projetDetailleService.getProjetDetaillesByProjet(projetId);
    }

    @PutMapping("/assign-projet/{projetDetailleId}/{projetId}")
    public ProjetDetailleResponseDTO assignProjetDetailleToProjet(
            @PathVariable Long projetDetailleId,
            @PathVariable Long projetId) {

        return projetDetailleService.assignProjetDetailleToProjet(
                projetDetailleId, projetId);
    }
}
