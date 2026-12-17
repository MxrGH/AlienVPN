# AlienVPN

A Minecraft Java VPN client with a customizable EasyGUI interface. This repository is under active development.

## Current implemented target

- Minecraft Java 26.3
- Fabric Loader 0.20.1
- Fabric API 0.169.4+26.3
- Java 25
- Open the in-game screen with **Right Shift**

## Implemented so far

- Fabric client entrypoint and Right Shift keybind.
- In-game server-directory refresh against both Germany Supabase projects.
- Validates German WireGuard directory records, filters malformed entries, deduplicates endpoints, and supports random selection.
- Custom interactive rounded glass-style buttons (not vanilla rectangular button widgets), including hover/disabled states, accent outlines, and configurable corner radius.
- Rounded EasyGUI panel with Dark and Light themes and four persistent accent colors.
- Theme/accent/radius preferences persist in the Fabric config directory.
- GitHub Actions compiles the current Fabric 26.3 development target. It does not publish JAR artifacts.

## VPN connectivity: blocked by missing server infrastructure

The two Supabase projects are **control-plane directories, not VPN servers**. A fresh database check found:

| Directory | Registered rows | Active online German WireGuard endpoints |
| --- | ---: | ---: |
| Germany #1 (`vakjhlbxpwecuogunxmq`) | 0 | 0 |
| Germany #2 (`vwkyyvuixdjrzzxxzdvj`) | 0 | 0 |

The client therefore has no real endpoint to connect to. It must not invent server addresses, create fake tunnel status, or report Connected based only on a directory response.

A real release requires:
1. A real Germany host running WireGuard for each intended endpoint.
2. Secure peer provisioning that creates a unique client key pair and config for each user.
3. A Windows tunnel helper/service, including safe start/stop and explicit approval before changing routes.
4. End-to-end tests that verify the WireGuard handshake and OS tunnel state before the UI reports Connected.

Private keys and service-role credentials must never be committed to this repository or exposed in the client. Client private keys stay on the user's device.

## Requested compatibility targets

The requested matrix is:
- Minecraft 26.1.2: Fabric, Forge, NeoForge
- Minecraft 26.2: Fabric, Forge, NeoForge
- Minecraft 26.3: Fabric, Forge, NeoForge
- Minecraft 26.4: Fabric only

Only the Fabric 26.3 development target is currently implemented and CI-verified. The other version/loader targets are not yet implemented or verified.

## Remaining release blockers

- Port and compile all requested Minecraft versions/loaders.
- Finish the complete EasyGUI theme/settings surface and verify it in-game.
- Provision two real Germany WireGuard endpoints and secure client peer enrollment.
- Implement the Windows tunnel helper and truthful connection lifecycle.
- Perform real end-to-end tunnel tests before any release.

## Build (development/testing only)

Use JDK 25 and Gradle 9.8.0:

```powershell
gradle build --no-daemon --no-configuration-cache
```

This is a developer build, not a finished VPN release. **No JAR is being published while the requested compatibility targets and real VPN connectivity remain unfinished.**
