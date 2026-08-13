package com.eureka.client.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.eureka.client.entity.EntityA;

@Repository
public interface EntityARepository extends JpaRepository<EntityA, Long> {
}