package ch.fadre.gravitySimulation.model;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.LockSupport;

public class ModelSimulation {

    /**
     * Limits how fast the simulation runs, so that it does not depend on the speed of the CPU
     * and does not keep a core busy for small simulations.
     */
    static final int MAX_STEPS_PER_SECOND = 500_000;

    private static final long NANOS_PER_STEP = 1_000_000_000L / MAX_STEPS_PER_SECOND;
    private static final int STEPS_PER_PACE_CHECK = 64;
    private static final long MIN_PAUSE_NANOS = 1_000_000L;
    private static final long MAX_LAG_NANOS = 50_000_000L;

    private final GravitySimulation gravitySimulation;

    private volatile boolean stop;
    private volatile boolean changesPending;
    private Thread simulationThread;

    //only written by the simulation thread while it is running
    private volatile long simulationStepCount;
    private volatile double simulatedTime;

    //guarded by this
    private final List<SpaceObject> newObjects = new ArrayList<>();
    private SimulationParameters currentParameters;

    public ModelSimulation(GravitySimulation gravitySimulation) {
        this.gravitySimulation = gravitySimulation;
        currentParameters = gravitySimulation.getParameters().copy();
    }

    public GravitySimulation getGravitySimulation() {
        return gravitySimulation;
    }

    public void startSimulation() {
        stop = false;
        simulationStepCount = 0;
        simulatedTime = 0;
        simulationThread = new Thread(this::runSimulation, "simulation");
        simulationThread.start();
    }

    private void runSimulation() {
        long paceStart = System.nanoTime();
        long stepsSincePaceStart = 0;
        while (!stop) {
            applyPendingChanges();
            gravitySimulation.computeNextStep();
            simulatedTime += gravitySimulation.getParameters().getTimeStep();
            simulationStepCount++;

            stepsSincePaceStart++;
            if (stepsSincePaceStart % STEPS_PER_PACE_CHECK == 0) {
                long ahead = stepsSincePaceStart * NANOS_PER_STEP - (System.nanoTime() - paceStart);
                if (ahead > MIN_PAUSE_NANOS) {
                    LockSupport.parkNanos(ahead);
                } else if (ahead < -MAX_LAG_NANOS) {
                    //too slow to reach the limit, do not try to catch up later
                    paceStart = System.nanoTime();
                    stepsSincePaceStart = 0;
                }
            }
        }
    }

    public synchronized void addObject(SpaceObject newObject) {
        newObjects.add(newObject);
        changesPending = true;
    }

    public double getSimulatedTime() {
        return simulatedTime;
    }

    private void applyPendingChanges() {
        if (!changesPending) {
            return;
        }
        synchronized (this) {
            gravitySimulation.setSimulationParameters(currentParameters.copy());
            newObjects.forEach(gravitySimulation::addObject);
            newObjects.clear();
            changesPending = false;
        }
    }

    public long getSimulationStepCount() {
        return simulationStepCount;
    }

    /**
     * Stops the simulation and waits until the current step is finished.
     */
    public void stop() {
        stop = true;
        if (simulationThread == null) {
            return;
        }
        try {
            simulationThread.join();
            simulationThread = null;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public synchronized SimulationParameters getCurrentParameters() {
        return currentParameters.copy();
    }

    public synchronized void setSimulationParameters(SimulationParameters simulationParameters) {
        currentParameters = simulationParameters.copy();
        changesPending = true;
    }

    public synchronized void setTimeStep(double newTimeStep) {
        currentParameters.setTimeStep(newTimeStep);
        changesPending = true;
    }

    /**
     * Replaces all objects. Has no effect while the simulation is running.
     */
    public synchronized void setNewObjects(List<SpaceObject> initialObjects) {
        if (simulationThread != null) {
            return;
        }
        newObjects.clear();
        gravitySimulation.setNewObjects(initialObjects);
    }

    public int getObjectCount() {
        return gravitySimulation.getObjects().size();
    }
}
