package com.java.example.StayMate.service;

import com.java.example.StayMate.entity.Hotel;
import com.java.example.StayMate.entity.HotelMinPrice;
import com.java.example.StayMate.entity.Inventory;
import com.java.example.StayMate.repository.HotelMinPriceRepository;
import com.java.example.StayMate.repository.HotelRepository;
import com.java.example.StayMate.repository.InventoryRepository;
import com.java.example.StayMate.strategy.PricingService;
import com.java.example.StayMate.strategy.PricingStrategy;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PricingUpdateService {

    private final HotelRepository hotelRepository;
    private final InventoryRepository inventoryRepository;
    private final HotelMinPriceRepository hotelMinPriceRepository;
    private final PricingService pricingService;

    //Scheduler to update the inventory and HotelMinPrice tables every hour

    @Scheduled(cron = "0 0 * * * *")
    @Transactional
    public void updatePrice(){
        int page = 0;
        int batchSize = 100;

        while(true){
            Page<Hotel> hotelPage = hotelRepository.findAll(PageRequest.of(page,batchSize));

            if(hotelPage.isEmpty()){
                break;
            }
            hotelPage.getContent().forEach(this::updateHotelPrices);
            page++;
        }
    }

    @Transactional
    private void updateHotelPrices(Hotel hotel){
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = LocalDate.now().plusYears(1);


        List<Inventory> inventoryList = inventoryRepository.findByHotelAndDateBetween(hotel,startDate,endDate);

        updateInventoryPrices(inventoryList);
        updateHotelMinPrices(hotel, inventoryList,startDate,endDate);

    }

    @Transactional
    private void updateHotelMinPrices(Hotel hotel, List<Inventory> inventoryList, LocalDate startDate, LocalDate endDate) {

        Map<LocalDate, BigDecimal> dailyMinPrices =
                inventoryList.stream()
                        .collect(Collectors.groupingBy(
                                Inventory::getDate,
                                Collectors.mapping(
                                        Inventory::getPrice,
                                        Collectors.minBy(Comparator.naturalOrder())
                                )
                        ))
                        .entrySet()
                        .stream()
                        .collect(Collectors.toMap(
                                Map.Entry::getKey,
                                e -> e.getValue().orElse(BigDecimal.ZERO)
                        ));

        // Step 2: entities prepare karna
        List<HotelMinPrice> hotelPrices = new ArrayList<>();

        dailyMinPrices.forEach((date, price) -> {

            HotelMinPrice hotelPrice = hotelMinPriceRepository
                    .findByHotelAndDate(hotel, date)
                    .orElse(new HotelMinPrice(hotel, date));

            hotelPrice.setPrice(price);
            hotelPrices.add(hotelPrice);
        });

        // Step 3: bulk save
        hotelMinPriceRepository.saveAll(hotelPrices);


    }


    @Transactional
    private void updateInventoryPrices(List<Inventory> inventoryList){
        inventoryList.forEach(inventory -> {
            BigDecimal dynamicPrice = pricingService.calculateDynamicPricing(inventory);
            inventory.setPrice(dynamicPrice);
        });
        inventoryRepository.saveAll(inventoryList);

    }

}
