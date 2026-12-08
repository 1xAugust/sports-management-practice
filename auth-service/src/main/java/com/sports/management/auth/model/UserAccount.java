package com.sports.management.auth.model;
import jakarta.persistence.*;

@Entity
@Table(name="users")
public class UserAccount {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false,unique=true,updatable=false) private String username;
    @Column(nullable=false,name="password_hash",length=100) private String passwordHash;
    @Column(nullable=false) private String role;
    @Column(nullable=false) private boolean active;
    protected UserAccount(){}
    public UserAccount(String username,String hash,String role,boolean active){
        this.username=username;this.passwordHash=hash;this.role=role;this.active=active;
    }
    public String getUsername(){return username;}
    public String getPasswordHash(){return passwordHash;}
    public String getRole(){return role;}
    public boolean isActive(){return active;}
}
