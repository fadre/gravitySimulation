package ch.fadre.gravitySimulation.model;

import javafx.geometry.Point3D;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class ModelSimulationTest {

    private final ModelSimulation simulation = new ModelSimulation(
            new GravitySimulation(new ModelFactory().create5Objects(), new SimulationParameters(0.01)));

    @AfterEach
    public void stopSimulation() {
        simulation.stop();
    }

    @Test
    public void stepRateIsLimited() throws Exception {
        long start = System.nanoTime();
        simulation.startSimulation();
        Thread.sleep(300);
        simulation.stop();
        double seconds = (System.nanoTime() - start) / 1E9;

        assertThat(simulation.getSimulationStepCount()).isPositive();
        assertThat(simulation.getSimulationStepCount() / seconds)
                .isLessThan(ModelSimulation.MAX_STEPS_PER_SECOND * 1.1);
    }

    @Test
    public void restartBeginsAtZeroWithTheNewObjects() throws Exception {
        simulation.startSimulation();
        Thread.sleep(200);
        simulation.stop();
        double timeOfFirstRun = simulation.getSimulatedTime();

        simulation.setNewObjects(List.of(new SpaceObject()));
        simulation.startSimulation();
        simulation.stop();

        assertThat(simulation.getObjectCount()).isEqualTo(1);
        assertThat(simulation.getSimulatedTime()).isLessThan(timeOfFirstRun);
    }

    @Test
    public void addedObjectsAndParametersAreAppliedToTheRunningSimulation() throws Exception {
        simulation.startSimulation();
        simulation.setTimeStep(0.5);
        SpaceObject added = new SpaceObject();
        added.setLastPosition(new Point3D(500, 500, 500));
        simulation.addObject(added);
        Thread.sleep(200);
        simulation.stop();

        assertThat(simulation.getGravitySimulation().getObjects()).contains(added);
        assertThat(simulation.getGravitySimulation().getParameters().getTimeStep()).isEqualTo(0.5);
    }
}
