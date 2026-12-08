package com.sports.management.athlete.model;

import jakarta.persistence.*;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

@Entity
@Table(name = "athletes")
public class Athlete {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Họ tên vận động viên không được để trống")
    @Size(min = 3, max = 100, message = "Họ tên phải có độ dài từ 3 đến 100 ký tự")
    private String fullName;

    @NotNull(message = "Ngày sinh là bắt buộc")
    @PastOrPresent(message = "Ngày sinh không được lớn hơn ngày hiện tại")
    private LocalDate dateOfBirth;

    @NotBlank(message = "Giới tính là bắt buộc")
    @Pattern(regexp = "(?i)^(MALE|FEMALE|OTHER)$",
             message = "Giới tính chỉ nhận MALE, FEMALE hoặc OTHER")
    private String gender;

    private String identityCardNumber;

    @NotBlank(message = "Số điện thoại là bắt buộc")
    @Pattern(regexp = "^\\d{10}$", message = "Số điện thoại phải gồm đúng 10 chữ số")
    private String phone;

    @Email(message = "Email không đúng định dạng")
    private String email;

    private String nationality = "Vietnam";
    private String avatarUrl;
    private String healthStatus = "QUALIFIED";

    @Column(updatable = false)
    @com.fasterxml.jackson.annotation.JsonProperty(access = com.fasterxml.jackson.annotation.JsonProperty.Access.READ_ONLY)
    private String ownerUsername;

    public String getOwnerUsername() { return ownerUsername; }
    public void setOwnerUsername(String ownerUsername) { this.ownerUsername = ownerUsername; }

    public Athlete() {
    }

    public Athlete(Long id, String fullName, LocalDate dateOfBirth, String gender,
                   String identityCardNumber, String phone, String email,
                   String nationality, String avatarUrl, String healthStatus) {
        this.id = id;
        this.fullName = fullName;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.identityCardNumber = identityCardNumber;
        this.phone = phone;
        this.email = email;
        this.nationality = nationality;
        this.avatarUrl = avatarUrl;
        this.healthStatus = healthStatus;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getIdentityCardNumber() { return identityCardNumber; }
    public void setIdentityCardNumber(String identityCardNumber) { this.identityCardNumber = identityCardNumber; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getPhoneNumber() { return phone; }
    public void setPhoneNumber(String phoneNumber) { this.phone = phoneNumber; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getNationality() { return nationality; }
    public void setNationality(String nationality) { this.nationality = nationality; }
    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }
    public String getHealthStatus() { return healthStatus; }
    public void setHealthStatus(String healthStatus) { this.healthStatus = healthStatus; }
}
