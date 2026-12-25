package tn.esprit.backend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import tn.esprit.backend.dto.request.ProjetRequestDTO;
import tn.esprit.backend.dto.request.ProjetUpdateDTO;
import tn.esprit.backend.dto.response.ProjetResponseDTO;
import tn.esprit.backend.service.IProjetService;

import java.util.List;

@RestController
@CrossOrigin("*")
@RequestMapping("/projet")
@RequiredArgsConstructor
public class ProjetController {

    private final IProjetService service;

    @PostMapping("/add")
    public ProjetResponseDTO addProjet(
            @Valid @RequestBody ProjetRequestDTO dto) {
        return service.addProjet(dto);
    }

    @PutMapping("/update")
    public ProjetResponseDTO updateProjet(
            @Valid @RequestBody ProjetUpdateDTO dto) {
        return service.updateProjet(dto);
    }

    @DeleteMapping("/delete/{id}")
    public void deleteProjet(@PathVariable Long id) {
        service.deleteProjet(id);
    }

    @GetMapping("/get/{id}")
    public ProjetResponseDTO getProjetById(
            @PathVariable Long id) {
        return service.getProjetById(id);
    }

    @GetMapping("/all")
    public List<ProjetResponseDTO> getAllProjets() {
        return service.getAllProjets();
    }
}
