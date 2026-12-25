package tn.esprit.backend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import tn.esprit.backend.dto.request.EquipeRequestDTO;
import tn.esprit.backend.dto.request.EquipeUpdateDTO;
import tn.esprit.backend.dto.response.EquipeResponseDTO;
import tn.esprit.backend.service.IEquipeService;

import java.util.List;

@RestController
@RequestMapping("/equipe")
@RequiredArgsConstructor
@CrossOrigin("*")
public class EquipeController {

    private final IEquipeService equipeService;

    @PostMapping("/add")
    public EquipeResponseDTO addEquipe(
            @Valid @RequestBody EquipeRequestDTO dto) {
        return equipeService.addEquipe(dto);
    }

    @PutMapping("/update")
    public EquipeResponseDTO updateEquipe(
            @Valid @RequestBody EquipeUpdateDTO dto) {
        return equipeService.updateEquipe(dto);
    }

    @DeleteMapping("/delete/{id}")
    public void deleteEquipe(@PathVariable Long id) {
        equipeService.deleteEquipe(id);
    }

    @GetMapping("/get/{id}")
    public EquipeResponseDTO getEquipeById(@PathVariable Long id) {
        return equipeService.getEquipeById(id);
    }

    @GetMapping("/all")
    public List<EquipeResponseDTO> getAllEquipes() {
        return equipeService.getAllEquipes();
    }

    @GetMapping("/by-entreprise/{entrepriseId}")
    public List<EquipeResponseDTO> getEquipesByEntreprise(
            @PathVariable Long entrepriseId) {
        return equipeService.getEquipesByEntreprise(entrepriseId);
    }

    @PutMapping("/assign-entreprise/{equipeId}/{entrepriseId}")
    public EquipeResponseDTO assignEquipeToEntreprise(
            @PathVariable Long equipeId,
            @PathVariable Long entrepriseId) {
        return equipeService.assignEquipeToEntreprise(
                equipeId, entrepriseId);
    }

    @PutMapping("/assign-projet/{equipeId}/{projetId}")
    public EquipeResponseDTO assignEquipeToProjet(
            @PathVariable Long equipeId,
            @PathVariable Long projetId) {
        return equipeService.assignEquipeToProjet(equipeId, projetId);
    }
}
