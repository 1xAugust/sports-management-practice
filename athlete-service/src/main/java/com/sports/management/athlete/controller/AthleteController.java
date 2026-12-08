package com.sports.management.athlete.controller;

import com.sports.management.athlete.dto.PageResponse;
import com.sports.management.athlete.model.Athlete;
import com.sports.management.athlete.service.AthleteService;
import com.sports.management.exception.ResourceNotFoundException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/athletes")
@Tag(name = "Athlete API", description = "RESTful API quản lý vận động viên – phiên bản v1")
public class AthleteController {

    private final AthleteService athleteService;

    public AthleteController(AthleteService athleteService) {
        this.athleteService = athleteService;
    }

    @GetMapping("/hello")
    @Operation(summary = "Kiểm tra Athlete Service")
    public ResponseEntity<Map<String, String>> hello() {
        return ResponseEntity.ok(Map.of("message", "Welcome to Athlete Service", "version", "v1"));
    }

    @GetMapping("/info")
    @Operation(summary = "Thông tin Athlete Service")
    public ResponseEntity<Map<String, Object>> info() {
        return ResponseEntity.ok(Map.of("service", "Athlete Service", "version", "v1", "status", "UP"));
    }

    @GetMapping("/statistics")
    @Operation(summary = "Thống kê vận động viên")
    public ResponseEntity<Map<String, Object>> statistics() {
        return ResponseEntity.ok(athleteService.getStatistics());
    }

    @GetMapping
    @Operation(summary = "Tìm kiếm, lọc, sắp xếp và phân trang vận động viên")
    public ResponseEntity<PageResponse<Athlete>> getAthletes(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) String healthStatus,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id,asc") String sort) {
        return ResponseEntity.ok(athleteService.searchAthletes(
                name, keyword, gender, healthStatus, page, size, sort));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Lấy thông tin vận động viên theo ID")
    public ResponseEntity<Athlete> getAthleteById(@PathVariable Long id, Authentication authentication) {
        Athlete athlete = athleteService.getAthleteForCaller(id, authentication.getName(), isUser(authentication));
        if (athlete == null) {
            throw new ResourceNotFoundException("Athlete not found with id: " + id);
        }
        return ResponseEntity.ok(athlete);
    }

    @PostMapping
    @Operation(summary = "Tạo vận động viên mới")
    public ResponseEntity<Athlete> createAthlete(@Valid @RequestBody Athlete athlete, Authentication authentication) {
        Athlete created = athleteService.createAthleteForCaller(athlete, authentication.getName(), isUser(authentication));
        return ResponseEntity.created(URI.create("/api/v1/athletes/" + created.getId())).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Cập nhật toàn bộ thông tin vận động viên")
    public ResponseEntity<Athlete> updateAthlete(
            @PathVariable Long id, @Valid @RequestBody Athlete athlete) {
        Athlete updated = athleteService.updateAthlete(id, athlete);
        if (updated == null) {
            throw new ResourceNotFoundException("Athlete not found with id: " + id);
        }
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Cập nhật một phần thông tin vận động viên")
    public ResponseEntity<Athlete> patchAthlete(
            @PathVariable Long id, @RequestBody Map<String, Object> updates) {
        Athlete updated = athleteService.patchAthlete(id, updates);
        if (updated == null) {
            throw new ResourceNotFoundException("Athlete not found with id: " + id);
        }
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Xóa vận động viên")
    public ResponseEntity<Void> deleteAthlete(@PathVariable Long id) {
        if (!athleteService.deleteAthlete(id)) {
            throw new ResourceNotFoundException("Athlete not found with id: " + id);
        }
        return ResponseEntity.noContent().build();
    }
    private boolean isUser(Authentication authentication) {
        return authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_USER"));
    }
}
