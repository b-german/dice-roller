package com.github.starlessone.diceroller.service;

import com.github.starlessone.diceroller.entity.Room;
import com.github.starlessone.diceroller.repository.RoomRepository;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** Сервис для работы с комнатами */
@Service
@RequiredArgsConstructor
public class RoomService {

  private final RoomRepository roomRepository;

  public Room createRoom() {
    return roomRepository.save(new Room());
  }

  public boolean roomExists(UUID roomId) {
    return roomRepository.existsById(roomId);
  }
}
