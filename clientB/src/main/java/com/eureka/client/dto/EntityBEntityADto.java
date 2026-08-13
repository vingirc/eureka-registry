package com.eureka.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class EntityBEntityADto {
    private Integer id;
    private Integer entityAId;

    public EntityBEntityADto() {}

    public EntityBEntityADto(Integer id, Integer entityAId) {
        this.id = id;
        this.entityAId = entityAId;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getEntityAId() {
        return entityAId;
    }

    public void setEntityAId(Integer entityAId) {
        this.entityAId = entityAId;
    }

    @Override
    public String toString() {
        return "EntityBEntityADto [id=" + id + ", entityAId=" + entityAId + "]";
    }
}
