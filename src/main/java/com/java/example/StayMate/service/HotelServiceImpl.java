package com.java.example.StayMate.service;

import com.java.example.StayMate.dto.HotelDto;
import com.java.example.StayMate.dto.HotelInfoDto;
import com.java.example.StayMate.dto.RoomDto;
import com.java.example.StayMate.entity.Hotel;
import com.java.example.StayMate.entity.Room;
import com.java.example.StayMate.entity.User;
import com.java.example.StayMate.exception.ResourceNotFoundException;
import com.java.example.StayMate.exception.UnAuthorizedException;
import com.java.example.StayMate.repository.HotelRepository;
import com.java.example.StayMate.repository.RoomRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

import static com.java.example.StayMate.util.AppUtils.getCurrentUser;

@Service
@RequiredArgsConstructor
@Slf4j
public class HotelServiceImpl implements  HotelService{

    private final HotelRepository hotelRepository;
    private final ModelMapper modelMapper;
    private final InventoryService inventoryService;
    private final RoomRepository roomRepository;

    @Override
    public HotelDto createNewHotel(HotelDto hotelDto) {
        log.info("Crating a new hotel with name: {}", hotelDto.getName());

        Hotel hotel = modelMapper.map(hotelDto, Hotel.class);
        hotel.setActive(false);
        hotelRepository.save(hotel);

        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        hotel.setOwner(user);

        log.info("Crated a new hotel with id:{}", hotelDto.getId());

        return modelMapper.map(hotel, HotelDto.class);

    }

    @Override
    public HotelDto getHotelById(Long id) {
        log.info("Getting a new hotel with a name :{}", id);

        Hotel hotel = hotelRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel Not Found With this Id"));

        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if(!user.equals(hotel.getOwner())){
            throw new UnAuthorizedException("This user does not own this hotel");
        }

        return modelMapper.map(hotel, HotelDto.class);

    }

    @Override
    public HotelDto updateHotelById(Long id,HotelDto hotelDto) {
        log.info("Updating a new hotel with a name :{}", hotelDto.getId());

        Hotel hotel = hotelRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel with Id Not Found"));

        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if(!user.equals(hotel.getOwner())){
            throw new UnAuthorizedException("This user does not own this hotel");
        }

        modelMapper.map(hotelDto, hotel);
        hotel.setId(id);
        hotelRepository.save(hotel);

        return modelMapper.map(hotel, HotelDto.class);
    }

//    @Override
//    @Transactional
//    public void deleteHotelById(Long id, HotelDto hotelDto) {
//
//        Hotel hotel = hotelRepository
//                .findById(id)
//                .orElseThrow(() -> new ResourceNotFoundException("Hotel with Id Not Found"));
//
//
//        for(Room room: hotel.getRooms()){
//            inventoryService.deleteAllInventories(room);
//            roomRepository.deleteById(room.getId());
//        }
//        hotelRepository.deleteById(id);
//
//    }

    @Override
    @Transactional
    public void deleteHotelById(Long id) {
        try {
            Hotel hotel = hotelRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Hotel not found"));

            User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            if(!user.equals(hotel.getOwner())){
                throw new UnAuthorizedException("This user does not own this hotel");
            }

            for (Room room : hotel.getRooms()) {
                inventoryService.deleteAllInventories(room);
                roomRepository.deleteById(room.getId());
            }

            hotelRepository.deleteById(id);

        } catch (Exception e) {
            e.printStackTrace(); // 👈 THIS prints full stack trace
            throw e; // rethrow so Spring still handles it
        }
    }

    @Override
    @Transactional
    public void activateHotel(Long id) {
        Hotel hotel = hotelRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel with Id Not Found"));

        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if(!user.equals(hotel.getOwner())){
            throw new UnAuthorizedException("This user does not own this hotel");
        }

        hotel.setActive(true);

        // assuming only do it once
        for(Room room: hotel.getRooms()){
            inventoryService.intializeRoomForaYear(room);
        }

    }

    @Override
    public HotelInfoDto getHotelInfoById(Long hotelId) {
        Hotel hotel = hotelRepository
                .findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel with Id Not Found"));



        List<RoomDto> rooms = hotel.getRooms()
                .stream()
                .map((el) -> modelMapper.map(el, RoomDto.class))
                .collect(Collectors.toList());



        return new HotelInfoDto(modelMapper.map(hotel, HotelDto.class),rooms);
    }

    @Override
    public List<HotelDto> getAllHotels() {
        User user = getCurrentUser();
        List<Hotel> hotels = hotelRepository.findByOwner(user);
        return hotels.stream()
                .map(hotel -> modelMapper.map(hotel, HotelDto.class))
                .collect(Collectors.toList());
    }




}
