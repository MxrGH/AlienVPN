# AlienVPN

A lightweight Minecraft Java VPN client with a customizable EasyGUI direction.

## Current development target

- Minecraft Java 26.3
- Fabric Loader 0.20.1
- Fabric API 0.169.4+26.3
- Java 25
- Open the in-game screen with **Right Shift**

## What is implemented

- Fabric client mod entrypoint and Right Shift keybind.
- AlienVPN screen foundation.
- Fetches the live server directory from both Germany Supabase projects:
  - Germany #1: `vakjhlbxpwecuogunxmq`
  - Germany #2: `vwkyyvuixdjrzzxxzdvj`
- Combines available online servers and can select one randomly.
- A GitHub Actions workflow builds the Fabric 26.3 JAR and uploads it as an artifact.

## Important: VPN tunnel status

The Supabase projects are **server directories**, not VPN machines. The directories only expose real endpoint metadata for servers that are registered as online.

The in-game client currently fetches and selects directory entries. It does **not** yet establish a WireGuard tunnel. A working tunnel still requires:
1. A real Germany host running WireGuard.
2. A server-side peer provisioning mechanism so each client gets its own key pair and peer configuration.
3. A Windows tunnel service/helper and explicit user approval before changing network routing.

Never put a WireGuard private key, Supabase service-role key, or other secret in this repository or in a public client build. Client private keys must stay on the user's device; server credentials must stay on the server.

An empty directory means no server is currently available. The client must not invent endpoint addresses or report a fake connected state.

## Build

Use JDK 25 and Gradle 9.8.0:

```powershell
gradle build --no-daemon
```

The JAR is created under `build/libs/`. The GitHub Actions workflow also builds it on pushes to `main`.

## Planned work

- Finish and test the 26.3 screen against the current Fabric API.
- Add editable EasyGUI themes and persisted settings.
- Implement safe WireGuard client provisioning and tunnel lifecycle.
- Port the shared client to the other requested Minecraft versions/loaders after the first target is verified.
