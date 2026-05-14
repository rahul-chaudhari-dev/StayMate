package com.java.example.StayMate.dto;

import com.java.example.StayMate.entity.Hotel;
import com.java.example.StayMate.entity.Room;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class InventoryDto {

    private Long id;

    private LocalDate date;

    private Integer bookedCount;

    private Integer reservedCount;

    private Integer totalCount;

    private BigDecimal surgeFactor;

    private BigDecimal price;

    private String city;

    private boolean closed;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

}
