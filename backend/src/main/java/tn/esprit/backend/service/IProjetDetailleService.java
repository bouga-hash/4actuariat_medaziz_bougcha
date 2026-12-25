package tn.esprit.backend.service;

import tn.esprit.backend.dto.request.ProjetDetailleRequestDTO;
import tn.esprit.backend.dto.request.ProjetDetailleUpdateDTO;
import tn.esprit.backend.dto.response.ProjetDetailleResponseDTO;

import java.util.List;

public interface IProjetDetailleService {

    ProjetDetailleResponseDTO addProjetDetaille(
            ProjetDetailleRequestDTO dto);

    ProjetDetailleResponseDTO updateProjetDetaille(
            ProjetDetailleUpdateDTO dto);

    void deleteProjetDetaille(Long id);

    ProjetDetailleResponseDTO getProjetDetailleById(Long id);

    List<ProjetDetailleResponseDTO> getAllProjetsDetailles();

    List<ProjetDetailleResponseDTO> getProjetDetaillesByProjet(
            Long projetId);

    ProjetDetailleResponseDTO assignProjetDetailleToProjet(
            Long projetDetailleId, Long projetId);
}
