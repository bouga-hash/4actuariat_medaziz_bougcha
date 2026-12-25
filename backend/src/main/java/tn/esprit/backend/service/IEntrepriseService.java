package tn.esprit.backend.service;

import tn.esprit.backend.dto.request.EntrepriseRequestDTO;
import tn.esprit.backend.dto.request.EntrepriseUpdateDTO;
import tn.esprit.backend.dto.response.EntrepriseResponseDTO;

import java.util.List;

public interface IEntrepriseService {

    EntrepriseResponseDTO addEntreprise(EntrepriseRequestDTO dto);

    EntrepriseResponseDTO updateEntreprise(EntrepriseUpdateDTO dto);

    void deleteEntreprise(Long id);

    EntrepriseResponseDTO getEntrepriseById(Long id);

    List<EntrepriseResponseDTO> getAllEntreprises();
}
