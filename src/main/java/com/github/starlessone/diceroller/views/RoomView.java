package com.github.starlessone.diceroller.views;

import com.github.starlessone.diceroller.entity.DiceRoll;
import com.github.starlessone.diceroller.enumeration.DiceType;
import com.github.starlessone.diceroller.service.DiceRollBroadcaster;
import com.github.starlessone.diceroller.service.DiceRollService;
import com.github.starlessone.diceroller.service.UsernameService;
import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.DetachEvent;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.dataview.GridListDataView;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.shared.Registration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/** Представление страницы комнаты */
@Route("room/:roomId")
@Slf4j
public class RoomView extends VerticalLayout implements BeforeEnterObserver {

  private final transient UsernameService usernameService;
  private final transient DiceRollService diceRollService;
  private final transient DiceRollBroadcaster diceRollBroadcaster;
  private Registration broadcasterRegistration;

  private final Grid<DiceRoll> grid = new Grid<>(DiceRoll.class, false);
  private final Div usernameDiv = new Div();
  private String roomId;
  private String username;
  private List<DiceRoll> diceRolls = Collections.emptyList();
  private GridListDataView<DiceRoll> dataView;

  public RoomView(
      @Autowired UsernameService usernameService,
      @Autowired DiceRollService diceRollService,
      @Autowired DiceRollBroadcaster diceRollBroadcaster) {
    this.usernameService = usernameService;
    this.diceRollService = diceRollService;
    this.diceRollBroadcaster = diceRollBroadcaster;

    usernameDiv.setText("Пользователь: не удалось определить");
    setSizeFull();
    setPadding(true);
    setSpacing(true);

    updateUsername();

    H1 header = new H1();
    header.setWidthFull();
    add(header);

    VerticalLayout leftPanel = new VerticalLayout();
    leftPanel.setWidth("30%");
    Select<DiceType> diceSelector = new Select<>();
    diceSelector.setItems(DiceType.values());
    diceSelector.setItemLabelGenerator(DiceType::getDescription);
    diceSelector.setLabel("Кубик");
    diceSelector.setValue(DiceType.D6);

    Button changeButton = new Button("Изменить");
    Button rollDiceButton = new Button("Бросить");
    leftPanel.add(
        new HorizontalLayout(Alignment.CENTER, usernameDiv, changeButton),
        new HorizontalLayout(Alignment.CENTER, diceSelector, rollDiceButton));

    VerticalLayout rightPanel = new VerticalLayout();
    rightPanel.setWidthFull();
    setupGrid();
    rightPanel.add(grid);

    HorizontalLayout middleLayout = new HorizontalLayout(leftPanel, rightPanel);
    middleLayout.setSizeFull();
    add(middleLayout);

    changeButton.addClickListener(
        e -> usernameService.showRequestUsernameDialog(
            name -> UI.getCurrent()
                .access(() -> {
                      usernameDiv.setText("Игрок: " + name);
                      this.username = name;
                    })));
    rollDiceButton.addClickListener(
        e -> diceRollService.rollDice(username, diceSelector.getValue(), roomId));

    addAttachListener(e -> header.setText("Комната " + roomId));
  }

  private void updateUsername() {
    usernameService
        .ensureUsernameIsSet()
        .thenRun(
            () ->
                usernameService
                    .getUsername()
                    .thenAccept(
                        name -> {
                          if (UI.getCurrent().isAttached()) {
                            UI.getCurrent()
                                .access(
                                    () -> {
                                      usernameDiv.setText("Игрок: " + name);
                                      username = name;
                                    });
                          }
                        }));
  }

  private void setupGrid() {
    grid.addColumn(DiceRoll::getRollValue).setHeader("Значение");
    grid.addColumn(DiceRoll::getUsername).setHeader("Пользователь");
    grid.addColumn(r -> r.getDiceType().getDescription()).setHeader("Кубик");
    grid.addColumn(DiceRoll::getRollTime).setHeader("Время");
  }

  @Override
  public void beforeEnter(BeforeEnterEvent event) {
    roomId = event.getRouteParameters().get("roomId").orElse("N/A");
  }

  @Override
  protected void onAttach(AttachEvent attachEvent) {
    UI ui = attachEvent.getUI();
    diceRolls = diceRollService.getRollsByRoomId(UUID.fromString(roomId));
    if (!diceRolls.isEmpty()) {
      dataView = grid.setItems(diceRolls);
    } else {
      dataView = grid.setItems(new ArrayList<>());
    }

    broadcasterRegistration =
        diceRollBroadcaster.register(
            roomId,
            diceRoll -> {
              if (ui.isAttached()) {
                ui.access(
                    () -> {
                      log.info("Updating UI for room: {}", roomId);
                      diceRolls.add(diceRoll);
                      dataView.addItem(diceRoll);
                    });
              } else {
                log.info("UI is detached for room: {}", roomId);
              }
            });
  }

  @Override
  protected void onDetach(DetachEvent detachEvent) {
    broadcasterRegistration.remove();
    broadcasterRegistration = null;
  }
}
