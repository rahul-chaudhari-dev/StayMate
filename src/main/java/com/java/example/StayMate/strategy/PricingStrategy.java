package com.java.example.StayMate.strategy;

import com.java.example.StayMate.entity.Inventory;

import java.math.BigDecimal;

public interface PricingStrategy {

    BigDecimal calculatePrice(Inventory inventory);

}
