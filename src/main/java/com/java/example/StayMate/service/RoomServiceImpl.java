package com.java.example.StayMate.service;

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
public class RoomServiceImpl implements RoomService{

    private final RoomRepository roomRepository;
    private final ModelMapper modelMapper;
    private final HotelRepository hotelRepository;
    private final InventoryService inventoryService;

    @Override
    public RoomDto createNewRoom(Long HotelId, RoomDto roomDto) {
       log.info("Creating a room with hotel Id:{}", HotelId);

        Hotel hotel = hotelRepository
                .findById(HotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel with Id Not Found"));

//        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
//        if(!user.equals(hotel.getOwner())){
//            throw new UnAuthorizedException("This user does not own this hotel");
//        }

        Room room = modelMapper.map(roomDto, Room.class);
        room.setHotel(hotel);
        roomRepository.save(room);

        //TODO : CREATE iNVENTORY AS ROOM IS CREATED AND HOTEL IS ACTIVE
        if(hotel.isActive()){
            inventoryService.intializeRoomForaYear(room);
        }

        return modelMapper.map(room, RoomDto.class);
    }

    @Override
    public List<RoomDto> getAllRoomsInHotel(Long hotelId) {

        Hotel hotel = hotelRepository
                .findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel with Id Not Found"));

//        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
//        if(!user.equals(hotel.getOwner())){
//            throw new UnAuthorizedException("This user does not own this hotel");
//        }

        return hotel.getRooms()
                .stream()
                .map(room -> modelMapper.map(room, RoomDto.class))
                .collect(Collectors.toList());
    }

    @Override
    public RoomDto getRoomById(Long roomId) {

        Room room = roomRepository
                .findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room with Id Not Found"));



        return modelMapper.map(room, RoomDto.class);
    }

    @Override
    @Transactional
    public void deleteRoomById(Long roomId) {

        Room room = roomRepository
                .findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room with Id Not Found"));


//        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
//        if(!user.equals(room.getHotel().getOwner())){
//            throw new UnAuthorizedException("This user does not own this room and hotel");
//        }

        inventoryService.deleteAllInventories(room);
        roomRepository.deleteById(roomId);

    }

    @Override
    @Transactional
    public RoomDto updateRoomById(Long hotelId, Long roomId, RoomDto roomDto) {

        Hotel hotel = hotelRepository
                .findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel with Id Not Found"));

        User user = getCurrentUser();
        if(!user.equals(hotel.getOwner())){
            throw new UnAuthorizedException("This user does not own this hotel");
        }

        Room room = roomRepository
                .findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room with Id Not Found"));

        modelMapper.map(roomDto,room);
        room.setId(roomId);
        room = roomRepository.save(room);

        return modelMapper.map(room, RoomDto.class);

    }
}
