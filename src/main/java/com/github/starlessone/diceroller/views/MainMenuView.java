package com.github.starlessone.diceroller.views;

import com.github.starlessone.diceroller.entity.Room;
import com.github.starlessone.diceroller.service.RoomService;
import com.github.starlessone.diceroller.service.UsernameService;
import com.github.starlessone.diceroller.util.UUIDUtils;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.Notification.Position;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;

/** Представление страницы главного меню */
@Route("")
public class MainMenuView extends VerticalLayout {

  public MainMenuView(
      @Autowired UsernameService usernameService, @Autowired RoomService roomService) {
    setSizeFull();
    setJustifyContentMode(JustifyContentMode.CENTER);
    setAlignItems(Alignment.CENTER);

    usernameService.ensureUsernameIsSet();

    VerticalLayout content = new VerticalLayout();
    content.setWidth("30%");
    content.setPadding(true);
    content.setSpacing(true);
    content.setAlignItems(Alignment.STRETCH);

    // UUID input
    TextField uuidField = new TextField("У вас есть код комнаты?");
    Button confirmButton =
        new Button(
            "Присоединиться",
            event -> {
              String input = uuidField.getValue();
              if (UUIDUtils.isValidUUID(input) && roomService.roomExists(UUID.fromString(input))) {
                UI.getCurrent().navigate("/room/" + UUID.fromString(input));
              } else {
                Notification.show(
                    "Не найдена комната с кодом %s".formatted(input), 3000, Position.BOTTOM_END);
              }
            });

    Button createRoomButton =
        new Button(
            "Создать новую комнату?",
            event -> {
              Room room = roomService.createRoom();
              UI.getCurrent().navigate("/room/" + room.getId());
            });

    Button showStatsButton =
        new Button("Посмотреть статистику", event -> UI.getCurrent().navigate("/stats"));

    content.add(uuidField, confirmButton, createRoomButton, showStatsButton);
    add(content);
  }
}
