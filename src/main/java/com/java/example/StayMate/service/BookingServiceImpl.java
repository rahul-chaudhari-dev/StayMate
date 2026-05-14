package com.java.example.StayMate.service;

import com.java.example.StayMate.dto.*;
import com.java.example.StayMate.entity.*;
import com.java.example.StayMate.entity.enums.BookingStatus;
import com.java.example.StayMate.entity.enums.PaymentStatus;
import com.java.example.StayMate.exception.ResourceNotFoundException;
import com.java.example.StayMate.exception.UnAuthorizedException;
import com.java.example.StayMate.repository.*;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.extern.slf4j.XSlf4j;
import org.json.JSONObject;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.java.example.StayMate.util.AppUtils.getCurrentUser;

@Service
@Slf4j
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService{

    private final BookingRepository bookingRepository;
    private final HotelRepository hotelRepository;
    private final RoomRepository roomRepository;
    private final InventoryRepository inventoryRepository;
    private final ModelMapper modelMapper;
    private final GuestRepository guestRepository;
    private final RazorpayClient razorpayClient;


    @Value("${razorpay.key.id}")
    private String razorpayKeyId;

    @Override
    @Transactional
    public BookingDto intializeBooking(BookingRequest bookingRequest) {


        //Step 1: Get Hotel
        Hotel hotel = hotelRepository.findById(bookingRequest.getHotelId()).orElseThrow(() -> new ResourceNotFoundException("Hotel not found"));

        //Step 2: Get Room
        Room room = roomRepository.findById(bookingRequest.getRoomId()).orElseThrow(() ->
                new ResourceNotFoundException("Room not found"));

        //Step 3: Get Inventories
        List<Inventory> inventoryList = inventoryRepository.findAndLockAvailableInventory(
                bookingRequest.getRoomId(),
                bookingRequest.getCheckInDate(),
                bookingRequest.getCheckOutDate(),
                bookingRequest.getRoomsCount()
        );

        Long daysCount = ChronoUnit.DAYS.between(
                bookingRequest.getCheckInDate(),
                bookingRequest.getCheckOutDate()
        );

        BigDecimal totalAmount = room.getBasePrice()
                .multiply(BigDecimal.valueOf(daysCount))
                .multiply(BigDecimal.valueOf(
                        bookingRequest.getRoomsCount()
                ));

        System.out.println(daysCount);
        System.out.println(inventoryList.size());

        if(inventoryList.size() != daysCount){
            throw new IllegalStateException("Room is not available anymore");
        }

        //Reserve the room or update the booked count
        for(Inventory inventory: inventoryList){
            inventory.setReservedCount(inventory.getReservedCount() + bookingRequest.getRoomsCount());
        }

        inventoryRepository.saveAll(inventoryList);

        //create The booking

        Booking booking = Booking.builder()
                .bookingStatus(BookingStatus.RESERVED)
                .hotel(hotel)
                .room(room)
                .checkInDate(bookingRequest.getCheckInDate())
                .checkOutDate(bookingRequest.getCheckOutDate())
                .user(getCurrentUser())
                .roomCount(bookingRequest.getRoomsCount())
                .amount(totalAmount)
                .build();

        booking = bookingRepository.save(booking);

        return modelMapper.map(booking, BookingDto.class);
    }

    @Override
    @Transactional
    public BookingDto addGuests(Long bookingId, List<GuestDto> guestDtoList) {

        Booking booking = bookingRepository.findById(bookingId).orElseThrow(() -> new ResourceNotFoundException("Booking with id not found"));
        User user = getCurrentUser();

        if(!user.equals(booking.getUser())){
            throw new UnAuthorizedException("Booking Does Not Belong to the user with id: "+user.getId());
        }

        if(hasBooingExpired(booking)){
            throw new IllegalStateException("Booking has expired");
        }

        if(booking.getBookingStatus() != BookingStatus.RESERVED){
            throw new IllegalStateException("Booking is not under Reserved State, Cannot add guest");
        }

        for(GuestDto guestDto: guestDtoList){
            Guests guests = modelMapper.map(guestDto, Guests.class);
            guests.setUser(user);
            guests = guestRepository.save(guests);
            booking.getGuests().add(guests);
        }

        booking.setBookingStatus(BookingStatus.GUEST_ADDED);
        booking = bookingRepository.save(booking);
        return modelMapper.map(booking, BookingDto.class);
    }

    @Override
    @Transactional
    public Map<String, Object> createPayment(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found"
                        ));

        User user = getCurrentUser();

        if (!booking.getUser().equals(user)) {

            throw new UnAuthorizedException(
                    "Booking does not belong to user"
            );
        }

        try {

            JSONObject options = new JSONObject();

            options.put(
                    "amount",
                    booking.getAmount()
                            .multiply(BigDecimal.valueOf(100))
                            .longValue()
            );

            options.put("currency", "INR");

            options.put(
                    "receipt",
                    "booking_" + booking.getId()
            );

            Order order = razorpayClient.orders.create(options);

            booking.setRazorpayOrderId(order.get("id"));

            booking.setPaymentStatus(PaymentStatus.PENDING);

            booking.setBookingStatus(
                    BookingStatus.PAYMENT_PENDING
            );

            bookingRepository.save(booking);

            return Map.of(
                    "orderId", order.get("id"),
                    "amount", order.get("amount"),
                    "currency", order.get("currency"),
                    "key", razorpayKeyId
            );

        } catch (Exception e) {

            throw new RuntimeException(
                    "Error creating Razorpay order",
                    e
            );
        }
    }

    @Override
    @Transactional
    public void verifyPayment(
            PaymentVerificationRequestDto request) {

        Booking booking = bookingRepository
                .findById(request.getBookingId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found"
                        ));

        booking.setPaymentStatus(
                PaymentStatus.CONFIRM
        );

        booking.setBookingStatus(
                BookingStatus.CONFIRMED
        );

        booking.setRazorpayPaymentId(
                request.getRazorpay_payment_id()
        );

        booking.setRazorpaySignature(
                request.getRazorpay_signature()
        );

        bookingRepository.save(booking);

        List<Inventory> inventories =
                inventoryRepository.findInventoriesForBooking(
                        booking.getRoom(),
                        booking.getCheckInDate(),
                        booking.getCheckOutDate()
                );

        System.out.println(
                "Inventories Found = "
                        + inventories.size()
        );

        for (Inventory inventory : inventories) {

            inventory.setReservedCount(
                    inventory.getReservedCount()
                            - booking.getRoomCount()
            );

            inventory.setBookedCount(
                    inventory.getBookedCount()
                            + booking.getRoomCount()
            );
        }

        inventoryRepository.saveAll(inventories);

        System.out.println("BOOKING CONFIRMED");
    }

    @Override
    @Transactional
    public Void cancelBooking(Long bookingId) {


        Booking booking = bookingRepository
                .findById(bookingId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found"
                        ));


        User user = getCurrentUser();
        if(!user.equals(booking.getUser())){
            throw new UnAuthorizedException("Booking Does Not Belong to the user with id: "+user.getId());
        }

        if(booking.getBookingStatus() != BookingStatus.CONFIRMED){
            throw new IllegalStateException("Only Confirm Booking can be cancelled");
        }


        List<Inventory> inventories =
                inventoryRepository.findInventoriesForBooking(
                        booking.getRoom(),
                        booking.getCheckInDate(),
                        booking.getCheckOutDate()
                );

        for (Inventory inventory : inventories) {

            inventory.setBookedCount(
                    inventory.getBookedCount()
                            - booking.getRoomCount()
            );
        }

        inventoryRepository.saveAll(inventories);

        booking.setBookingStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);
        return null;
    }

    @Override
    public List<BookingDto> getAllBookingsByHotelId(Long hotelId) throws AccessDeniedException {

        Hotel hotel = hotelRepository.findById(hotelId).orElseThrow(() -> new ResourceNotFoundException(("Hotel Not found with given id")));

        User user = getCurrentUser();
        if(!user.equals(hotel.getOwner())) throw new AccessDeniedException("You are not the owner of this hotel");

        List<Booking> bookings = bookingRepository.findByHotel(hotel);
        return bookings.stream()
                .map(booking -> modelMapper.map(booking,BookingDto.class))
                .collect(Collectors.toList());
    }

    @Override
    public HotelReportDto getHotelReportById(Long hotelId, LocalDate startDate, LocalDate endDate) {

        Hotel hotel = hotelRepository.findById(hotelId).orElseThrow(() -> new ResourceNotFoundException(("Hotel Not found with given id")));

        User user = getCurrentUser();
        if(!user.equals(hotel.getOwner())) throw new AccessDeniedException("You are not the owner of this hotel");

        LocalDateTime startDatetime  = startDate.atStartOfDay();
        LocalDateTime endDatetime = endDate.atTime(LocalTime.MAX);

        List<Booking> bookings = bookingRepository.findByHotelAndCreatedAtBetween(hotel,startDatetime,endDatetime);

        Long totalConfirmBookings = bookings.stream()
                .filter(booking -> booking.getBookingStatus() == BookingStatus.CONFIRMED)
                .count();

        BigDecimal totalRevenue = bookings.stream()
                .filter(booking -> booking.getBookingStatus() == BookingStatus.CONFIRMED)
                .map(Booking::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal avgRevenue = totalConfirmBookings == 0 ? BigDecimal.ZERO :
                totalRevenue.divide(BigDecimal.valueOf(totalConfirmBookings), RoundingMode.HALF_UP);

        return new HotelReportDto(totalConfirmBookings, totalRevenue, avgRevenue);

    }

    @Override
    public List<BookingDto> getMyBookings() {

        User user = getCurrentUser();

        return bookingRepository.findByUser(user).stream()
                .map(booking -> modelMapper.map(booking, BookingDto.class))
                .collect(Collectors.toList());

    }


    public boolean hasBooingExpired(Booking booking){
        return booking.getCreatedAt().plusMinutes(10).isBefore(LocalDateTime.now());
    }



}
