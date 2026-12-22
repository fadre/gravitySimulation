package ch.fadre.gravitySimulation.view;

import ch.fadre.gravitySimulation.SimulationController;
import ch.fadre.gravitySimulation.model.Scenario;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.RadioMenuItem;
import javafx.scene.control.ToggleGroup;

class ScenarioMenu {

    private final SimulationController simulationController;

    ScenarioMenu(SimulationController simulationController) {
        this.simulationController = simulationController;
    }

    MenuBar createMenuBar() {
        Menu menu = new Menu("Configuration");
        ToggleGroup group = new ToggleGroup();
        for (Scenario scenario : Scenario.values()) {
            RadioMenuItem item = new RadioMenuItem(scenario.getDisplayName());
            item.setToggleGroup(group);
            item.setSelected(scenario == simulationController.getScenario());
            item.setOnAction(event -> simulationController.loadScenario(scenario));
            menu.getItems().add(item);
        }
        return new MenuBar(menu);
    }
}
