package tn.esprit.backend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import tn.esprit.backend.dto.request.EntrepriseRequestDTO;
import tn.esprit.backend.dto.request.EntrepriseUpdateDTO;
import tn.esprit.backend.dto.response.EntrepriseResponseDTO;
import tn.esprit.backend.service.IEntrepriseService;

import java.util.List;

@RestController
@CrossOrigin("*")
@RequestMapping("/entreprise")
@RequiredArgsConstructor
public class EntrepriseController {

    private final IEntrepriseService service;

    @PostMapping("/add")
    public EntrepriseResponseDTO addEntreprise(
            @Valid @RequestBody EntrepriseRequestDTO dto) {
        return service.addEntreprise(dto);
    }

    @PutMapping("/update")
    public EntrepriseResponseDTO updateEntreprise(
            @Valid @RequestBody EntrepriseUpdateDTO dto) {
        return service.updateEntreprise(dto);
    }

    @DeleteMapping("/delete/{id}")
    public void deleteEntreprise(@PathVariable Long id) {
        service.deleteEntreprise(id);
    }

    @GetMapping("/get/{id}")
    public EntrepriseResponseDTO getEntrepriseById(
            @PathVariable Long id) {
        return service.getEntrepriseById(id);
    }

    @GetMapping("/all")
    public List<EntrepriseResponseDTO> getAllEntreprises() {
        return service.getAllEntreprises();
    }
}
