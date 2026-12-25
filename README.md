# Marsrover – ActivityBot Mission & Maze Navigation

A university team project simulating a Mars rover mission using a **Parallax ActivityBot** (*WALL-E*). Controlled remotely from a command center without direct line of sight, the rover locates a mine (labyrinth), navigates through it under simulated communication delays, collects neodymium magnets, and returns safely to the landing zone within a 15-minute time limit.

<img width="291" height="485" alt="grafik" src="https://github.com/user-attachments/assets/b42b5466-d565-4e7d-a6fa-544575384ab1" />


## Mission Objectives
1. Locate the entrance to the mine (labyrinth) using delayed overhead imagery.
2. Navigate autonomously and via remote commands inside the mine without visual contact.
3. Collect at least one neodymium magnet.
4. Return to the landing zone within **15 minutes**.

## Key Challenges & Constraints
- **No Line of Sight:** Operators rely solely on sensor feedback, a custom Java GUI with live mapping, and periodic overhead images (initial image after 5 minutes, updates every 2 minutes).
- **Simulated Communication Delay:** Multi-second latency and potential connection drops simulated via TCP (`NetworkDelayer.jar`).
- **Configurable Networking:** The GUI supports configurable IP addresses to connect either directly to the ActivityBot or through the delay proxy.

## System Architecture
- **Hardware:** Parallax ActivityBot, **VL53L0X** laser distance sensor, ultrasonic sensor (`ping`), and Wi-Fi module.
- **Embedded Software (`rover/`):** Propeller C firmware handling motor control (`abdrive360`), VL53L0X laser scanning, Wi-Fi command parsing, and autonomous routines.
- **Control Software (`gui/`):** Java desktop application providing manual/command control (`ControlFrame`, `DriveToPanel`), TCP communication (`RobotClient`, `Sender`, `Receiver`), and laser-scan visualization/mapping (`MapFrame`, `MapPanel`, `LaserMap`).
- **Communication:** Custom line-based TCP protocol over Wi-Fi between the command-center GUI and the rover.

## Repository Structure
- `SIMPLE_IDE/` – Embedded Propeller C code for the ActivityBot (`Wall-E.c`, sensor & control modules)
- `JAVA/WALL-E_J/src/` – Java command center GUI
- `docs/` – Final project documentation (`Dokumentation_Gruppe102.pdf`)

## Tech Stack
- **Platform:** Parallax ActivityBot (Propeller microcontroller)
- **Languages:** C (Propeller C), Java
- **Sensors & Hardware:** VL53L0X laser rangefinder, ultrasonic sensor (Ping), 360° feedback servos
- **Networking:** TCP/IP over Wi-Fi (`NetworkDelayer.jar` for latency simulation)
- **Tools:** SimpleIDE, IntelliJ IDEA, Git/GitLab

## Team Project
Developed as a collaborative team project (Group 102) in *Computer Engineering* (University of Augsburg).
```[cite: 14]
