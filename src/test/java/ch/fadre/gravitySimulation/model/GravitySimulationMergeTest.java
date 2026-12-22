package ch.fadre.gravitySimulation.model;

import javafx.geometry.Point3D;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

public class GravitySimulationMergeTest {

    private static final SimulationParameters PARAMETERS = new SimulationParameters(1E-9, true, true);

    @Test
    public void mergePreservesMomentumMassAndVolume() {
        SpaceObject large = createObject(0, 2, 3, new Point3D(1, 0, 0));
        SpaceObject small = createObject(0.5, 1, 1, new Point3D(0, 2, 0));
        double volume = large.getVolume() + small.getVolume();
        GravitySimulation simulation = new GravitySimulation(List.of(small, large), PARAMETERS);

        simulation.computeNextStep();

        assertThat(simulation.getObjects()).containsExactly(large);
        assertThat(small.isRemoved()).isTrue();
        assertThat(large.getMass()).isEqualTo(4);
        assertThat(large.getVolume()).isCloseTo(volume, within(1E-9));
        Point3D momentum = large.getLastSpeed().multiply(large.getMass());
        assertThat(momentum.distance(3, 2, 0)).isLessThan(1E-9);
    }

    @Test
    public void objectIsAbsorbedOnlyOnce() {
        SpaceObject left = createObject(0, 2, 10, Point3D.ZERO);
        SpaceObject shared = createObject(2.5, 1, 1, Point3D.ZERO);
        SpaceObject right = createObject(5, 2, 10, Point3D.ZERO);
        GravitySimulation simulation = new GravitySimulation(List.of(left, shared, right), PARAMETERS);

        simulation.computeNextStep();

        double totalMass = simulation.getObjects().stream().mapToDouble(SpaceObject::getMass).sum();
        assertThat(totalMass).isEqualTo(21);
    }

    @Test
    public void objectsAreKeptIfMergingIsDisabled() {
        GravitySimulation simulation = new GravitySimulation(
                List.of(createObject(0, 1, 1, Point3D.ZERO), createObject(1, 1, 1, Point3D.ZERO)),
                new SimulationParameters(1E-9, true, false));

        simulation.computeNextStep();

        assertThat(simulation.getObjects()).hasSize(2);
    }

    @Test
    public void objectsThatDoNotTouchAreNotMerged() {
        GravitySimulation simulation = new GravitySimulation(
                List.of(createObject(0, 1, 1, Point3D.ZERO), createObject(2.1, 1, 1, Point3D.ZERO)), PARAMETERS);

        simulation.computeNextStep();

        assertThat(simulation.getObjects()).hasSize(2);
    }

    @Test
    public void mergeNeedsAnObjectThatIsLargerAndHeavier() {
        SpaceObject smallButHeavy = createObject(0, 1, 100, Point3D.ZERO);
        SpaceObject largeButLight = createObject(1, 2, 1, Point3D.ZERO);
        GravitySimulation simulation = new GravitySimulation(List.of(smallButHeavy, largeButLight), PARAMETERS);

        simulation.computeNextStep();

        assertThat(simulation.getObjects()).hasSize(2);
    }

    @Test
    public void mergeWorksWithImmutableListsAfterReplacingObjects() {
        GravitySimulation simulation = new GravitySimulation(List.of(), PARAMETERS);
        simulation.setNewObjects(List.of(createObject(0, 1, 1, Point3D.ZERO), createObject(1, 1, 1, Point3D.ZERO)));

        simulation.computeNextStep();

        assertThat(simulation.getObjects()).hasSize(1);
    }

    private SpaceObject createObject(double x, double radius, double mass, Point3D speed) {
        SpaceObject spaceObject = new SpaceObject(radius, mass);
        spaceObject.setLastPosition(new Point3D(x, 0, 0));
        spaceObject.setLastSpeed(speed);
        return spaceObject;
    }
}
