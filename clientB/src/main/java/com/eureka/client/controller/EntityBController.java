package com.eureka.client.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.eureka.client.dto.EntityBDto;
import com.eureka.client.dto.EntityBDtoList;
import com.eureka.client.dto.EntityBEntityADto;
import com.eureka.client.service.EntityBService;

@RestController
@RequestMapping("/api/entity-b")
public class EntityBController {

    private final EntityBService service;

    public EntityBController(EntityBService service) {
        this.service = service;
    }

    @GetMapping
    public List<EntityBDtoList> getAll() {
        return service.findAll();
    }

    @PostMapping
    public ResponseEntity<EntityBDto> create(@RequestBody EntityBDto dto) {
        EntityBDto savedEntity = service.create(dto);
        return new ResponseEntity<>(savedEntity, HttpStatus.CREATED);
    }

    @PostMapping("/{entityBId}/entity-a")
    public ResponseEntity<EntityBDto> addEntityAToEntityB(@PathVariable int entityBId, @RequestBody(required = false) Map<String, Object> body) {
        if (body == null || body.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        Object entityAIdValue = body.get("entityAId");
        Integer entityAId = null;
        if (entityAIdValue instanceof Number number) {
            entityAId = number.intValue();
        } else if (entityAIdValue instanceof String stringValue) {
            try {
                entityAId = Integer.valueOf(stringValue);
            } catch (NumberFormatException ignored) {
                return ResponseEntity.badRequest().build();
            }
        }

        if (entityAId == null || entityAId <= 0) {
            return ResponseEntity.badRequest().build();
        }

        EntityBEntityADto dto = new EntityBEntityADto();
        dto.setEntityAId(entityAId);
        return service.addEntityAToEntityB(entityBId, dto)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}