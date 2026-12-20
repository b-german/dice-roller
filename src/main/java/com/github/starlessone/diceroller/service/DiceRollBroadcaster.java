package com.github.starlessone.diceroller.service;

import com.github.starlessone.diceroller.entity.DiceRoll;
import com.vaadin.flow.shared.Registration;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import org.springframework.stereotype.Component;

/**
 * Сервис для публикации бросков кубика
 *
 * <p>Используется для передачи бросков кубика по всем подключенияем к комнатам
 *
 * <p>Реализует паттерн Наблюдатель
 *
 * <p>Реализует паттерн Одиночка, так как его инстанцированием занимается фреймворк
 */
@Component
public class DiceRollBroadcaster {

  private static final Executor executor = Executors.newSingleThreadExecutor();
  private final Map<String, Set<Consumer<DiceRoll>>> roomSubscribers = new ConcurrentHashMap<>();

  /**
   * Регистрирует подписчика на броски кубиков
   *
   * @param roomId идентификатор комнаты
   * @param consumer потребитель для публикуемых бросков кубика
   * @return подписку на броски кубиков
   */
  public Registration register(String roomId, Consumer<DiceRoll> consumer) {
    Set<Consumer<DiceRoll>> consumerSet = getByRoomId(roomId);
    consumerSet.add(consumer);
    return () -> consumerSet.remove(consumer);
  }

  /**
   * Публикует бросок кубика
   *
   * @param roll представление броска кубика
   */
  public void broadcast(DiceRoll roll) {
    for (Consumer<DiceRoll> listener : getByRoomId(roll.getRoomUuid().toString())) {
      executor.execute(() -> listener.accept(roll));
    }
  }

  private Set<Consumer<DiceRoll>> getByRoomId(String roomId) {
    return roomSubscribers.computeIfAbsent(roomId, key -> ConcurrentHashMap.newKeySet());
  }
}
