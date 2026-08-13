package com.eureka.client.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.eureka.client.entity.EntityB;

@Repository
public interface EntityBRepository extends JpaRepository<EntityB, Long> {
}