package ch.fadre.gravitySimulation.model;

import java.util.List;

import static java.util.stream.Collectors.toList;

public class ResetHandler {

    private SimulationParameters simulationParameters;
    private List<SpaceObject> initialObjects;

    public void init(ModelSimulation modelSimulation) {
        simulationParameters = modelSimulation.getCurrentParameters().copy();
        initialObjects = modelSimulation.getGravitySimulation().getObjects().stream().map(SpaceObject::copy).collect(toList());
    }

    public SimulationParameters getInitialSimulationParameters() {
        return simulationParameters;
    }

    public List<SpaceObject> getInitialObjects() {
        return initialObjects;
    }
}

