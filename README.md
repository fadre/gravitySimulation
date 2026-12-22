# gravitySimulation
JavaFx based gravity simulation that simulates bodies that affect each other by gravitational forces.



![Screenshot](/docs/UI.png)

## Build and run

Requires Java 25. If it is not installed, Gradle downloads a matching JDK (Gradle itself needs Java 17 or newer to start).

* Run: `./gradlew run`
* Build and test: `./gradlew build`
* Coverage of the simulation logic (without the UI): `build/reports/jacoco/test/html/index.html` after a build

## Configurations

The *Configuration* menu loads one of the available configurations and starts the simulation from the beginning, for example an approximate model of the solar system.

Navigation in Scene:

* Move forward: W, (or Ctrl + Up)
* Move backward: S, (or Ctrl + Down)
* Move left: A  (or Ctrl + Left)
* Move right: D, (or Ctrl + Right)
* Zoom: mouse wheel


* Rotate-Z clockwise: Alt + A
* Rotate-Z counterclockwise: Alt + D
* Rotate-X clockwise: Alt + W 
* Rotate-X clockwise: Alt + S 
