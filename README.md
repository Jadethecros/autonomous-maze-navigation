# Marsrover – ActivityBot Mission & Maze Navigation

A university team project simulating a Mars rover mission using a **Parallax ActivityBot**. Controlled remotely from a command center without direct line of sight, the rover must locate a mine (labyrinth), navigate through it under simulated communication delays, collect neodymium magnets, and return safely to the landing zone within a 15-minute time limit.

## Mission Objectives
1. Locate the entrance to the mine (labyrinth) using delayed overhead imagery.
2. Navigate autonomously and via remote commands inside the mine without visual contact.
3. Collect at least one neodymium magnet.
4. Return to the landing zone within **15 minutes**.

## Key Challenges & Constraints
- **No Line of Sight:** Operators rely solely on sensor feedback, a custom GUI, and periodic overhead images (initial image after 5 minutes, updates every 2 minutes).
- **Simulated Communication Delay:** Multi-second latency and potential connection drops simulated via TCP (`NetworkDelayer.jar`).
- **Configurable Networking:** The GUI supports configurable IP addresses to connect either directly to the ActivityBot or through the delay proxy.

## System Architecture
- **Hardware:** Parallax ActivityBot, integrated distance/environmental sensors, and laser sensor module.
- **Communication:** Custom line-based TCP protocol over Wi-Fi between the command-center GUI and the rover.
- **Control Software (GUI):** Custom graphical user interface for mission control, telemetry/sensor visualization, and command dispatch.
- **Embedded Software:** State-machine-based firmware on the ActivityBot handling both remote commands and autonomous safety/navigation routines.

## Repository Structure
- `rover/` – Embedded code for the ActivityBot
- `gui/` – Command center graphical user interface
- `docs/` – System architecture, UML class diagram, state machine, communication protocol (ABNF), and final report

## Tech Stack
- **Platform:** Parallax ActivityBot
- **Languages:**
- **Networking:** TCP/IP over Wi-Fi (`NetworkDelayer.jar` for latency simulation)
- **Tools:** SimpleIDE, Git/GitLab

## Team Project
Developed as a collaborative 4–5 person team project in *Computer Engineering* (University of Augsburg).

