package ch.fadre.gravitySimulation;

import ch.fadre.gravitySimulation.model.ModelSimulation;
import ch.fadre.gravitySimulation.model.Scenario;
import ch.fadre.gravitySimulation.model.SpaceObject;
import javafx.geometry.Point3D;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class SimulationControllerTest {

    private final SimulationController controller = new SimulationController(Scenario.FIVE_OBJECTS);
    private final ModelSimulation simulation = controller.getModelSimulation();

    @AfterEach
    public void stopSimulation() {
        controller.stopSimulation();
    }

    @ParameterizedTest
    @EnumSource
    public void loadingAScenarioRestartsTheSimulation(Scenario scenario) throws Exception {
        List<Scenario> notified = new ArrayList<>();
        controller.addScenarioListener(notified::add);
        controller.startSimulation();
        Thread.sleep(20);

        controller.loadScenario(scenario);

        assertThat(controller.getScenario()).isEqualTo(scenario);
        assertThat(notified).containsExactly(scenario);
        assertThat(simulation.getCurrentParameters().getTimeStep())
                .isEqualTo(scenario.createParameters().getTimeStep());
        Thread.sleep(50);
        assertThat(simulation.getSimulationStepCount()).isPositive();
        controller.stopSimulation();
        assertThat(simulation.getObjectCount()).isBetween(1, scenario.createObjects().size());
    }

    @Test
    public void resetRestoresTheLoadedScenario() throws Exception {
        controller.startSimulation();
        controller.loadScenario(Scenario.SOLAR_SYSTEM);
        simulation.setTimeStep(0.5);
        Thread.sleep(50);

        controller.resetScene();
        controller.stopSimulation();

        assertThat(simulation.getCurrentParameters().getTimeStep()).isEqualTo(0.1);
        assertThat(simulation.getGravitySimulation().getObjects()).extracting(SpaceObject::getName)
                .startsWith("Sun", "Mercury").hasSize(9);
    }

    @Test
    public void resetNotifiesParameterListeners() throws Exception {
        List<Double> timeSteps = new ArrayList<>();
        controller.addParameterListener(p -> timeSteps.add(p.getTimeStep()));
        controller.startSimulation();
        simulation.setTimeStep(0.7);

        controller.resetScene();

        assertThat(timeSteps).containsExactly(0.01);
    }

    @Test
    public void resetRemovesAddedObjects() throws Exception {
        controller.startSimulation();
        SpaceObject added = new SpaceObject();
        added.setLastPosition(new Point3D(1000, 0, 0));
        controller.addObject(added);
        Thread.sleep(50);
        assertThat(simulation.getGravitySimulation().getObjects()).contains(added);

        controller.resetScene();

        assertThat(simulation.getGravitySimulation().getObjects()).doesNotContain(added);
    }
}
