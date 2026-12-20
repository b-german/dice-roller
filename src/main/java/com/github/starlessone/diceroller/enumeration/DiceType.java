package com.github.starlessone.diceroller.enumeration;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** Перечисление видов кубиков */
@Getter
@RequiredArgsConstructor
public enum DiceType {
  D4("D4", 4),
  D6("D6", 6),
  D8("D8", 8),
  D10("D10", 10),
  D12("D12", 12),
  D20("D20", 20),
  D100("D100", 100);

  private final String description;
  private final Integer maxValue;
}
