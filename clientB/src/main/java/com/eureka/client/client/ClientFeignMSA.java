package com.eureka.client.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.eureka.client.dto.EntityADto;

@FeignClient(name = "ms-a")
public interface ClientFeignMSA {
    @PostMapping("/api/entity-a/by-ids")
    List<EntityADto> obtenerDTOsDelMSA(@RequestBody List<Integer> ids);
}
