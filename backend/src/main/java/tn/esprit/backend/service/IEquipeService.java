package tn.esprit.backend.service;

import tn.esprit.backend.dto.request.EquipeRequestDTO;
import tn.esprit.backend.dto.request.EquipeUpdateDTO;
import tn.esprit.backend.dto.response.EquipeResponseDTO;

import java.util.List;

public interface IEquipeService {

    EquipeResponseDTO addEquipe(EquipeRequestDTO dto);

    EquipeResponseDTO updateEquipe(EquipeUpdateDTO dto);

    void deleteEquipe(Long id);

    EquipeResponseDTO getEquipeById(Long id);

    List<EquipeResponseDTO> getAllEquipes();

    List<EquipeResponseDTO> getEquipesByEntreprise(Long entrepriseId);

    EquipeResponseDTO assignEquipeToEntreprise(
            Long equipeId, Long entrepriseId);

    EquipeResponseDTO assignEquipeToProjet(
            Long equipeId, Long projetId);
}
