package ch.fadre.gravitySimulation.model;

import javafx.geometry.Point3D;
import javafx.scene.paint.Color;

public class SpaceObject {

    private static final double ONE_THIRD = 1.0 / 3.0;
    private static final double SPHERE_EQUATION_CONSTANT = 0.620350490899400;

    //in kg
    private double mass = 1;
    private double radius = 1;

    private double lastX;
    private double lastY;
    private double lastZ;

    //in m/s
    private double lastSpeedX;
    private double lastSpeedY;
    private double lastSpeedZ;

    //in m/s^2
    private double accelerationX;
    private double accelerationY;
    private double accelerationZ;

    private boolean removed = false;

    //optional, null if not set
    private String name;
    private Color color;

    public SpaceObject(double radius) {
        this.radius = radius;
    }

    public SpaceObject(double radius, double mass) {
        this(radius);
        this.mass = mass;
    }

    public SpaceObject() {
    }

    SpaceObject copy() {
        SpaceObject copy = new SpaceObject(radius, mass);
        copy.setLastPosition(getLastPosition());
        copy.setLastSpeed(getLastSpeed());
        copy.setName(name);
        copy.setColor(color);
        return copy;
    }

    double squaredDistanceTo(SpaceObject other) {
        double dx = other.lastX - lastX;
        double dy = other.lastY - lastY;
        double dz = other.lastZ - lastZ;
        return dx * dx + dy * dy + dz * dz;
    }

    void resetAcceleration() {
        accelerationX = 0;
        accelerationY = 0;
        accelerationZ = 0;
    }

    /**
     * Accelerates this and the other body towards each other.
     */
    void attract(SpaceObject other, double forcePerDistance) {
        double dx = other.lastX - lastX;
        double dy = other.lastY - lastY;
        double dz = other.lastZ - lastZ;

        double factor = forcePerDistance / mass;
        accelerationX += dx * factor;
        accelerationY += dy * factor;
        accelerationZ += dz * factor;

        double otherFactor = forcePerDistance / other.mass;
        other.accelerationX -= dx * otherFactor;
        other.accelerationY -= dy * otherFactor;
        other.accelerationZ -= dz * otherFactor;
    }

    /**
     * Semi-implicit Euler: the new speed is used to compute the new position.
     */
    void move(double timeStep) {
        lastSpeedX += accelerationX * timeStep;
        lastSpeedY += accelerationY * timeStep;
        lastSpeedZ += accelerationZ * timeStep;

        lastX += lastSpeedX * timeStep;
        lastY += lastSpeedY * timeStep;
        lastZ += lastSpeedZ * timeStep;
    }

    /**
     * Inelastic collision that preserves mass, volume and momentum. The other body is marked as removed.
     */
    void absorb(SpaceObject other) {
        double newMass = mass + other.mass;
        lastSpeedX = (lastSpeedX * mass + other.lastSpeedX * other.mass) / newMass;
        lastSpeedY = (lastSpeedY * mass + other.lastSpeedY * other.mass) / newMass;
        lastSpeedZ = (lastSpeedZ * mass + other.lastSpeedZ * other.mass) / newMass;
        //V = 4/3 * PI * r^3 , solved to r = constant * V^1/3
        radius = SPHERE_EQUATION_CONSTANT * Math.pow(getVolume() + other.getVolume(), ONE_THIRD);
        mass = newMass;
        other.removed = true;
    }

    Point3D getAcceleration() {
        return new Point3D(accelerationX, accelerationY, accelerationZ);
    }

    public Point3D getLastPosition() {
        return new Point3D(lastX, lastY, lastZ);
    }

    public void setLastPosition(Point3D inLastPosition) {
        lastX = inLastPosition.getX();
        lastY = inLastPosition.getY();
        lastZ = inLastPosition.getZ();
    }

    public double getMass() {
        return mass;
    }

    public double getRadius() {
        return radius;
    }

    public void setMass(double inMass) {
        mass = inMass;
    }

    public Point3D getLastSpeed() {
        return new Point3D(lastSpeedX, lastSpeedY, lastSpeedZ);
    }

    public void setLastSpeed(Point3D inLastSpeed) {
        lastSpeedX = inLastSpeed.getX();
        lastSpeedY = inLastSpeed.getY();
        lastSpeedZ = inLastSpeed.getZ();
    }

    public double getVolume() {
        return 4.0 / 3.0 * Math.PI * radius * radius * radius;
    }

    public void setRadius(double radius) {
        this.radius = radius;
    }

    public boolean isRemoved() {
        return removed;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Color getColor() {
        return color;
    }

    public void setColor(Color color) {
        this.color = color;
    }
}
