package com.java.example.StayMate.strategy;

import com.java.example.StayMate.entity.Inventory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@RequiredArgsConstructor
public class HolidayPricingStrategy implements PricingStrategy{


    private final PricingStrategy wrapped;

    @Override
    public BigDecimal calculatePrice(Inventory inventory) {

        BigDecimal price = wrapped.calculatePrice(inventory);
        boolean isHoliday = true;
        if(isHoliday){
            price = price.multiply(BigDecimal.valueOf(1.5));
        }

        return price;
    }
}
