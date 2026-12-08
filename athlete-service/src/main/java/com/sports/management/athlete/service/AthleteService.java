package com.sports.management.athlete.service;

import com.sports.management.athlete.dto.PageResponse;
import com.sports.management.athlete.model.Athlete;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;
import com.sports.management.athlete.repository.AthleteRepository;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.criteria.Predicate;

@Service
@Transactional
public class AthleteService {

    private static final Set<String> SORT_FIELDS = Set.of(
            "id", "fullName", "dateOfBirth", "gender", "phone", "nationality", "healthStatus"
    );
    private static final Set<String> PATCH_FIELDS = Set.of(
            "fullName", "dateOfBirth", "gender", "identityCardNumber",
            "phone", "email", "nationality", "avatarUrl", "healthStatus"
    );

    private final AthleteRepository repository;

    public AthleteService(AthleteRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Athlete> getAllAthletes() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Athlete getAthleteById(Long id) {
        return repository.findById(id).orElse(null);
    }

    @Transactional(readOnly = true)
    public PageResponse<Athlete> searchAthletes(
            String name, String keyword, String gender, String healthStatus,
            int page, int size, String sort) {

        if (page < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tham số page phải lớn hơn hoặc bằng 0");
        }
        if (size < 1 || size > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tham số size phải nằm trong khoảng 1 đến 100");
        }

        String[] sortParts = (sort == null || sort.isBlank()) ? new String[]{"id", "asc"} : sort.split(",", -1);
        if (sortParts.length > 2) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "sort có định dạng field,asc|desc");
        }
        String sortField = sortParts[0].trim();
        String direction = sortParts.length == 2 ? sortParts[1].trim().toLowerCase(Locale.ROOT) : "asc";

