package tn.esprit.backend.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.backend.dto.request.EquipeRequestDTO;
import tn.esprit.backend.dto.request.EquipeUpdateDTO;
import tn.esprit.backend.dto.response.EquipeResponseDTO;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.exception.ResourceNotFoundException;
import tn.esprit.backend.mapper.EquipeMapper;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.repository.EquipeRepository;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.IEquipeService;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EquipeServiceImpl implements IEquipeService {

    private final EquipeRepository equipeRepository;
    private final EntrepriseRepository entrepriseRepository;
    private final ProjetRepository projetRepository;

    @Override
    @Transactional
    public EquipeResponseDTO addEquipe(EquipeRequestDTO dto) {
        Entreprise entreprise = dto.entreprise() == null
                ? null
                : findEntreprise(dto.entreprise().id());

        Equipe equipe = EquipeMapper.toEntity(dto, entreprise);

        return EquipeMapper.toDTO(equipeRepository.save(equipe));
    }

    @Override
    @Transactional
    public EquipeResponseDTO updateEquipe(EquipeUpdateDTO dto) {
        Equipe equipe = findEquipe(dto.id());

        Entreprise entreprise = dto.entreprise() == null
                ? equipe.getEntreprise()
                : findEntreprise(dto.entreprise().id());

        EquipeMapper.updateEntity(equipe, dto, entreprise);

        return EquipeMapper.toDTO(equipeRepository.save(equipe));
    }

    @Override
    @Transactional
    public void deleteEquipe(Long id) {
        equipeRepository.delete(findEquipe(id));
    }

    @Override
    public EquipeResponseDTO getEquipeById(Long id) {
        return EquipeMapper.toDTO(findEquipe(id));
    }

    @Override
    public List<EquipeResponseDTO> getAllEquipes() {
        return equipeRepository.findAll()
                .stream()
                .map(EquipeMapper::toDTO)
                .toList();
    }

    @Override
    public List<EquipeResponseDTO> getEquipesByEntreprise(
            Long entrepriseId) {

        findEntreprise(entrepriseId);

        return equipeRepository.findByEntrepriseId(entrepriseId)
                .stream()
                .map(EquipeMapper::toDTO)
                .toList();
    }

    @Override
    @Transactional
    public EquipeResponseDTO assignEquipeToEntreprise(
            Long equipeId, Long entrepriseId) {

        Equipe equipe = findEquipe(equipeId);
        Entreprise entreprise = findEntreprise(entrepriseId);

        equipe.setEntreprise(entreprise);

        return EquipeMapper.toDTO(equipeRepository.save(equipe));
    }

    @Override
    @Transactional
    public EquipeResponseDTO assignEquipeToProjet(
            Long equipeId, Long projetId) {

        Equipe equipe = findEquipe(equipeId);

        Projet projet = projetRepository.findById(projetId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Projet", projetId));

        boolean alreadyAssigned = equipe.getProjets()
                .stream()
                .anyMatch(p -> Objects.equals(p.getId(), projetId));

        if (alreadyAssigned) {
            return EquipeMapper.toDTO(equipe);
        }

        equipe.getProjets().add(projet);

        return EquipeMapper.toDTO(equipeRepository.save(equipe));
    }

    private Equipe findEquipe(Long id) {
        return equipeRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Equipe", id));
    }

    private Entreprise findEntreprise(Long id) {
        return entrepriseRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Entreprise", id));
    }
}
