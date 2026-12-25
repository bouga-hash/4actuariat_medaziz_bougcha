package tn.esprit.backend.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.backend.dto.request.ProjetDetailleRequestDTO;
import tn.esprit.backend.dto.request.ProjetDetailleUpdateDTO;
import tn.esprit.backend.dto.response.ProjetDetailleResponseDTO;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.exception.ResourceNotFoundException;
import tn.esprit.backend.mapper.ProjetDetailleMapper;
import tn.esprit.backend.repository.ProjetDetailleRepository;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.IProjetDetailleService;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProjetDetailleServiceImpl
        implements IProjetDetailleService {

    private final ProjetDetailleRepository projetDetailleRepository;
    private final ProjetRepository projetRepository;

    @Override
    @Transactional
    public ProjetDetailleResponseDTO addProjetDetaille(
            ProjetDetailleRequestDTO dto) {

        ProjetDetaille entity = ProjetDetailleMapper.toEntity(dto);

        return ProjetDetailleMapper.toDTO(
                projetDetailleRepository.save(entity));
    }

    @Override
    @Transactional
    public ProjetDetailleResponseDTO updateProjetDetaille(
            ProjetDetailleUpdateDTO dto) {

        ProjetDetaille entity = findEntity(dto.id());

        ProjetDetailleMapper.updateEntity(entity, dto);

        return ProjetDetailleMapper.toDTO(
                projetDetailleRepository.save(entity));
    }

    @Override
    @Transactional
    public void deleteProjetDetaille(Long id) {
        projetDetailleRepository.delete(findEntity(id));
    }

    @Override
    public ProjetDetailleResponseDTO getProjetDetailleById(Long id) {
        return ProjetDetailleMapper.toDTO(findEntity(id));
    }

    @Override
    public List<ProjetDetailleResponseDTO> getAllProjetsDetailles() {
        return projetDetailleRepository.findAll()
                .stream()
                .map(ProjetDetailleMapper::toDTO)
                .toList();
    }

    @Override
    public List<ProjetDetailleResponseDTO> getProjetDetaillesByProjet(
            Long projetId) {

        findProjet(projetId);

        return projetDetailleRepository.findByProjetId(projetId)
                .stream()
                .map(ProjetDetailleMapper::toDTO)
                .toList();
    }

    @Override
    @Transactional
    public ProjetDetailleResponseDTO assignProjetDetailleToProjet(
            Long projetDetailleId, Long projetId) {

        ProjetDetaille entity = findEntity(projetDetailleId);
        Projet projet = findProjet(projetId);

        entity.setProjet(projet);

        return ProjetDetailleMapper.toDTO(
                projetDetailleRepository.save(entity));
    }

    private ProjetDetaille findEntity(Long id) {
        return projetDetailleRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "ProjetDetaille", id));
    }

    private Projet findProjet(Long id) {
        return projetRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Projet", id));
    }
}
