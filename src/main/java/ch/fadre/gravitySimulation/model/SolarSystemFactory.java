package ch.fadre.gravitySimulation.model;

import javafx.geometry.Point3D;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.List;

/**
 * Creates the sun and the eight planets with their approximate positions and speeds on
 * 1 January 2000 (J2000).
 * <p>
 * Real distances and times are scaled to fit the scene:
 * <ul>
 * <li>50 length units are one astronomical unit</li>
 * <li>one simulated second is one minute</li>
 * </ul>
 * Orbits and mass ratios are realistic. The radii are strongly exaggerated, otherwise the planets
 * would not be visible. Moons are left out, because they would be inside of their planet.
 * The ecliptic is the x/z plane, with north in direction of the y axis.
 */
public class SolarSystemFactory {

    public static final double UNITS_PER_AU = 50;
    public static final double SECONDS_PER_DAY = 24 * 60;
    public static final double TIME_STEP = 0.1;

    private static final double SECONDS_PER_YEAR = 365.25 * SECONDS_PER_DAY;

    //Kepler's third law, with one AU and one year for the earth
    static final double SUN_MASS = 4 * Math.PI * Math.PI * Math.pow(UNITS_PER_AU, 3)
            / (SECONDS_PER_YEAR * SECONDS_PER_YEAR * GravitySimulation.GRAVITY_CONSTANT);

    /**
     * Orbital elements at J2000, see "Approximate Positions of the Planets" by JPL. Angles are in degrees.
     *
     * @param massRatio mass of the sun divided by the mass of the planet
     */
    private record Planet(String name, Color color, double radius, double massRatio, double semiMajorAxisAu,
                          double eccentricity, double inclination, double meanLongitude,
                          double perihelionLongitude, double ascendingNode) {
    }

    private static final List<Planet> PLANETS = List.of(
            new Planet("Mercury", Color.DARKGRAY, 0.9, 6023600, 0.38709927, 0.20563593, 7.00497902, 252.25032350, 77.45779628, 48.33076593),
            new Planet("Venus", Color.KHAKI, 1.5, 408523.7, 0.72333566, 0.00677672, 3.39467605, 181.97909950, 131.60246718, 76.67984255),
            //including the mass of the moon
            new Planet("Earth", Color.DODGERBLUE, 1.6, 328900.56, 1.00000261, 0.01671123, -0.00001531, 100.46457166, 102.93768193, 0),
            new Planet("Mars", Color.ORANGERED, 1.2, 3098708, 1.52371034, 0.09339410, 1.84969142, -4.55343205, -23.94362959, 49.55953891),
            new Planet("Jupiter", Color.SANDYBROWN, 6, 1047.3486, 5.20288700, 0.04838624, 1.30439695, 34.39644051, 14.72847983, 100.47390909),
            new Planet("Saturn", Color.WHEAT, 5, 3497.898, 9.53667594, 0.05386179, 2.48599187, 49.95424423, 92.59887831, 113.66242448),
            new Planet("Uranus", Color.PALETURQUOISE, 4, 22902.98, 19.18916464, 0.04725744, 0.77263783, 313.23810451, 170.95427630, 74.01692503),
            new Planet("Neptune", Color.ROYALBLUE, 4, 19412.24, 30.06992276, 0.00859048, 1.77004347, -55.12002969, 44.96476227, 131.78422574));

    public List<SpaceObject> createSolarSystem() {
        SpaceObject sun = createObject("Sun", Color.GOLD, 8, SUN_MASS);
        List<SpaceObject> objects = new ArrayList<>();
        objects.add(sun);

        Point3D planetMomentum = Point3D.ZERO;
        for (Planet planet : PLANETS) {
            SpaceObject object = createPlanet(planet);
            planetMomentum = planetMomentum.add(object.getLastSpeed().multiply(object.getMass()));
            objects.add(object);
        }
        //without this, the whole system would slowly drift away
        sun.setLastSpeed(planetMomentum.multiply(-1 / SUN_MASS));
        return objects;
    }

    private SpaceObject createPlanet(Planet planet) {
        double mass = SUN_MASS / planet.massRatio();
        double a = planet.semiMajorAxisAu() * UNITS_PER_AU;
        double e = planet.eccentricity();
        double meanAnomaly = Math.toRadians(planet.meanLongitude() - planet.perihelionLongitude());
        double eccentricAnomaly = solveKeplerEquation(meanAnomaly, e);
        double cosE = Math.cos(eccentricAnomaly);
        double sinE = Math.sin(eccentricAnomaly);
        double minorAxisFactor = Math.sqrt(1 - e * e);

        //position and speed in the orbital plane, with the perihelion in direction of x
        double meanMotion = Math.sqrt(GravitySimulation.GRAVITY_CONSTANT * (SUN_MASS + mass) / (a * a * a));
        double anomalySpeed = meanMotion / (1 - e * cosE);
        double x = a * (cosE - e);
        double y = a * minorAxisFactor * sinE;
        double speedX = -a * sinE * anomalySpeed;
        double speedY = a * minorAxisFactor * cosE * anomalySpeed;

        SpaceObject object = createObject(planet.name(), planet.color(), planet.radius(), mass);
        object.setLastPosition(toScene(planet, x, y));
        object.setLastSpeed(toScene(planet, speedX, speedY));
        return object;
    }

    private SpaceObject createObject(String name, Color color, double radius, double mass) {
        SpaceObject object = new SpaceObject(radius, mass);
        object.setName(name);
        object.setColor(color);
        return object;
    }

    /**
     * Solves M = E - e * sin(E) for E with Newton's method.
     */
    private double solveKeplerEquation(double meanAnomaly, double eccentricity) {
        double eccentricAnomaly = meanAnomaly;
        for (int i = 0; i < 10; i++) {
            double error = eccentricAnomaly - eccentricity * Math.sin(eccentricAnomaly) - meanAnomaly;
            eccentricAnomaly -= error / (1 - eccentricity * Math.cos(eccentricAnomaly));
        }
        return eccentricAnomaly;
    }

    private Point3D toScene(Planet planet, double x, double y) {
        double perihelion = Math.toRadians(planet.perihelionLongitude() - planet.ascendingNode());
        double node = Math.toRadians(planet.ascendingNode());
        double inclination = Math.toRadians(planet.inclination());

        double inPlaneX = x * Math.cos(perihelion) - y * Math.sin(perihelion);
        double inPlaneY = x * Math.sin(perihelion) + y * Math.cos(perihelion);

        double tiltedY = inPlaneY * Math.cos(inclination);
        double eclipticX = inPlaneX * Math.cos(node) - tiltedY * Math.sin(node);
        double eclipticY = inPlaneX * Math.sin(node) + tiltedY * Math.cos(node);
        double eclipticZ = inPlaneY * Math.sin(inclination);
        return new Point3D(eclipticX, eclipticZ, -eclipticY);
    }
}
