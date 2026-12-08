package com.sports.management.athlete;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.test.context.ActiveProfiles;
import com.sports.management.athlete.repository.AthleteRepository;
import com.sports.management.athlete.model.Athlete;
import java.time.LocalDate;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Kiểm thử tích hợp luồng REST nâng cao của Athlete Service.
 * Mỗi lần chạy tạo mới ApplicationContext nên dữ liệu mẫu được khởi tạo lại.
 */
@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
class AthleteApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AthleteRepository repository;

    @BeforeEach
    void seedTestDatabase() {
        repository.deleteAll();
        repository.saveAll(List.of(
            athlete("Nguyen Van An", "MALE", "0901234567"),
            athlete("Nguyen Thi Hoa", "FEMALE", "0912345678"),
            athlete("Tran Minh Quan", "MALE", "0923456789"),
            athlete("Le Thu Ha", "FEMALE", "0934567890"),
            athlete("Pham Quoc Bao", "MALE", "0945678901")
        ));
    }

    private Athlete athlete(String name, String gender, String phone) {
        return new Athlete(null, name, LocalDate.of(2001, 1, 1), gender, null, phone,
                null, "Vietnam", null, "QUALIFIED");
    }

    @Test
    void shouldSupportAdvancedAthleteRestApiFlow() throws Exception {
        // 1. Đọc danh sách và kiểm tra metadata phân trang mặc định.
        mockMvc.perform(get("/api/v1/athletes").with(jwt().jwt(j->j.subject("admin-test")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(5))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements").value(5));

        // 2. Tìm kiếm + lọc + sắp xếp + phân trang trên dữ liệu mẫu.
        mockMvc.perform(get("/api/v1/athletes").with(jwt().jwt(j->j.subject("admin-test")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .param("name", "Nguyen")
                        .param("gender", "FEMALE")
                        .param("page", "0")
                        .param("size", "5")
                        .param("sort", "fullName,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].fullName").value("Nguyen Thi Hoa"))
                .andExpect(jsonPath("$.content[0].gender").value("FEMALE"));

        // 3. Kiểm tra các tham số truy vấn không hợp lệ đều trả HTTP 400.
        mockMvc.perform(get("/api/v1/athletes").with(jwt().jwt(j->j.subject("admin-test")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))).param("page", "-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
        mockMvc.perform(get("/api/v1/athletes").with(jwt().jwt(j->j.subject("admin-test")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))).param("size", "101"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
        mockMvc.perform(get("/api/v1/athletes").with(jwt().jwt(j->j.subject("admin-test")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))).param("sort", "passwordHash,asc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        // 4. Kiểm tra đồng thời các ràng buộc Bean Validation.
        String invalidAthlete = """
                {
                  "fullName": "",
                  "dateOfBirth": "2099-01-01",
                  "gender": "INVALID",
                  "phone": "123",
                  "email": "not-an-email"
                }
                """;
        mockMvc.perform(post("/api/v1/athletes").with(jwt().jwt(j->j.subject("admin-test")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidAthlete))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value("/api/v1/athletes"))
                .andExpect(jsonPath("$.errors.fullName").exists())
                .andExpect(jsonPath("$.errors.dateOfBirth").exists())
                .andExpect(jsonPath("$.errors.gender").exists())
                .andExpect(jsonPath("$.errors.phone").exists())
                .andExpect(jsonPath("$.errors.email").exists());

        // 5. Kiểm tra lỗi 404 và cấu trúc phản hồi lỗi thống nhất.
        mockMvc.perform(get("/api/v1/athletes/999999").with(jwt().jwt(j->j.subject("admin-test")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.path").value("/api/v1/athletes/999999"));

        // 6. Tạo tài nguyên hợp lệ.
        String validAthlete = """
                {
                  "fullName": "Do Minh Khang",
                  "dateOfBirth": "2002-08-18",
                  "gender": "MALE",
                  "identityCardNumber": "012345678901",
                  "phone": "0955555555",
                  "email": "khang@example.com",
                  "nationality": "Vietnam",
                  "healthStatus": "QUALIFIED"
                }
                """;
        MvcResult createResult = mockMvc.perform(post("/api/v1/athletes").with(jwt().jwt(j->j.subject("admin-test")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validAthlete))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fullName").value("Do Minh Khang"))
                .andReturn();

        Matcher idMatcher = Pattern.compile("\"id\"\\s*:\\s*(\\d+)")
                .matcher(createResult.getResponse().getContentAsString());
        assertTrue(idMatcher.find(), "Response tạo mới phải chứa ID");
        String athleteId = idMatcher.group(1);
        assertTrue(repository.findById(Long.valueOf(athleteId)).isPresent(), "POST must persist in database");

        mockMvc.perform(get("/api/v1/athletes/{id}", athleteId).with(jwt().jwt(j->j.subject("admin-test")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(Integer.parseInt(athleteId)));

        // 7. PUT thay thế toàn bộ tài nguyên.
        String replacement = """
                {
                  "fullName": "Do Minh Khang Updated",
                  "dateOfBirth": "2002-08-18",
                  "gender": "MALE",
                  "identityCardNumber": "012345678901",
                  "phone": "0955555555",
                  "email": "khang.updated@example.com",
                  "nationality": "Vietnam",
                  "healthStatus": "QUALIFIED"
                }
                """;
        mockMvc.perform(put("/api/v1/athletes/{id}", athleteId).with(jwt().jwt(j->j.subject("admin-test")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(replacement))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Do Minh Khang Updated"));

        // 8. PATCH chỉ cập nhật các trường được gửi lên.
        mockMvc.perform(patch("/api/v1/athletes/{id}", athleteId).with(jwt().jwt(j->j.subject("admin-test")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "healthStatus": "TEMPORARILY_SUSPENDED",
                                  "phone": "0987654321"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.healthStatus").value("TEMPORARILY_SUSPENDED"))
                .andExpect(jsonPath("$.phone").value("0987654321"))
                .andExpect(jsonPath("$.fullName").value("Do Minh Khang Updated"));

        // 9. PATCH không hợp lệ phải trả 400 và không làm thay đổi dữ liệu hiện tại.
        mockMvc.perform(patch("/api/v1/athletes/{id}", athleteId).with(jwt().jwt(j->j.subject("admin-test")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "phone": "123"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        mockMvc.perform(get("/api/v1/athletes/{id}", athleteId).with(jwt().jwt(j->j.subject("admin-test")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.phone").value("0987654321"));

        mockMvc.perform(patch("/api/v1/athletes/{id}", athleteId).with(jwt().jwt(j->j.subject("admin-test")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "unknownField": "not-allowed"
                                }
                                """))
                .andExpect(status().isBadRequest());

        // 10. DELETE trả 204; truy vấn lại tài nguyên đã xóa trả 404.
        mockMvc.perform(delete("/api/v1/athletes/{id}", athleteId).with(jwt().jwt(j->j.subject("admin-test")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/athletes/{id}", athleteId).with(jwt().jwt(j->j.subject("admin-test")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        // 11. OpenAPI JSON được công bố để Swagger UI sử dụng.
        mockMvc.perform(get("/v3/api-docs").with(jwt().jwt(j->j.subject("admin-test")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("Athlete Service API"));
    }
}
