package com.eureka.client.dto;

public class EntityBDto {

    private Long id;
    private String nombreB;

    public EntityBDto() {}

    public EntityBDto(String nombreB) {
        this.nombreB = nombreB;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombreB() {
        return nombreB;
    }

    public void setNombreB(String nombreB) {
        this.nombreB = nombreB;
    }
}