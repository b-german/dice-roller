package com.github.starlessone.diceroller.views;

import com.github.starlessone.diceroller.entity.DiceRoll;
import com.github.starlessone.diceroller.service.DiceRollService;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.provider.CallbackDataProvider;
import com.vaadin.flow.router.Route;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import org.springframework.beans.factory.annotation.Autowired;

/** Представление страницы статистики */
@Route("/stats")
public class StatsView extends VerticalLayout {

  private final Grid<DiceRoll> grid = new Grid<>(DiceRoll.class, false);
  private final TextField userFilter = new TextField();
  private final TextField roomFilter = new TextField();
  private final transient DiceRollService diceRollService;

  public StatsView(@Autowired DiceRollService diceRollService) {
    this.diceRollService = diceRollService;
    setSizeFull();
    setPadding(true);
    setSpacing(true);

    H1 header = new H1("Статистика");
    header.setWidthFull();
    add(header);

    setupGrid();
    HorizontalLayout filterBar = new HorizontalLayout();
    filterBar.setWidth("100%");
    filterBar.setSpacing(true);

    userFilter.setPlaceholder("Имя игрока...");
    userFilter.addValueChangeListener(e -> grid.setPageSize(20));
    roomFilter.setPlaceholder("Комната...");
    roomFilter.addValueChangeListener(e -> grid.setPageSize(20));
    filterBar.add(userFilter, roomFilter);
    add(filterBar);
    add(grid);
  }

  private Collection<DiceRoll> filterResults(int page, int pageSize) {
    return diceRollService.getRollsPaged(
        userFilter.getValue(), roomFilter.getValue(), page, pageSize);
  }

  private void setupGrid() {
    grid.addColumn(DiceRoll::getUsername).setHeader("Пользователь");
    grid.addColumn(DiceRoll::getRoomUuid).setHeader("Комната");
    grid.addColumn(r -> r.getDiceType().getDescription()).setHeader("Кубик");
    grid.addColumn(DiceRoll::getRollValue).setHeader("Значение");
    grid.addColumn(
            it -> it.getRollTime().format(DateTimeFormatter.ofPattern("yyyy.MM.dd HH:mm:ss")))
        .setHeader("Время");

    grid.setPageSize(20);
    grid.setDataProvider(
        new CallbackDataProvider<>(
            query -> filterResults(query.getPage(), query.getPageSize()).stream(),
            query -> filterResults(query.getPage(), query.getPageSize()).size()));
  }
}
