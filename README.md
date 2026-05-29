# Quoridor_PROG6_Project
Project to code the board game "Quoridor"

We use JAVA 11 for this project.
You will need MAVEN to launch or make the .jar of the game.
## TO LAUNCH WITH MAVEN
Use this command in the root of the project ( where the file `pom.xml` is)
```
mvn clean compile exec:java
```

## TO CREATE THE .jar
Use this command at the same location as before. And it will create the .jar in the `target/` directory.
```
mvn clean compile assembly:single
```
## LAUNCH
Then if you are on Linux and you have the good version of java, launch it with
```
java -jar target/quoridor-1.0.jar
```

On Windows, simply run it in your file explorer.