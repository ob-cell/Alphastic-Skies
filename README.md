# Alphastic Skies

<img src="https://i.imgur.com/9qalMAQ.png" width="50%" alt="Description">

A simple fabric mod that changes the sky renderer to make it fit to Notch's original vision of a sky (Alpha - beta).

# Setup

## Prerequisites

*    Java Development Kit (JDK) 21 (or the version required by your target Minecraft version)
*    Git
*    An IDE (Visual Studio Code works too with Extension Pack for Java and Gradle for Java extensions.)

## 1. Clone the repository
```
git clone https://github.com/ob-cell/Alphastic-Skies.git
cd Alphastic-Skies
```
## 2. Build the mod (on VScode)
After you do all the changes you want build the jar files with the following
**On VScode:**
```
./gradlew build
```
The compiled .jar file will be generated in the build/libs/ directory.

## 2.1 Build the mod (on IntelliJ IDEA)
* Open IntelliJ and select Open.
* Navigate to the cloned folder and select the **build.gradle file**.
* Open as Project and wait for Gradle to import and sync dependencies.
* Run **./gradlew genSources** in the terminal if references are not resolving.

## 3. Test the mod

To launch Minecraft directly on your IDE/Code editor execute the following command:
```
./gradlew runClient
```

## Important note

I used AI to help me with some parts of the code. it's clearly annotated on the codes in question so there isn't any confusion.

## License

This template is available under the CC0 license. Feel free to learn from it and incorporate it in your own projects.


<img src="https://i.imgur.com/jA5disL.png" width="50%" alt="Description">