        if (!SORT_FIELDS.contains(sortField)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Trường sort không hợp lệ. Cho phép: " + SORT_FIELDS);
        }
        if (!Set.of("asc", "desc").contains(direction)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "direction trong sort chỉ nhận asc hoặc desc");
        }

        String normalizedName = normalize(name);
        String normalizedKeyword = normalize(keyword);
        String normalizedGender = normalize(gender);
        String normalizedHealth = normalize(healthStatus);

        Sort.Order order = new Sort.Order("desc".equals(direction) ? Sort.Direction.DESC : Sort.Direction.ASC, sortField);
        if (!Set.of("id", "dateOfBirth").contains(sortField)) order = order.ignoreCase();
        Pageable pageable = PageRequest.of(page, size, Sort.by(order));
        Specification<Athlete> spec = (root, query, cb) -> {
            List<Predicate> conditions = new ArrayList<>();
            if (normalizedName != null) conditions.add(cb.like(cb.lower(root.get("fullName")), likePattern(normalizedName), '\\'));
            if (normalizedKeyword != null) {
                String pattern = likePattern(normalizedKeyword);
                conditions.add(cb.or(cb.like(cb.lower(root.get("fullName")), pattern, '\\'),
                        cb.like(cb.lower(root.get("phone")), pattern, '\\'),
                        cb.like(cb.lower(root.get("email")), pattern, '\\')));
            }
            if (normalizedGender != null) conditions.add(cb.equal(cb.lower(root.get("gender")), normalizedGender));
            if (normalizedHealth != null) conditions.add(cb.equal(cb.lower(root.get("healthStatus")), normalizedHealth));
            return cb.and(conditions.toArray(Predicate[]::new));
        };
        Page<Athlete> result;
        if (normalizedName != null && normalizedKeyword == null && normalizedGender == null && normalizedHealth == null) {
            result = repository.findByFullNameContainingIgnoreCase(normalizedName, pageable);
        } else if (normalizedGender != null && normalizedName == null && normalizedKeyword == null && normalizedHealth == null) {
            result = repository.findByGenderIgnoreCase(normalizedGender, pageable);
        } else {
            result = repository.findAll(spec, pageable);
        }
        return new PageResponse<>(result.getContent(), result.getNumber(), result.getSize(),
                result.getTotalElements(), result.getTotalPages());
    }

    private String likePattern(String input) {
        return "%" + input.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
    }

    public Athlete createAthlete(Athlete athlete) {
        athlete.setId(null);
        if (athlete.getNationality() == null || athlete.getNationality().isBlank()) {
            athlete.setNationality("Vietnam");
        }
        if (athlete.getHealthStatus() == null || athlete.getHealthStatus().isBlank()) {
            athlete.setHealthStatus("QUALIFIED");
        }
        return repository.save(athlete);
    }

    public Athlete updateAthlete(Long id, Athlete updated) {
        Athlete existing = getAthleteById(id);
        if (existing == null) return null;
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

    public Athlete patchAthlete(Long id, Map<String, Object> updates) {
        Athlete existing = getAthleteById(id);
        if (existing == null) return null;
        if (updates == null || updates.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "PATCH cần ít nhất một trường cần cập nhật");
        }

        Set<String> unknown = new HashSet<>(updates.keySet());
        unknown.removeAll(PATCH_FIELDS);
        if (!unknown.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Trường PATCH không được hỗ trợ: " + unknown);
        }

        Athlete candidate = copyOf(existing);
        for (Map.Entry<String, Object> entry : updates.entrySet()) {
            String field = entry.getKey();
            Object raw = entry.getValue();
            String value = raw == null ? null : String.valueOf(raw).trim();

            switch (field) {
                case "fullName" -> candidate.setFullName(value);
                case "dateOfBirth" -> {
                    try {
                        candidate.setDateOfBirth(value == null ? null : LocalDate.parse(value));
                    } catch (DateTimeParseException ex) {
                        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "dateOfBirth phải có định dạng yyyy-MM-dd");
                    }
                }
                case "gender" -> candidate.setGender(value);
                case "identityCardNumber" -> candidate.setIdentityCardNumber(value);
                case "phone" -> candidate.setPhone(value);
                case "email" -> candidate.setEmail(value);
                case "nationality" -> candidate.setNationality(value);
                case "avatarUrl" -> candidate.setAvatarUrl(value);
                case "healthStatus" -> candidate.setHealthStatus(value);
                default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Trường PATCH không được hỗ trợ: " + field);
            }
        }

        validateCandidate(candidate);
        copyFields(candidate, existing);
        return existing;
    }

    private void validateCandidate(Athlete athlete) {
        if (athlete.getFullName() == null || athlete.getFullName().isBlank()
                || athlete.getFullName().trim().length() < 3 || athlete.getFullName().trim().length() > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "fullName phải có từ 3 đến 100 ký tự");
        }
        if (athlete.getDateOfBirth() == null || athlete.getDateOfBirth().isAfter(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "dateOfBirth bắt buộc và không được ở tương lai");
        }
        if (athlete.getGender() == null ||
                !Set.of("MALE", "FEMALE", "OTHER").contains(athlete.getGender().toUpperCase(Locale.ROOT))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "gender chỉ nhận MALE, FEMALE hoặc OTHER");
        }
        if (athlete.getPhone() == null || !athlete.getPhone().matches("\\d{10}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "phone phải gồm đúng 10 chữ số");
        }
        if (athlete.getEmail() != null && !athlete.getEmail().isBlank()
                && !athlete.getEmail().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "email không đúng định dạng");
        }
    }

    private Athlete copyOf(Athlete source) {
        return new Athlete(source.getId(), source.getFullName(), source.getDateOfBirth(),
                source.getGender(), source.getIdentityCardNumber(), source.getPhone(),
                source.getEmail(), source.getNationality(), source.getAvatarUrl(), source.getHealthStatus());
    }

    private void copyFields(Athlete source, Athlete target) {
        target.setFullName(source.getFullName());
        target.setDateOfBirth(source.getDateOfBirth());
        target.setGender(source.getGender());
        target.setIdentityCardNumber(source.getIdentityCardNumber());
        target.setPhone(source.getPhone());
        target.setEmail(source.getEmail());
        target.setNationality(source.getNationality());
        target.setAvatarUrl(source.getAvatarUrl());
        target.setHealthStatus(source.getHealthStatus());
    }

    public boolean deleteAthlete(Long id) {
        Athlete existing = getAthleteById(id);
        if (existing == null) return false;
        repository.delete(existing);
        return true;
    }

    public Map<String, Object> getStatistics() {
        long male = repository.countByGenderIgnoreCase("MALE");
        long female = repository.countByGenderIgnoreCase("FEMALE");
        long total = repository.count();
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("total", total);
        stats.put("male", male);
        stats.put("female", female);
        stats.put("other", total - male - female);
        return stats;
    }

    private String normalize(String value) {
        return value == null || value.isBlank() ? null : value.trim().toLowerCase(Locale.ROOT);
    }

    private String lower(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT);
    }
    @Transactional(readOnly = true)
    public Athlete getAthleteForCaller(Long id, String username, boolean user) {
        Athlete athlete = getAthleteById(id);
        if (athlete != null && user && !Objects.equals(username, athlete.getOwnerUsername()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not your athlete profile");
        return athlete;
    }

    public Athlete createAthleteForCaller(Athlete athlete, String username, boolean user) {
        athlete.setOwnerUsername(username);
        if (user) athlete.setHealthStatus("PENDING_REVIEW");
        return createAthlete(athlete);
    }
}
