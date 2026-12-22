package ch.fadre.gravitySimulation;

import ch.fadre.gravitySimulation.model.ModelSimulation;
import ch.fadre.gravitySimulation.model.ResetHandler;
import ch.fadre.gravitySimulation.model.Scenario;
import ch.fadre.gravitySimulation.model.SimulationParameters;
import ch.fadre.gravitySimulation.model.SpaceObject;
import ch.fadre.gravitySimulation.view.ViewSimulation;

import java.util.ArrayList;
import java.util.List;

public class SimulationController {

    private ModelSimulation modelSimulation;
    private ViewSimulation viewSimulation;
    private ResetHandler resetHandler;
    private List<ParameterListener> parameterListeners = new ArrayList<>();
    private List<ScenarioListener> scenarioListeners = new ArrayList<>();
    private Scenario scenario;

    public SimulationController(Scenario initialScenario) {
        scenario = initialScenario;
        modelSimulation = initialScenario.createSimulation();
        resetHandler = new ResetHandler();
    }

    public void setViewSimulation(ViewSimulation viewSimulation) {
        this.viewSimulation = viewSimulation;
    }

    public void startSimulation() {
        resetHandler.init(modelSimulation);
        modelSimulation.startSimulation();
        if(viewSimulation != null){
            viewSimulation.startViewSimulation();
        }
    }

    public void stopSimulation() {
        if(viewSimulation != null){
            viewSimulation.stopViewSimulation();
        }
        modelSimulation.stop();
    }

    public void addObject(SpaceObject newObject){
        modelSimulation.addObject(newObject);
        if(viewSimulation != null){
            viewSimulation.addObject(newObject);
        }
    }

    public ModelSimulation getModelSimulation() {
        return modelSimulation;
    }

    public ViewSimulation getViewSimulation() {
        return viewSimulation;
    }

    public void addParameterListener(ParameterListener listener){
        parameterListeners.add(listener);
    }

    public void addScenarioListener(ScenarioListener listener){
        scenarioListeners.add(listener);
    }

    public Scenario getScenario() {
        return scenario;
    }

    public void resetScene() {
        restartWith(resetHandler.getInitialSimulationParameters(), resetHandler.getInitialObjects());
    }

    /**
     * Replaces the current simulation with the given scenario and starts it from the beginning.
     */
    public void loadScenario(Scenario newScenario) {
        scenario = newScenario;
        restartWith(newScenario.createParameters(), newScenario.createObjects());
        scenarioListeners.forEach(l -> l.scenarioLoaded(newScenario));
    }

    private void restartWith(SimulationParameters parameters, List<SpaceObject> objects) {
        stopSimulation();

        modelSimulation.setSimulationParameters(parameters);
        parameterListeners.forEach(l -> l.parametersChanged(parameters));
        modelSimulation.setNewObjects(objects);
        if(viewSimulation != null){
            viewSimulation.setModelSimulation(modelSimulation);
        }

        startSimulation();
    }

}
