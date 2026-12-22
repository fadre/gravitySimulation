package ch.fadre.gravitySimulation.model;

import java.util.List;
import java.util.function.Supplier;

/**
 * The configurations that can be loaded from the menu.
 */
public enum Scenario {

    FIVE_OBJECTS("Five Objects", "A heavy object with four light ones.",
            0.01, 150, new ModelFactory()::create5Objects),
    SOLAR_SYSTEM("Solar System", "Sun and planets, starting on 1 January 2000. One simulated second is one minute, "
            + "50 units are the distance from the earth to the sun. Radii are exaggerated.",
            SolarSystemFactory.TIME_STEP, 700, new SolarSystemFactory()::createSolarSystem),
    HEAVY_CENTER("Heavy Center", "A very heavy object that attracts four light ones.",
            0.01, 250, new ModelFactory()::create4Objects),
    TWO_COLLIDING("Two Objects, Colliding", "Two objects on a direct collision course.",
            0.01, 250, new ModelFactory()::create2Colliding),
    TWO_NON_COLLIDING("Two Objects, Not Colliding", "A light object that passes a heavy one.",
            0.01, 250, new ModelFactory()::create2NonColliding),
    MANY_OBJECTS("Many Objects", "A grid of objects with random speeds and three heavy ones.",
            0.01, 500, new ModelFactory()::createManyObjects);

    private final String displayName;
    private final String description;
    private final double timeStep;
    private final double cameraDistance;
    private final Supplier<List<SpaceObject>> objects;

    Scenario(String displayName, String description, double timeStep, double cameraDistance,
             Supplier<List<SpaceObject>> objects) {
        this.displayName = displayName;
        this.description = description;
        this.timeStep = timeStep;
        this.cameraDistance = cameraDistance;
        this.objects = objects;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public double getCameraDistance() {
        return cameraDistance;
    }

    public SimulationParameters createParameters() {
        return new SimulationParameters(timeStep, true, true);
    }

    /**
     * @return new objects on every call, because the simulation modifies them
     */
    public List<SpaceObject> createObjects() {
        return objects.get();
    }

    public ModelSimulation createSimulation() {
        return new ModelSimulation(new GravitySimulation(createObjects(), createParameters()));
    }
}
