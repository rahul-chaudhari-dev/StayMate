package com.java.example.StayMate.repository;

import com.java.example.StayMate.entity.Hotel;
import com.java.example.StayMate.entity.Inventory;
import com.java.example.StayMate.entity.Room;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    void deleteByRoom(Room room);

    @Query(""" 
           SELECT DISTINCT i.hotel
           FROM Inventory i
           WHERE i.city = :city
               AND i.date BETWEEN :startDate AND :endDate
               AND i.closed = false
               AND (i.totalCount - i.bookedCount) >= :roomsCount 
           GROUP BY i.hotel, i.room
           HAVING COUNT(i.date) = :dateCount 
           """)
    Page<Hotel> findHotelsWithAvailableInventory(
            @Param("city") String city,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("roomsCount") Integer roomsCount,
            @Param("dateCount") Long dateCount,
            Pageable pageable
            );


    @Query("""
        select i
        from Inventory i
        where i.room.id = :roomId
           AND i.date >= :startDate
           AND i.date < :endDate
           AND i.closed = false
           AND (i.totalCount - i.bookedCount - i.reservedCount) >= :roomsCount
       """)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<Inventory> findAndLockAvailableInventory(
            @Param("roomId") Long roomId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("roomsCount") Integer roomsCount
    );




    List<Inventory> findByHotelAndDateBetween(Hotel hotel, LocalDate startDate, LocalDate endDate);

    @Query("""
       select i
       from Inventory i
       where i.room = :room
       and i.date >= :startDate
       and i.date < :endDate
       """)
    List<Inventory> findInventoriesForBooking(
            @Param("room") Room room,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    List<Inventory> findByRoomOrderByDate(Room room);

    @Query("""
           SELECT i
           FROM Inventory i
           WHERE i.room.id = :roomId
                 AND i.date BETWEEN :startDate AND :endDate       
           """)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<Inventory> updateInventoryAndLockBeforeUpdate(@Param("roomId") Long roomId,
                         @Param("startDate") LocalDate startDate,
                         @Param("endDate") LocalDate endDate
    );


    @Modifying
    @Query("""
           UPDATE Inventory i
           SET i.surgeFactor = :surgeFactor,
                i.closed = :closed
           WHERE i.room.id = :roomId
                  AND i.date BETWEEN :startDate AND :endDate       
           """)
    void updateInventory(@Param("roomId") Long roomId,
                         @Param("startDate") LocalDate startDate,
                         @Param("endDate") LocalDate endDate,
                         @Param("closed") boolean closed,
                         @Param("surgeFactor")BigDecimal surgeFactor
                         );


}
