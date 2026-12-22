package ch.fadre.gravitySimulation.model;

import javafx.geometry.Point3D;

import java.util.ArrayList;
import java.util.List;


@SuppressWarnings("WeakerAccess")
public class GravitySimulation {

    //in m^3 / (kg * s^2)
    static final double GRAVITY_CONSTANT = 6.674E-11;

    private List<SpaceObject> objects;
    private SimulationParameters parameters;

    public GravitySimulation(List<SpaceObject> inObjects, SimulationParameters inParameters) {
        objects = new ArrayList<>(inObjects);
        parameters = inParameters.copy();
    }

    void computeNextStep() {
        boolean collisionFound = computeAccelerations();
        double timeStep = parameters.getTimeStep();
        for (int i = 0; i < objects.size(); i++) {
            objects.get(i).move(timeStep);
        }
        if (collisionFound && parameters.isMergeObjects()) {
            mergeCollidedObjects();
        }
    }

    /**
     * Visits every pair once and applies the force to both bodies. Works on primitive values,
     * because allocating vectors here dominates the run time of a step.
     *
     * @return true if at least one pair of bodies overlaps
     */
    private boolean computeAccelerations() {
        for (int i = 0; i < objects.size(); i++) {
            objects.get(i).resetAcceleration();
        }
        boolean collisionFound = false;
        for (int i = 0; i < objects.size(); i++) {
            SpaceObject body1 = objects.get(i);
            for (int j = i + 1; j < objects.size(); j++) {
                SpaceObject body2 = objects.get(j);
                double squaredDistance = body1.squaredDistanceTo(body2);
                collisionFound |= isCollided(body1, body2, squaredDistance);
                double force = computeGravityBetweenBodies(body1, body2, squaredDistance);
                if (force != 0) {
                    body1.attract(body2, force / Math.sqrt(squaredDistance));
                }
            }
        }
        return collisionFound;
    }

    private void mergeCollidedObjects() {
        for (SpaceObject current : objects) {
            for (SpaceObject other : objects) {
                if (current != other && !current.isRemoved() && !other.isRemoved()
                        && current.getRadius() >= other.getRadius() && current.getMass() >= other.getMass()
                        && isCollided(current, other)) {
                    current.absorb(other);
                }
            }
        }
        objects.removeIf(SpaceObject::isRemoved);
    }

    boolean isCollided(SpaceObject current, SpaceObject other) {
        return isCollided(current, other, current.squaredDistanceTo(other));
    }

    private boolean isCollided(SpaceObject current, SpaceObject other, double squaredDistance) {
        double noCollisionDistance = current.getRadius() + other.getRadius();
        return squaredDistance < noCollisionDistance * noCollisionDistance;
    }

    /**
     * @return the acceleration of the given body, which has to be part of this simulation
     */
    Point3D computeGravityVector(SpaceObject current) {
        computeAccelerations();
        return current.getAcceleration();
    }

    double computeGravityBetweenBodies(SpaceObject inBody1, SpaceObject inBody2) {
        return computeGravityBetweenBodies(inBody1, inBody2, inBody1.squaredDistanceTo(inBody2));
    }

    private double computeGravityBetweenBodies(SpaceObject inBody1, SpaceObject inBody2, double squaredDistance) {
        if (parameters.isWeakenCollisions() && isCollided(inBody1, inBody2, squaredDistance)) {
            return 0;
        }
        if (squaredDistance == 0) {
            //same position, the force has no direction
            return 0;
        }
        return GRAVITY_CONSTANT * inBody1.getMass() * inBody2.getMass() / squaredDistance;
    }

    public List<SpaceObject> getObjects() {
        return objects;
    }

    public SimulationParameters getParameters() {
        return parameters;
    }

    public void setSimulationParameters(SimulationParameters newParameters) {
        parameters = newParameters;
    }

    void setNewObjects(List<SpaceObject> newObjects) {
        objects = new ArrayList<>(newObjects);
    }

    void addObject(SpaceObject spaceObject) {
        this.objects.add(spaceObject);
    }
}
