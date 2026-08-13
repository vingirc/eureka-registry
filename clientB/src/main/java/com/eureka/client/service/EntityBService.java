package com.eureka.client.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import feign.FeignException;

import com.eureka.client.client.ClientFeignMSA;
import com.eureka.client.dto.EntityADto;
import com.eureka.client.dto.EntityBDto;
import com.eureka.client.dto.EntityBDtoList;
import com.eureka.client.dto.EntityBEntityADto;
import com.eureka.client.entity.EntityB;
import com.eureka.client.entity.EntityBEntityA;
import com.eureka.client.repository.EntityBRepository;

@Service
public class EntityBService {

    private final EntityBRepository repository;
    private final ClientFeignMSA clientFeignMSA;

    public EntityBService(EntityBRepository repository, ClientFeignMSA clientFeignMSA) {
        this.repository = repository;
        this.clientFeignMSA = clientFeignMSA;
    }

    public List<EntityBDto> getAll() {
        return repository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EntityBDtoList> findAll() {
        List<EntityB> datosB = repository.findAll();

        List<Integer> idsRelacionados = datosB.stream()
                .flatMap(relacion -> relacion.getListaConEntityA() == null ? java.util.stream.Stream.empty() : relacion.getListaConEntityA().stream())
                .map(EntityBEntityA::getEntityAId)
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.toList());

        Map<Integer, String> entidadAIdNombreAMap = new HashMap<>();
        if (!idsRelacionados.isEmpty()) {
            try {
                List<EntityADto> listaEntityADtos = clientFeignMSA.obtenerDTOsDelMSA(idsRelacionados);
                if (listaEntityADtos != null) {
                    for (EntityADto dto : listaEntityADtos) {
                        if (dto != null && dto.getId() != null) {
                            entidadAIdNombreAMap.put(dto.getId().intValue(), dto.getNombreA());
                        }
                    }
                }
            } catch (FeignException e) {
                entidadAIdNombreAMap.clear();
            }
        }

        return datosB.stream().map(e -> {
            EntityBDtoList dto = new EntityBDtoList();
            dto.setId(e.getId());
            dto.setNombreB(e.getNombreB());
            if (e.getListaConEntityA() != null && !e.getListaConEntityA().isEmpty()) {
                EntityBEntityA relacion = e.getListaConEntityA().get(0);
                if (relacion != null && relacion.getEntityAId() != null) {
                    String nombreA = entidadAIdNombreAMap.get(relacion.getEntityAId());
                    dto.setNombreA(nombreA != null ? nombreA : "Sin dato de MSA");
                } else {
                    dto.setNombreA("Sin dato de MSA");
                }
            } else {
                dto.setNombreA("Sin dato de MSA");
            }
            return dto;
        }).collect(Collectors.toList());
    }

    public EntityBDto create(EntityBDto dto) {
        EntityB entity = toEntity(dto);
        return toDto(repository.save(entity));
    }

    @Transactional
    public Optional<EntityBDto> addEntityAToEntityB(int entityBId, EntityBEntityADto dto) {
        return repository.findById((long) entityBId).map(entityB -> {
            EntityBEntityA relation = new EntityBEntityA();
            relation.setEntityAId(dto.getEntityAId());

            if (entityB.getListaConEntityA() == null) {
                entityB.setListaConEntityA(new ArrayList<>());
            }

            entityB.getListaConEntityA().add(relation);
            return toDto(repository.save(entityB));
        });
    }

    private EntityBDto toDto(EntityB e) {
        if (e == null) return null;
        EntityBDto d = new EntityBDto();
        d.setId(e.getId());
        d.setNombreB(e.getNombreB());
        return d;
    }

    private EntityB toEntity(EntityBDto d) {
        if (d == null) return null;
        EntityB e = new EntityB();
        e.setId(d.getId());
        e.setNombreB(d.getNombreB());
        return e;
    }
}
