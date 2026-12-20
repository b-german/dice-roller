package com.github.starlessone.diceroller;

import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.component.page.Push;
import com.vaadin.flow.shared.ui.Transport;
import com.vaadin.flow.theme.Theme;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Приложение DiceRoller, помогающее в проведении настольных игр с кубиками */
@SpringBootApplication
@Theme("my-theme")
@Push(transport = Transport.WEBSOCKET)
public class DiceRollerApplication implements AppShellConfigurator {

  public static void main(String[] args) {
    SpringApplication.run(DiceRollerApplication.class, args);
  }
}
