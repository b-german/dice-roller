package com.github.starlessone.diceroller.repository;

import com.github.starlessone.diceroller.entity.DiceRoll;
import com.github.starlessone.diceroller.entity.Room;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

/** Репозиторий для представления комнат */
@Repository
public interface RoomRepository
    extends JpaRepository<Room, UUID>, JpaSpecificationExecutor<DiceRoll> {}
