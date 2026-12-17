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
- Initial in-game screen and server-directory refresh.
- Reads both Germany server directories:
  - Germany #1: `vakjhlbxpwecuogunxmq`
  - Germany #2: `vwkyyvuixdjrzzxxzdvj`
- Validates directory records as German WireGuard endpoints before displaying/selecting them.
- Combines results, removes duplicate endpoints, and can choose randomly from the available entries.
- CI compiles the current development target. CI does not publish downloadable JAR artifacts.

## VPN connectivity: not implemented yet

The Supabase projects are **server directories/control planes, not VPN machines**. They currently contain no registered online WireGuard endpoints. Therefore the client cannot establish a VPN connection yet.

A real release requires all of the following:
1. A real Germany host running WireGuard.
2. Secure peer provisioning that creates a unique client key pair and config for each user.
3. A Windows tunnel helper/service, including safe start/stop and explicit approval before changing routes.
4. End-to-end testing that verifies the tunnel is actually established before the UI reports Connected.

Private keys and service-role credentials must never be committed to this repository or exposed in the client. Client private keys stay on the user's device.

**The Connect action must not claim success until the operating-system tunnel is genuinely up.** An empty directory means no server is available; the client must never invent endpoint details or fake a connected state.

## Requested compatibility targets

The planned compatibility matrix is:
- Minecraft 26.1.2: Fabric, Forge, NeoForge
- Minecraft 26.2: Fabric, Forge, NeoForge
- Minecraft 26.3: Fabric, Forge, NeoForge
- Minecraft 26.4: Fabric

Only the Fabric 26.3 development target is currently present. Other versions/loaders are not implemented or verified yet.

## Planned work

- Finish the EasyGUI layout and editable/persisted themes.
- Implement the Germany WireGuard host and secure peer-provisioning flow.
- Implement and test the Windows tunnel helper and truthful connection lifecycle.
- Port and compile every requested Minecraft version/loader target.
- Run end-to-end tests before publishing any release.

## Build (development/testing only)

Use JDK 25 and Gradle 9.8.0:

```powershell
gradle build --no-daemon --no-configuration-cache
```

This is a developer build, not a finished VPN release. **No JAR is being published while the VPN and requested compatibility targets remain unfinished.**
