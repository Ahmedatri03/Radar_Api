package org.example.controller;

import org.example.service.TrafficService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/traffic")
public class TrafficController {

    private final TrafficService trafficService;

    public TrafficController(TrafficService trafficService) {
        this.trafficService = trafficService;
    }

    @GetMapping("/total")
    public Map<String, Integer> getTotal() {
        int total = trafficService.getTotalCount();
        return Map.of("total", total);
    }

    @GetMapping("/sensors")
    public List<String> getSensors() {
        return trafficService.getSensorNames();
    }

    @GetMapping("/sensor/{id}")
    public ResponseEntity<Map<String, Object>> getSensor(@PathVariable String id) {
        Optional<Integer> count = trafficService.getCountForSensor(id);
        if (count.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(Map.of(
                "sensorId", id,
                "count", count.get()
        ));
    }
}
