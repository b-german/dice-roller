package com.github.starlessone.diceroller.service;

import com.github.starlessone.diceroller.entity.DiceRoll;
import com.github.starlessone.diceroller.enumeration.DiceType;
import com.github.starlessone.diceroller.repository.DiceRollRepository;
import com.github.starlessone.diceroller.util.UUIDUtils;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Сервис для работы с бросками кубиков */
@Service
@RequiredArgsConstructor
public class DiceRollService {
  private final DiceRollRepository diceRollRepository;
  private final DiceRollBroadcaster diceRollBroadcaster;
  private final Random random = new Random();

  /**
   * Бросить кубик и опубликовать изменения
   *
   * @param username имя пользователя
   * @param diceType вид кубика
   * @param roomId идентификатор комнаты
   */
  @Transactional
  public void rollDice(String username, DiceType diceType, String roomId) {
    DiceRoll diceRoll =
        rollDice(username, diceType, getDiceRollValue(diceType), UUID.fromString(roomId));
    diceRollBroadcaster.broadcast(diceRoll);
  }

  /**
   * Получает броски по идентификатору комнаты
   *
   * @param roomId идентификатор комнаты
   * @return список бросков комнаты
   */
  public List<DiceRoll> getRollsByRoomId(UUID roomId) {
    return diceRollRepository.findAllByRoomUuid(roomId);
  }

  /**
   * Получает броски постранично с опциональной фильтрацией по имени пользователя и/или
   * идентификатору комнаты
   *
   * @param username имя пользователя
   * @param roomId идентификатор комнаты
   * @param pageNumber номер страницы
   * @param pageSize размер страницы
   * @return список бросков
   */
  public List<DiceRoll> getRollsPaged(
      String username, String roomId, int pageNumber, int pageSize) {
    return diceRollRepository
        .findAll(getExample(username, roomId), PageRequest.of(pageNumber, pageSize))
        .getContent();
  }

  private Integer getDiceRollValue(DiceType diceType) {
    return random.nextInt(diceType.getMaxValue()) + 1;
  }

  private DiceRoll rollDice(String userName, DiceType type, Integer rollValue, UUID roomId) {
    return diceRollRepository.save(
        DiceRoll.builder()
            .diceType(type)
            .rollValue(rollValue)
            .username(userName)
            .roomUuid(roomId)
            .rollTime(LocalDateTime.now())
            .build());
  }

  private static Example<DiceRoll> getExample(String username, String roomId) {
    DiceRoll diceRoll = new DiceRoll();
    if (Objects.nonNull(username) && !username.isBlank()) {
      diceRoll.setUsername(username);
    }
    if (UUIDUtils.isValidUUID(roomId)) {
      diceRoll.setRoomUuid(UUID.fromString(roomId));
    }
    return Example.of(diceRoll);
  }
}
