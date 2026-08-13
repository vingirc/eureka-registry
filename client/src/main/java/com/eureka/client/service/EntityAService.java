package com.eureka.client.service;

import java.net.URI;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.eureka.client.dto.EntityADto;
import com.eureka.client.entity.EntityA;
import com.eureka.client.repository.EntityARepository;

@Service
public class EntityAService {

    private final EntityARepository repository;

    public EntityAService(EntityARepository repository) {
        this.repository = repository;
    }

    public EntityADto create(EntityADto dto) {
        EntityA entity = new EntityA(dto.getNombreA());
        EntityA saved = repository.save(entity);
        return mapToDto(saved);
    }

    public List<EntityADto> findAll() {
        return repository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public List<EntityADto> findAllByIDs(List<Integer> ids) {
        List<Long> longIds = ids.stream()
                .map(Integer::longValue)
                .collect(Collectors.toList());
        return repository.findAllById(longIds).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public Optional<EntityADto> findById(int id) {
        return repository.findById((long) id)
                .map(this::mapToDto);
    }

    public Optional<EntityADto> update(int id, EntityADto dto) {
        return repository.findById((long) id)
                .map(entity -> {
                    entity.setNombreA(dto.getNombreA());
                    return mapToDto(repository.save(entity));
                });
    }

    public boolean delete(int id) {
        return repository.findById((long) id)
                .map(entity -> {
                    repository.delete(entity);
                    return true;
                })
                .orElse(false);
    }

    private EntityADto mapToDto(EntityA entity) {
        return new EntityADto(entity.getId(), entity.getNombreA());
    }
}
