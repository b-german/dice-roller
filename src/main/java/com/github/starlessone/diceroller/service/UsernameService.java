package com.github.starlessone.diceroller.service;

import com.vaadin.flow.component.Text;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.Notification.Position;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.orderedlayout.FlexComponent.JustifyContentMode;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.page.WebStorage;
import com.vaadin.flow.component.textfield.TextField;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import lombok.SneakyThrows;
import org.springframework.stereotype.Service;

/** Сервис для работы с именем пользователя на стороне клиентского приложения */
@Service
public class UsernameService {

  private static final String USERNAME_KEY = "dice-roller-username";

  /**
   * Проверяет и устанавливает имя пользователя, если оно не задано
   *
   * @return этап <code>CompletableFuture</code>
   */
  public CompletableFuture<Void> ensureUsernameIsSet() {
    return getUsername()
        .thenAccept(
            username -> {
              if (Objects.isNull(username) || username.isBlank()) {
                showRequestUsernameDialog();
              } else {
                Notification notification = new Notification();
                HorizontalLayout greetingsLine = new HorizontalLayout(JustifyContentMode.BETWEEN);
                greetingsLine.add(new Text("Привет, %s! ".formatted(username)));
                greetingsLine.add(
                    new Button(
                        "Это не вы?",
                        e -> {
                          showRequestUsernameDialog();
                          notification.close();
                        }));
                greetingsLine.setAlignItems(Alignment.CENTER);

                notification.setDuration(10000);

                notification.add(greetingsLine);
                notification.setPosition(Position.TOP_CENTER);
                notification.open();
              }
            });
  }

  /** Вызывает диалог для выбора имени пользователя */
  public void showRequestUsernameDialog() {
    showRequestUsernameDialog(name -> {});
  }

  /**
   * Вызывает диалог для выбора имени пользователя
   *
   * @param usernameConsumer принимающий полученное имя пользователя функциональный интерфейс
   */
  public void showRequestUsernameDialog(Consumer<String> usernameConsumer) {
    Dialog dialog = new Dialog();
    dialog.setHeaderTitle("Введите ваше имя");
    dialog.setCloseOnEsc(false);
    dialog.setCloseOnOutsideClick(false);

    TextField usernameField = new TextField("Имя:");
    usernameField.setRequired(true);
    usernameField.setMaxLength(255);
    usernameField.setClearButtonVisible(true);
    usernameField.setErrorMessage("Имя не может быть пустым!");

    Button confirmButton =
        new Button(
            "ОК",
            event -> {
              if (usernameField.getValue().trim().isEmpty()) {
                usernameField.setInvalid(true);
              } else {
                usernameField.setInvalid(false);
                dialog.close();
                Notification.show(
                    "Установлено имя: " + usernameField.getValue(), 3000, Position.BOTTOM_END);
                setUsername(usernameField.getValue());
                usernameConsumer.accept(usernameField.getValue());
              }
            });

    dialog.getFooter().add(confirmButton);
    dialog.add(usernameField);
    dialog.open();
  }

  /**
   * Получает имя пользователя из localStorage браузера
   *
   * @return этап <code>CompletableFuture</code>
   */
  @SneakyThrows
  public CompletableFuture<String> getUsername() {
    return WebStorage.getItem(USERNAME_KEY);
  }

  /**
   * Сохраняет имя пользователя в localStorage браузера
   *
   * @param username имя пользователя
   */
  public void setUsername(String username) {
    WebStorage.setItem(USERNAME_KEY, username);
  }
}
