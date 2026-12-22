package ch.fadre.gravitySimulation.model;

import javafx.geometry.Point3D;
import org.junit.jupiter.api.Test;

import java.util.List;

import static ch.fadre.gravitySimulation.model.GravitySimulation.GRAVITY_CONSTANT;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.withinPercentage;

public class GravitySimulationPhysicsTest {

    private static final double DISTANCE = 100;
    private static final double CENTER_MASS = 1E9;
    private static final double CIRCULAR_SPEED = Math.sqrt(GRAVITY_CONSTANT * CENTER_MASS / DISTANCE);

    @Test
    public void objectWithoutForcesMovesInAStraightLine() {
        SpaceObject object = createObject(new Point3D(1, 2, 3), 5, new Point3D(1, -2, 0.5));
        GravitySimulation simulation = createSimulation(0.5, object);

        simulate(simulation, 10);

        assertThat(object.getLastPosition()).isEqualTo(new Point3D(6, -8, 5.5));
        assertThat(object.getLastSpeed()).isEqualTo(new Point3D(1, -2, 0.5));
    }

    @Test
    public void stepUpdatesSpeedBeforePosition() {
        SpaceObject light = createObject(new Point3D(DISTANCE, 0, 0), 1, Point3D.ZERO);
        SpaceObject heavy = createObject(Point3D.ZERO, CENTER_MASS, Point3D.ZERO);
        GravitySimulation simulation = createSimulation(2, light, heavy);

        simulation.computeNextStep();

        double acceleration = GRAVITY_CONSTANT * CENTER_MASS / (DISTANCE * DISTANCE);
        assertThat(light.getLastSpeed().getX()).isCloseTo(-acceleration * 2, withinPercentage(1E-9));
        assertThat(light.getLastPosition().getX()).isCloseTo(DISTANCE - acceleration * 4, withinPercentage(1E-9));
    }

    @Test
    public void realValuesOfTheEarthResultInItsSurfaceGravity() {
        double earthRadius = 6.371E6;
        SpaceObject earth = createObject(Point3D.ZERO, 5.972E24, Point3D.ZERO);
        SpaceObject apple = createObject(new Point3D(0, earthRadius, 0), 0.1, Point3D.ZERO);

        Point3D acceleration = createSimulation(1, earth, apple).computeGravityVector(apple);

        assertThat(acceleration.getY()).isCloseTo(-9.82, withinPercentage(0.1));
    }

    @Test
    public void forcesOfSeveralObjectsAreAdded() {
        SpaceObject center = createObject(Point3D.ZERO, 1, Point3D.ZERO);
        GravitySimulation simulation = createSimulation(1, center,
                createObject(new Point3D(10, 0, 0), 100, Point3D.ZERO),
                createObject(new Point3D(-10, 0, 0), 100, Point3D.ZERO),
                createObject(new Point3D(0, 10, 0), 100, Point3D.ZERO));

        Point3D acceleration = simulation.computeGravityVector(center);

        assertThat(acceleration.getX()).isZero();
        assertThat(acceleration.getY()).isCloseTo(GRAVITY_CONSTANT, withinPercentage(1E-9));
        assertThat(acceleration.getZ()).isZero();
    }

    @Test
    public void circularOrbitReturnsToItsStart() {
        SpaceObject satellite = createObject(new Point3D(DISTANCE, 0, 0), 1, new Point3D(0, CIRCULAR_SPEED, 0));
        SpaceObject center = createObject(Point3D.ZERO, CENTER_MASS, Point3D.ZERO);
        double period = 2 * Math.PI * DISTANCE / CIRCULAR_SPEED;
        int steps = 100_000;
        GravitySimulation simulation = createSimulation(period / steps, satellite, center);

        simulate(simulation, steps / 2);
        assertThat(satellite.getLastPosition().distance(-DISTANCE, 0, 0)).isLessThan(DISTANCE * 0.001);

        simulate(simulation, steps / 2);
        assertThat(satellite.getLastPosition().distance(DISTANCE, 0, 0)).isLessThan(DISTANCE * 0.001);
    }

    @Test
    public void energyAndMomentumAreConserved() {
        SpaceObject heavy = createObject(Point3D.ZERO, CENTER_MASS, Point3D.ZERO);
        SpaceObject medium = createObject(new Point3D(DISTANCE, 0, 0), CENTER_MASS / 100,
                new Point3D(0, CIRCULAR_SPEED * 0.9, 0));
        SpaceObject light = createObject(new Point3D(0, 0, 3 * DISTANCE), CENTER_MASS / 1000,
                new Point3D(CIRCULAR_SPEED * 0.5, 0, 0));
        List<SpaceObject> objects = List.of(heavy, medium, light);
        GravitySimulation simulation = createSimulation(0.1, heavy, medium, light);
        double energy = computeEnergy(objects);
        Point3D momentum = computeMomentum(objects);

        simulate(simulation, 200_000);

        assertThat(computeEnergy(objects)).isCloseTo(energy, withinPercentage(0.1));
        assertThat(computeMomentum(objects).distance(momentum)).isLessThan(momentum.magnitude() * 1E-9);
    }

    @Test
    public void objectsAtTheSamePositionDoNotBreakTheSimulation() {
        SpaceObject object1 = createObject(Point3D.ZERO, 1E6, Point3D.ZERO);
        SpaceObject object2 = createObject(Point3D.ZERO, 1E6, Point3D.ZERO);
        GravitySimulation simulation = new GravitySimulation(List.of(object1, object2),
                new SimulationParameters(0.1, false, false));

        simulation.computeNextStep();

        assertThat(object1.getLastPosition()).isEqualTo(Point3D.ZERO);
        assertThat(object2.getLastPosition()).isEqualTo(Point3D.ZERO);
    }

    private double computeEnergy(List<SpaceObject> objects) {
        double energy = 0;
        for (int i = 0; i < objects.size(); i++) {
            SpaceObject object = objects.get(i);
            double speed = object.getLastSpeed().magnitude();
            energy += 0.5 * object.getMass() * speed * speed;
            for (SpaceObject other : objects.subList(i + 1, objects.size())) {
                energy -= GRAVITY_CONSTANT * object.getMass() * other.getMass()
                        / object.getLastPosition().distance(other.getLastPosition());
            }
        }
        return energy;
    }

    private Point3D computeMomentum(List<SpaceObject> objects) {
        return objects.stream().map(o -> o.getLastSpeed().multiply(o.getMass())).reduce(Point3D.ZERO, Point3D::add);
    }

    private void simulate(GravitySimulation simulation, int steps) {
        for (int i = 0; i < steps; i++) {
            simulation.computeNextStep();
        }
    }

    private GravitySimulation createSimulation(double timeStep, SpaceObject... objects) {
        return new GravitySimulation(List.of(objects), new SimulationParameters(timeStep, true, false));
    }

    private SpaceObject createObject(Point3D position, double mass, Point3D speed) {
        SpaceObject object = new SpaceObject(1, mass);
        object.setLastPosition(position);
        object.setLastSpeed(speed);
        return object;
    }
}
