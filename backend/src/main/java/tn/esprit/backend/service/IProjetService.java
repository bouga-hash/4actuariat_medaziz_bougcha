package tn.esprit.backend.service;

import tn.esprit.backend.dto.request.ProjetRequestDTO;
import tn.esprit.backend.dto.request.ProjetUpdateDTO;
import tn.esprit.backend.dto.response.ProjetResponseDTO;

import java.util.List;

public interface IProjetService {

    ProjetResponseDTO addProjet(ProjetRequestDTO dto);

    ProjetResponseDTO updateProjet(ProjetUpdateDTO dto);

    void deleteProjet(Long id);

    ProjetResponseDTO getProjetById(Long id);

    List<ProjetResponseDTO> getAllProjets();
}
