package com.tradesystem.tradeSystem.Service;


import com.tradesystem.tradeSystem.Entity.Trades;
import com.tradesystem.tradeSystem.Repository.TradesRepo;
import com.tradesystem.tradeSystem.dto.TradeRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class TradesService {

    @Autowired
    private TradesRepo tradesRepo;

    public Trades matchTrade(TradeRequest tradeRequest){
        Trades trade = new Trades();
        trade.setStockInstitute(tradeRequest.getStockInstitute());
        trade.setCurrUnitPrice(tradeRequest.getCurrUnitPrice());
        trade.setType(tradeRequest.getType());
        trade.setTrader(tradeRequest.getTrader());
        trade.setTradeUnits(tradeRequest.getTradeUnits());
        trade.setStatus(tradeRequest.getStatus());

        tradesRepo.save(trade);

        matchTradeProcessor(trade);
        return trade;
    }
//
//    private void matchTradeProcessor(Trades trade) {
//        String oppositeType = trade.getType().equalsIgnoreCase("buy") ? "sell" : "buy";
//        List<Trades> matchingTrades = tradesRepo.findDirectMatchTrade(trade.getStockInstitute(), trade.getTradeUnits(), oppositeType);
//
//        if (!matchingTrades.isEmpty()) {
//            // Take the first matching trade
//            Trades matched = matchingTrades.get(0); // or .getFirst() in Java 21+
//
//            // Set statuses to "Completed"
//            matched.setStatus("Completed");
//            trade.setStatus("Completed");
//
//            // Save both updated trades
//            tradesRepo.save(matched);
//            tradesRepo.save(trade);
//
//            System.out.println("Your Trade has been Completed");
//        }
//        else {
//            List<Trades> matchingPartialTrades = tradesRepo.findPartialMatchTrade(trade.getStockInstitute(), trade.getTradeUnits(), oppositeType);
//
//            System.out.println(matchingPartialTrades);
//
////            System.out.println("Your trade request has been received, Status Pending");
//        }
//    }

    private void matchTradeProcessor(Trades trade) {
        String oppositeType = trade.getType().equalsIgnoreCase("buy") ? "sell" : "buy";
        int requiredUnits = trade.getTradeUnits(); // units remaining to match

        // Try direct matching trades first (exact unit matches)
        List<Trades> matchingTrades = tradesRepo.findDirectMatchTrade(
                trade.getStockInstitute(), requiredUnits, oppositeType
        );

        if (!matchingTrades.isEmpty()) {
            Trades matched = matchingTrades.get(0);

            matched.setStatus("Completed");
            trade.setStatus("Completed");

            tradesRepo.save(matched);
            tradesRepo.save(trade);

            System.out.println("Your Trade has been Completed");
            return;
        }

        // If no direct match, try to fill the trade from multiple partials
        List<Trades> matchingPartialTrades = tradesRepo.findPartialMatchTrade(
                trade.getStockInstitute(), requiredUnits, oppositeType
        );


        List<Trades> matchedSubset = new ArrayList<>();
        if (findExactMatchSubset(matchingPartialTrades, requiredUnits, matchedSubset)) {
            // Mark all partial trades and the original trade as Completed
            for (Trades partial : matchedSubset) {
                partial.setStatus("Completed");
                tradesRepo.save(partial);
            }

            trade.setStatus("Completed");
            tradesRepo.save(trade);

            System.out.println("Your Trade has been Completed using partial matches");
        } else {
            System.out.println("No valid combination of partial trades found");
        }

    }

    private boolean findExactMatchSubset(List<Trades> trades, int targetUnits, List<Trades> resultSubset) {
        return backtrack(trades, 0, targetUnits, resultSubset);
    }
    private boolean backtrack(List<Trades> trades, int startIndex, int remainingUnits, List<Trades> resultSubset) {
        if (remainingUnits == 0) return true;
        if (remainingUnits < 0 || startIndex >= trades.size()) return false;

        for (int i = startIndex; i < trades.size(); i++) {
            Trades current = trades.get(i);
            resultSubset.add(current);

            if (backtrack(trades, i + 1, remainingUnits - current.getTradeUnits(), resultSubset)) {
                return true;
            }

            resultSubset.remove(resultSubset.size() - 1); // backtrack
        }
        return false;
    }


    private boolean findMatchingSubsets(List<Trades> buys, List<Trades> sells,
                                        List<Trades> matchedBuys, List<Trades> matchedSells) {

        int buySize = buys.size();
        int sellSize = sells.size();

        for (int i = 1; i < (1 << buySize); i++) {
            List<Trades> currentBuySubset = new ArrayList<>();
            int buySum = 0;

            for (int b = 0; b < buySize; b++) {
                if ((i & (1 << b)) != 0) {
                    currentBuySubset.add(buys.get(b));
                    buySum += buys.get(b).getTradeUnits();
                }
            }

            for (int j = 1; j < (1 << sellSize); j++) {
                List<Trades> currentSellSubset = new ArrayList<>();
                int sellSum = 0;

                for (int s = 0; s < sellSize; s++) {
                    if ((j & (1 << s)) != 0) {
                        currentSellSubset.add(sells.get(s));
                        sellSum += sells.get(s).getTradeUnits();
                    }
                }

                if (buySum == sellSum) {
                    matchedBuys.addAll(currentBuySubset);
                    matchedSells.addAll(currentSellSubset);
                    return true; // match found
                }
            }
        }

        return false; // no match found
    }



    @Scheduled(fixedRate = 60000) // Run every minute (example)
    public void matchBuyAndSellTrades() {
        List<Trades> buyTrades = tradesRepo.findByTypeAndStatus("buy", "Pending");
        List<Trades> sellTrades = tradesRepo.findByTypeAndStatus("sell", "Pending");

        List<Trades> matchedBuySubset = new ArrayList<>();
        List<Trades> matchedSellSubset = new ArrayList<>();

        boolean matched = findMatchingSubsets(buyTrades, sellTrades, matchedBuySubset, matchedSellSubset);

        if (matched) {
            for (Trades t : matchedBuySubset) {
                t.setStatus("Completed");
                tradesRepo.save(t);
            }
            for (Trades t : matchedSellSubset) {
                t.setStatus("Completed");
                tradesRepo.save(t);
            }

            System.out.println("Matched and completed trades successfully");
        } else {
            System.out.println("No matching subset found in this cycle");
        }
    }





    public List<Trades> getAllDetails(){
        return tradesRepo.findAll();
    }
}
