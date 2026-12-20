package com.github.starlessone.diceroller.util;

import java.util.UUID;
import lombok.experimental.UtilityClass;

/** Утилита для работы с {@link UUID} */
@UtilityClass
public class UUIDUtils {

  /**
   * Проверяет, является ли строка представлением {@link UUID}
   *
   * @param input проверяемая строка
   * @return если является, то <code>true</code>, иначе <code>false</code>
   */
  public static boolean isValidUUID(String input) {
    try {
      UUID.fromString(input);
      return true;
    } catch (IllegalArgumentException e) {
      return false;
    }
  }
}
