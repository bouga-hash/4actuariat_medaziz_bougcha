package tn.esprit.backend.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.backend.dto.request.EntrepriseRequestDTO;
import tn.esprit.backend.dto.request.EntrepriseUpdateDTO;
import tn.esprit.backend.dto.response.EntrepriseResponseDTO;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.exception.ResourceNotFoundException;
import tn.esprit.backend.mapper.EntrepriseMapper;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.service.IEntrepriseService;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EntrepriseServiceImpl implements IEntrepriseService {

    private final EntrepriseRepository repository;

    @Override
    @Transactional
    public EntrepriseResponseDTO addEntreprise(EntrepriseRequestDTO dto) {
        Entreprise entity = EntrepriseMapper.toEntity(dto);
        return EntrepriseMapper.toDTO(repository.save(entity));
    }

    @Override
    @Transactional
    public EntrepriseResponseDTO updateEntreprise(EntrepriseUpdateDTO dto) {
        Entreprise entity = findEntity(dto.id());
        EntrepriseMapper.updateEntity(entity, dto);
        return EntrepriseMapper.toDTO(repository.save(entity));
    }

    @Override
    @Transactional
    public void deleteEntreprise(Long id) {
        repository.delete(findEntity(id));
    }

    @Override
    public EntrepriseResponseDTO getEntrepriseById(Long id) {
        return EntrepriseMapper.toDTO(findEntity(id));
    }

    @Override
    public List<EntrepriseResponseDTO> getAllEntreprises() {
        return repository.findAll()
                .stream()
                .map(EntrepriseMapper::toDTO)
                .toList();
    }

    private Entreprise findEntity(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Entreprise", id));
    }
}
