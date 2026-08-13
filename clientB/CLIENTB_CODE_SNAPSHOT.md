# Microservicio B - Código completo

## ClientApplication.java

```java
package com.eureka.client;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class ClientApplication {

    public static void main(String[] args) {
        SpringApplication.run(ClientApplication.class, args);
    }
}
```

## EntityB.java

```java
package com.eureka.client.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class EntityB {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nombreB;

    public EntityB() {}

    public EntityB(String nombreB) {
        this.nombreB = nombreB;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombreB() { return nombreB; }
    public void setNombreB(String nombreB) { this.nombreB = nombreB; }
}
```

## EntityBRepository.java

```java
package com.eureka.client.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.eureka.client.entity.EntityB;

@Repository
public interface EntityBRepository extends JpaRepository<EntityB, Long> {
}
```

## EntityBDto.java

```java
package com.eureka.client.dto;

public class EntityBDto {

    private String nombreB;

    public EntityBDto() {}

    public EntityBDto(String nombreB) {
        this.nombreB = nombreB;
    }

    public String getNombreB() {
        return nombreB;
    }

    public void setNombreB(String nombreB) {
        this.nombreB = nombreB;
    }
}
```

## EntityBController.java

```java
package com.eureka.client.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.eureka.client.dto.EntityBDto;
import com.eureka.client.entity.EntityB;
import com.eureka.client.repository.EntityBRepository;

@RestController
@RequestMapping("/api/entity-b")
public class EntityBController {

    @Autowired
    private EntityBRepository repository;

    // GET - Obtener todos los registros
    @GetMapping
    public List<EntityB> getAll() {
        return repository.findAll();
    }

    // POST - Crear un nuevo registro
    @PostMapping
    public ResponseEntity<EntityB> create(@RequestBody EntityBDto dto) {
        EntityB entity = new EntityB(dto.getNombreB());
        EntityB savedEntity = repository.save(entity);
        return new ResponseEntity<>(savedEntity, HttpStatus.CREATED);
    }
}
```

## application.properties

```properties
spring.application.name=clientB
server.port=8082

# Eureka client
eureka.client.service-url.defaultZone=http://localhost:8761/eureka/

# H2 Database
spring.datasource.url=jdbc:h2:mem:msbDB
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.h2.console.enabled=true
spring.jpa.hibernate.ddl-auto=create-drop
```
