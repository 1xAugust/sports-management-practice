package com.sports.management.athlete.service;

import com.sports.management.athlete.dto.PageResponse;
import com.sports.management.athlete.model.Athlete;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Service
public class AthleteService {

    private static final Set<String> SORT_FIELDS = Set.of(
            "id", "fullName", "dateOfBirth", "gender", "phone", "nationality", "healthStatus"
    );
    private static final Set<String> PATCH_FIELDS = Set.of(
            "fullName", "dateOfBirth", "gender", "identityCardNumber",
            "phone", "email", "nationality", "avatarUrl", "healthStatus"
    );

    private final List<Athlete> athletes = new ArrayList<>();
    private final AtomicLong nextId = new AtomicLong(6);

    public AthleteService() {
        athletes.add(seed(1L, "Nguyen Van An", LocalDate.of(2001, 5, 10), "MALE", "0901234567", "an@example.com", "QUALIFIED"));
        athletes.add(seed(2L, "Nguyen Thi Hoa", LocalDate.of(2002, 6, 15), "FEMALE", "0912345678", "hoa@example.com", "QUALIFIED"));
        athletes.add(seed(3L, "Tran Minh Quan", LocalDate.of(2000, 1, 20), "MALE", "0923456789", "quan@example.com", "QUALIFIED"));
        athletes.add(seed(4L, "Le Thu Ha", LocalDate.of(2003, 3, 22), "FEMALE", "0934567890", "ha@example.com", "TEMPORARILY_SUSPENDED"));
        athletes.add(seed(5L, "Pham Quoc Bao", LocalDate.of(1999, 12, 2), "MALE", "0945678901", "bao@example.com", "QUALIFIED"));
    }

    private Athlete seed(Long id, String name, LocalDate dob, String gender, String phone, String email, String healthStatus) {
        return new Athlete(id, name, dob, gender, null, phone, email, "Vietnam", null, healthStatus);
    }

    public synchronized List<Athlete> getAllAthletes() {
        return new ArrayList<>(athletes);
    }

    public synchronized Athlete getAthleteById(Long id) {
        return athletes.stream().filter(a -> Objects.equals(a.getId(), id)).findFirst().orElse(null);
    }

    public synchronized PageResponse<Athlete> searchAthletes(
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

        List<Athlete> filtered = athletes.stream()
                .filter(a -> normalizedName == null || lower(a.getFullName()).contains(normalizedName))
                .filter(a -> normalizedKeyword == null ||
                        lower(a.getFullName()).contains(normalizedKeyword) ||
                        lower(a.getPhone()).contains(normalizedKeyword) ||
                        lower(a.getEmail()).contains(normalizedKeyword))
                .filter(a -> normalizedGender == null || lower(a.getGender()).equals(normalizedGender))
                .filter(a -> normalizedHealth == null || lower(a.getHealthStatus()).equals(normalizedHealth))
                .sorted(comparatorFor(sortField, direction))
                .collect(Collectors.toList());

        long totalElements = filtered.size();
        int totalPages = (int) Math.ceil((double) totalElements / size);
        long fromLong = (long) page * size;
        int fromIndex = (int) Math.min(fromLong, totalElements);
        int toIndex = Math.min(fromIndex + size, filtered.size());
        List<Athlete> content = new ArrayList<>(filtered.subList(fromIndex, toIndex));

        return new PageResponse<>(content, page, size, totalElements, totalPages);
    }

    private Comparator<Athlete> comparatorFor(String field, String direction) {
        Comparator<Athlete> comparator = switch (field) {
            case "fullName" -> Comparator.comparing(Athlete::getFullName, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));
            case "dateOfBirth" -> Comparator.comparing(Athlete::getDateOfBirth, Comparator.nullsLast(Comparator.naturalOrder()));
            case "gender" -> Comparator.comparing(Athlete::getGender, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));
            case "phone" -> Comparator.comparing(Athlete::getPhone, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));
            case "nationality" -> Comparator.comparing(Athlete::getNationality, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));
            case "healthStatus" -> Comparator.comparing(Athlete::getHealthStatus, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));
            default -> Comparator.comparing(Athlete::getId, Comparator.nullsLast(Comparator.naturalOrder()));
        };
        return "desc".equals(direction) ? comparator.reversed() : comparator;
    }

    public synchronized Athlete createAthlete(Athlete athlete) {
        athlete.setId(nextId.getAndIncrement());
        if (athlete.getNationality() == null || athlete.getNationality().isBlank()) {
            athlete.setNationality("Vietnam");
        }
        if (athlete.getHealthStatus() == null || athlete.getHealthStatus().isBlank()) {
            athlete.setHealthStatus("QUALIFIED");
        }
        athletes.add(athlete);
        return athlete;
    }

    public synchronized Athlete updateAthlete(Long id, Athlete updated) {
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

    public synchronized Athlete patchAthlete(Long id, Map<String, Object> updates) {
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

    public synchronized boolean deleteAthlete(Long id) {
        return athletes.removeIf(a -> Objects.equals(a.getId(), id));
    }

    public synchronized Map<String, Object> getStatistics() {
        long male = athletes.stream().filter(a -> "MALE".equalsIgnoreCase(a.getGender())).count();
        long female = athletes.stream().filter(a -> "FEMALE".equalsIgnoreCase(a.getGender())).count();
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("total", athletes.size());
        stats.put("male", male);
        stats.put("female", female);
        stats.put("other", athletes.size() - male - female);
        return stats;
    }

    private String normalize(String value) {
        return value == null || value.isBlank() ? null : value.trim().toLowerCase(Locale.ROOT);
    }

    private String lower(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT);
    }
}
