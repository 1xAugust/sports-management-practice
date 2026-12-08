package com.sports.management.tournament.controller;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
@RestController
public class InstanceInfoController {
    @Value("${eureka.instance.instance-id}") String instance;
    @Value("${server.port}") int port;
    @GetMapping("/api/v1/instance-info")
    public Map<String,Object> info(){return Map.of("serviceName","TOURNAMENT-SERVICE","instanceId",instance,"instancePort",port);}
}