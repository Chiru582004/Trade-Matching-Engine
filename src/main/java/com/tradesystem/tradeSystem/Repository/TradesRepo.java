package com.tradesystem.tradeSystem.Repository;

import com.tradesystem.tradeSystem.Entity.Trades;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TradesRepo extends JpaRepository<Trades,Integer> {
    @Query("SELECT t FROM Trades t WHERE t.stockInstitute = :stockInstitute AND t.tradeUnits = :tradeUnits AND LOWER(t.type) = LOWER(:oppositeType) AND LOWER(t.status) = LOWER('Pending')")
    List<Trades> findDirectMatchTrade(@Param("stockInstitute") String stockInstitute,
                                          @Param("tradeUnits") int tradeUnits,
                                          @Param("oppositeType") String oppositeType);


    @Query("SELECT t FROM Trades t WHERE t.stockInstitute = :stockInstitute AND t.tradeUnits < :tradeUnits AND LOWER(t.type) = LOWER(:oppositeType) AND LOWER(t.status) = LOWER('Pending')")
    List<Trades> findPartialMatchTrade(@Param("stockInstitute") String stockInstitute,
                                      @Param("tradeUnits") int tradeUnits,
                                      @Param("oppositeType") String oppositeType);


    List<Trades> findByTypeAndStatus(String buy, String pending);
}
