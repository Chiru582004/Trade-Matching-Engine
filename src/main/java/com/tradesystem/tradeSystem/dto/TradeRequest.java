package com.tradesystem.tradeSystem.dto;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;


@Data
@Getter
@Setter
public class TradeRequest {
    private String type;

    private String trader;

    private String stockInstitute;

    private float currUnitPrice;

    private int tradeUnits;
    private int test;
    private String status;

}
