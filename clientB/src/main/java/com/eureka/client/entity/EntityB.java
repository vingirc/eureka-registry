package com.eureka.client.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.CascadeType;
import java.util.List;

@Entity
public class EntityB {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nombreB;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "entityb_id")
    private List<EntityBEntityA> listaConEntityA;

    public EntityB() {}

    public EntityB(String nombreB) {
        this.nombreB = nombreB;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombreB() { return nombreB; }
    public void setNombreB(String nombreB) { this.nombreB = nombreB; }
    public List<EntityBEntityA> getListaConEntityA() { return listaConEntityA; }
    public void setListaConEntityA(List<EntityBEntityA> listaConEntityA) { this.listaConEntityA = listaConEntityA; }
}