package com.github.starlessone.diceroller.repository;

import com.github.starlessone.diceroller.entity.DiceRoll;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

/** Репозиторий для представления бросков кубика */
@Repository
public interface DiceRollRepository
    extends JpaRepository<DiceRoll, Long>, JpaSpecificationExecutor<DiceRoll> {

  List<DiceRoll> findAllByRoomUuid(UUID roomUuid);
}
