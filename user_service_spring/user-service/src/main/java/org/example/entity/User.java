package org.example.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String name;
    @Column(nullable = false,unique = true)
    private String email;
    private Integer age;
    @Column(name = "create_at", updatable = false)
    private LocalDateTime createAt;

    public User(){}
    public User(String name, String email, Integer age){
        this.name = name;
        this.email = email;
        this.age = age;
    }
    @PrePersist
    protected void onCreate(){
        this.createAt = LocalDateTime.now();
    }

    public Long getId(){return id;}
    public String getName(){return name;}
    public Integer getAge(){return age;}
    public String getEmail(){return email;}
    public LocalDateTime getCreateAt(){return createAt;}

    public void setName(String name) {
        this.name = name;
    }
    public void setEmail(String email){
        this.email = email;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public String toString(){
        return "User{"+
                "id= " + id+
                ", name= " + name +
                ", email=" + email+
                ", Age = " + age+
                ", createdAt=" + createAt+
                "}";
    }
}