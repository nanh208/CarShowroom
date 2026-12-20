package com.ares.shop.model;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity
public class WatchAlert {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    @JsonIgnore @ManyToOne(fetch = FetchType.EAGER) public User user;
    public Long productId; public String kind = "STOCK"; public Boolean fired;
    public LocalDateTime firedAt; public LocalDateTime createdAt = LocalDateTime.now();
}
