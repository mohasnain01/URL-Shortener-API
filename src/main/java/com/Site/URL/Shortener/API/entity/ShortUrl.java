package com.Site.URL.Shortener.API.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
@Table(name = "short_url")
@Entity
@Data
public class ShortUrl {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 2048)
    private String originalUrl;

    @Column(nullable = false, unique = true, length = 20)
    private String shortCode;

    @CreationTimestamp
    private LocalDateTime createdAt;
    private Long clickCount;

    @PrePersist
    public void onCreate(){
        createdAt = LocalDateTime.now();
        if(clickCount==null){
            clickCount = 0l;
        }
    }
}
