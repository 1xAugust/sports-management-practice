package com.sports.management.athlete.service;

import com.sports.management.athlete.model.Athlete;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class AthleteService {
    // Danh sách lưu thông tin vận động viên trong bộ nhớ.
    private final List<Athlete> athletes = new ArrayList<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public synchronized List<Athlete> getAllAthletes() {
        return new ArrayList<>(athletes);
    }

    public synchronized Athlete getAthleteById(Long id) {
        return athletes.stream().filter(a -> a.getId().equals(id)).findFirst().orElse(null);
    }

    public synchronized Athlete createAthlete(Athlete athlete) {
        athlete.setId(nextId.getAndIncrement());
        athletes.add(athlete);
        return athlete;
    }

    public synchronized Athlete updateAthlete(Long id, Athlete updated) {
        Athlete existing = getAthleteById(id);
        if (existing == null) {
            return null;
        }
        existing.setFullName(updated.getFullName());
        existing.setDateOfBirth(updated.getDateOfBirth());
        existing.setGender(updated.getGender());
        existing.setIdentityCardNumber(updated.getIdentityCardNumber());
        existing.setPhone(updated.getPhone());
        existing.setEmail(updated.getEmail());
        existing.setNationality(updated.getNationality());
        existing.setAvatarUrl(updated.getAvatarUrl());
        existing.setHealthStatus(updated.getHealthStatus());
        return existing;
    }

    public synchronized boolean deleteAthlete(Long id) {
        return athletes.removeIf(a -> a.getId().equals(id));
    }

    public Map<String, Object> getStatistics() {
        List<Athlete> all = getAllAthletes();
        long male = all.stream().filter(a -> "MALE".equalsIgnoreCase(a.getGender())).count();
        long female = all.stream().filter(a -> "FEMALE".equalsIgnoreCase(a.getGender())).count();
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("total", all.size());
        stats.put("male", male);
        stats.put("female", female);
        stats.put("other", all.size() - male - female);
        return stats;
    }
}
