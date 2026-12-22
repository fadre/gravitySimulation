package ch.fadre.gravitySimulation.model;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class ScenarioTest {

    @ParameterizedTest
    @CsvSource({"FIVE_OBJECTS, 5", "SOLAR_SYSTEM, 9", "HEAVY_CENTER, 5", "TWO_COLLIDING, 2",
            "TWO_NON_COLLIDING, 2", "MANY_OBJECTS, 219"})
    public void createsTheExpectedNumberOfObjects(Scenario scenario, int expectedCount) {
        assertThat(scenario.createObjects()).hasSize(expectedCount);
    }

    @ParameterizedTest
    @EnumSource
    public void isCompletelyDescribed(Scenario scenario) {
        assertThat(scenario.getDisplayName()).isNotBlank();
        assertThat(scenario.getDescription()).isNotBlank();
        assertThat(scenario.getCameraDistance()).isPositive();
        assertThat(scenario.createParameters().getTimeStep()).isPositive();
    }

    @ParameterizedTest
    @EnumSource
    public void createsNewObjectsOnEveryCall(Scenario scenario) {
        assertThat(scenario.createObjects()).doesNotContainAnyElementsOf(scenario.createObjects());
    }

    @ParameterizedTest
    @EnumSource
    public void positionsStayValidWhileSimulating(Scenario scenario) {
        GravitySimulation simulation = scenario.createSimulation().getGravitySimulation();

        for (int i = 0; i < 500; i++) {
            simulation.computeNextStep();
        }

        assertThat(simulation.getObjects()).isNotEmpty()
                .allSatisfy(o -> assertThat(o.getLastPosition().magnitude()).isFinite());
    }

    @ParameterizedTest
    @CsvSource({"TWO_COLLIDING, 1", "TWO_NON_COLLIDING, 2"})
    public void collisionScenariosBehaveAsNamed(Scenario scenario, int expectedCount) {
        List<SpaceObject> objects = scenario.createObjects();
        GravitySimulation simulation = new GravitySimulation(objects, new SimulationParameters(1));

        for (int i = 0; i < 20_000; i++) {
            simulation.computeNextStep();
        }

        assertThat(simulation.getObjects()).hasSize(expectedCount);
    }
}
