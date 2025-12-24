package com.tradesystem.tradeSystem.Controllers;


import com.tradesystem.tradeSystem.Entity.Trades;
import com.tradesystem.tradeSystem.Service.TradesService;
import com.tradesystem.tradeSystem.dto.TradeRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;





@RestController
public class TradesController {

    @Autowired
    private TradesService tradesService;


    @PostMapping("/matchTrade")
    public Trades postDetails(@RequestBody TradeRequest tradeRequest){

        return tradesService.matchTrade(tradeRequest);
    }
    @GetMapping("/getTrades")
    public List<Trades> getDetails(){
        return tradesService.getAllDetails();
    }
}
