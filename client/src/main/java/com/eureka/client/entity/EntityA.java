package com.eureka.client.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class EntityA {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nombreA;

    public EntityA() {}

    public EntityA(String nombreA) {
        this.nombreA = nombreA;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombreA() { return nombreA; }
    public void setNombreA(String nombreA) { this.nombreA = nombreA; }
}