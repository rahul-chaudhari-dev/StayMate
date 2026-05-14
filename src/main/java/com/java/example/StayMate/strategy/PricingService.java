package com.java.example.StayMate.strategy;

import com.java.example.StayMate.entity.Inventory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class PricingService {


    public BigDecimal calculateDynamicPricing(Inventory inventory){
        PricingStrategy pricingStrategy = new BasePricingStrategy();

        //applyy the additional strategy
        pricingStrategy = new SurgePriceStrategy(pricingStrategy);
        pricingStrategy = new OccupencyPricingStrategy(pricingStrategy);
        pricingStrategy = new UrgencyPricingstrategy(pricingStrategy);
        pricingStrategy = new HolidayPricingStrategy(pricingStrategy);

        return pricingStrategy.calculatePrice(inventory);
    }

}
