package ch.fadre.gravitySimulation.model;

import javafx.geometry.Point3D;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static ch.fadre.gravitySimulation.model.SolarSystemFactory.SECONDS_PER_DAY;
import static ch.fadre.gravitySimulation.model.SolarSystemFactory.UNITS_PER_AU;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.assertj.core.api.Assertions.withinPercentage;

public class SolarSystemFactoryTest {

    private final List<SpaceObject> objects = new SolarSystemFactory().createSolarSystem();

    @Test
    public void containsSunAndPlanets() {
        assertThat(objects).extracting(SpaceObject::getName).containsExactly(
                "Sun", "Mercury", "Venus", "Earth", "Mars", "Jupiter", "Saturn", "Uranus", "Neptune");
        assertThat(objects).extracting(SpaceObject::getColor).doesNotContainNull();
    }

    @Test
    public void systemDoesNotDrift() {
        Point3D momentum = objects.stream()
                .map(o -> o.getLastSpeed().multiply(o.getMass()))
                .reduce(Point3D.ZERO, Point3D::add);

        assertThat(momentum.magnitude()).isLessThan(1E-12);
    }

    @Test
    public void earthIsCloseToPerihelionAtStart() {
        Point3D position = find("Earth").getLastPosition();

        assertThat(position.magnitude() / UNITS_PER_AU).isCloseTo(0.9833, within(0.001));
        assertThat(Math.toDegrees(Math.atan2(-position.getZ(), position.getX()))).isCloseTo(100.4, within(0.5));
        //about 29.8 km/s, slightly faster at the perihelion
        double auPerDay = find("Earth").getLastSpeed().magnitude() * SECONDS_PER_DAY / UNITS_PER_AU;
        assertThat(auPerDay * 149_597_870.7 / 86400).isCloseTo(30.29, within(0.05));
    }

    @ParameterizedTest
    @CsvSource({"Mercury, 87.97", "Venus, 224.70", "Earth, 365.26", "Mars, 686.98", "Jupiter, 4332.6"})
    public void orbitalPeriodIsRealistic(String name, double expectedDays) {
        SpaceObject planet = find(name);
        SpaceObject sun = find("Sun");
        double timeStep = SECONDS_PER_DAY / 50;
        GravitySimulation simulation = new GravitySimulation(objects, new SimulationParameters(timeStep));

        double angle = 0;
        double days = 0;
        double previous = angleAroundSun(planet, sun);
        while (angle < 2 * Math.PI) {
            simulation.computeNextStep();
            days += timeStep / SECONDS_PER_DAY;
            double current = angleAroundSun(planet, sun);
            //counterclockwise seen from north
            angle += Math.IEEEremainder(current - previous, 2 * Math.PI);
            previous = current;
            assertThat(days).as("days without a complete orbit").isLessThan(expectedDays * 1.1);
        }

        assertThat(days).isCloseTo(expectedDays, withinPercentage(0.5));
    }

    @Test
    public void planetsStayOnTheirOrbitsWithoutMerging() {
        double[] distances = objects.stream().mapToDouble(o -> o.getLastPosition().magnitude()).toArray();
        GravitySimulation simulation = new GravitySimulation(objects, new SimulationParameters(SECONDS_PER_DAY / 10));

        for (int i = 0; i < 165 * 3653; i++) {
            simulation.computeNextStep();
        }

        assertThat(simulation.getObjects()).hasSize(9);
        for (int i = 1; i < distances.length; i++) {
            SpaceObject planet = objects.get(i);
            double distance = planet.getLastPosition().distance(find("Sun").getLastPosition());
            //the eccentricity of Mercury allows a factor of about 1.5
            assertThat(distance / distances[i]).as(planet.getName()).isBetween(0.6, 1.6);
        }
    }

    private double angleAroundSun(SpaceObject planet, SpaceObject sun) {
        Point3D position = planet.getLastPosition().subtract(sun.getLastPosition());
        return Math.atan2(-position.getZ(), position.getX());
    }

    private SpaceObject find(String name) {
        return objects.stream().filter(o -> name.equals(o.getName())).findFirst().orElseThrow();
    }
}
