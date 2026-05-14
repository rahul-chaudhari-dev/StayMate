package com.java.example.StayMate.service;

import com.java.example.StayMate.dto.RoomDto;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface RoomService {

        RoomDto createNewRoom(Long hotelId, RoomDto roomDto);

        List<RoomDto> getAllRoomsInHotel(Long hotelId);

        RoomDto getRoomById(Long roomId);

        void deleteRoomById(Long roomId);

         RoomDto updateRoomById(Long hotelId, Long roomId, RoomDto roomDto);
}
