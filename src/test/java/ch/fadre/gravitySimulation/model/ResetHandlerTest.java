package ch.fadre.gravitySimulation.model;

import javafx.geometry.Point3D;
import javafx.scene.paint.Color;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class ResetHandlerTest {

    @Test
    public void keepsTheInitialStateWhenTheSimulationChanges() {
        SpaceObject object = new SpaceObject(2, 3);
        object.setLastPosition(new Point3D(1, 2, 3));
        object.setLastSpeed(new Point3D(4, 5, 6));
        object.setName("Test");
        object.setColor(Color.RED);
        ModelSimulation simulation = new ModelSimulation(
                new GravitySimulation(List.of(object), new SimulationParameters(0.1, false, true)));
        ResetHandler resetHandler = new ResetHandler();
        resetHandler.init(simulation);

        simulation.getGravitySimulation().computeNextStep();
        object.setMass(100);
        object.setRadius(100);
        simulation.setSimulationParameters(new SimulationParameters(0.5, true, false));

        assertThat(resetHandler.getInitialObjects()).singleElement().satisfies(initial -> {
            assertThat(initial).isNotSameAs(object);
            assertThat(initial.getRadius()).isEqualTo(2);
            assertThat(initial.getMass()).isEqualTo(3);
            assertThat(initial.getLastPosition()).isEqualTo(new Point3D(1, 2, 3));
            assertThat(initial.getLastSpeed()).isEqualTo(new Point3D(4, 5, 6));
            assertThat(initial.getName()).isEqualTo("Test");
            assertThat(initial.getColor()).isEqualTo(Color.RED);
        });
        assertThat(resetHandler.getInitialSimulationParameters())
                .usingRecursiveComparison().isEqualTo(new SimulationParameters(0.1, false, true));
    }

    @Test
    public void copiedParametersAreIndependent() {
        SimulationParameters original = new SimulationParameters(0.1);
        SimulationParameters copy = original.copy();

        copy.setTimeStep(1);
        copy.setMergeObjects(false);
        copy.setWeakenCollisions(false);

        assertThat(original).usingRecursiveComparison().isEqualTo(new SimulationParameters(0.1, true, true));
        assertThat(copy).usingRecursiveComparison().isEqualTo(new SimulationParameters(1, false, false));
    }
}
