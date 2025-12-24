package com.tradesystem.tradeSystem.Entity;

import com.tradesystem.tradeSystem.dto.TradeRequest;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;


@Entity
@Data
@Table(name = "AllTrades")
@NoArgsConstructor
@AllArgsConstructor
public class Trades {

    @Id
    @Column(name = "TradeID")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "Type")
    private String type;

    @Column(name = "Trader")
    private String trader;

    @Column(name = "StockInstitute")
    private String stockInstitute;

    @Column(name = "currentUnitPrice")
    private float currUnitPrice;

    @Column(name = "TradeUnits")
    private int tradeUnits;

    @Column(name = "Status", nullable = false)
    private String status;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

//    public Trades from(TradeRequest tradeRequest) {
//        this.type = tradeRequest.getType();
//        this.trader = tradeRequest.getTrader();
//        this.stockInstitute = tradeRequest.getStockInstitute();
//        this.currUnitPrice = tradeRequest.getCurrUnitPrice();
//        this.tradeUnits = tradeRequest.getTradeUnits();
//        return this;
//    }
}
