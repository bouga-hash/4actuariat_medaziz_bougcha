package tn.esprit.backend.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.backend.dto.request.ProjetRequestDTO;
import tn.esprit.backend.dto.request.ProjetUpdateDTO;
import tn.esprit.backend.dto.response.ProjetResponseDTO;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.exception.ResourceNotFoundException;
import tn.esprit.backend.mapper.ProjetMapper;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.IProjetService;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProjetServiceImpl implements IProjetService {

    private final ProjetRepository repository;

    @Override
    @Transactional
    public ProjetResponseDTO addProjet(ProjetRequestDTO dto) {
        Projet entity = ProjetMapper.toEntity(dto);
        return ProjetMapper.toDTO(repository.save(entity));
    }

    @Override
    @Transactional
    public ProjetResponseDTO updateProjet(ProjetUpdateDTO dto) {
        Projet entity = findEntity(dto.id());
        ProjetMapper.updateEntity(entity, dto);
        return ProjetMapper.toDTO(repository.save(entity));
    }

    @Override
    @Transactional
    public void deleteProjet(Long id) {
        repository.delete(findEntity(id));
    }

    @Override
    public ProjetResponseDTO getProjetById(Long id) {
        return ProjetMapper.toDTO(findEntity(id));
    }

    @Override
    public List<ProjetResponseDTO> getAllProjets() {
        return repository.findAll()
                .stream()
                .map(ProjetMapper::toDTO)
                .toList();
    }

    private Projet findEntity(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Projet", id));
    }
}
