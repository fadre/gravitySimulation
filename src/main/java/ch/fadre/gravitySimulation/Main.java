package ch.fadre.gravitySimulation;

import ch.fadre.gravitySimulation.model.Scenario;
import ch.fadre.gravitySimulation.view.ViewBuilder;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    private static final Scenario INITIAL_SCENARIO = Scenario.FIVE_OBJECTS;

    private SimulationController simulationController;

    @Override
    public void start(Stage primaryStage) throws Exception {
        primaryStage.setTitle("Gravity Simulation");
        simulationController = new SimulationController(INITIAL_SCENARIO);
        Scene scene = new ViewBuilder().createScene(simulationController);
        primaryStage.setScene(scene);
        primaryStage.setHeight(800);
        primaryStage.setWidth(1500);
        primaryStage.show();

        simulationController.startSimulation();
    }

    @Override
    public void stop() throws Exception {
        simulationController.stopSimulation();
        super.stop();
    }

    public static void main(String[] args) {
        launch(args);
    }

}
