package com.github.starlessone.diceroller.entity;

import com.github.starlessone.diceroller.enumeration.DiceType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Представление броска кубика
 *
 * <p>С помощью аннотации <code>@Builder</code> реализует паттерн Строитель
 */
@Entity
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class DiceRoll implements Serializable {
  @Serial private static final long serialVersionUID = 42L;

  @Id
  @GeneratedValue(strategy = GenerationType.AUTO)
  private Long id;

  private Integer rollValue;

  private DiceType diceType;

  private String username;

  private LocalDateTime rollTime;

  private UUID roomUuid;
}
