> [!IMPORTANT]
> **This is an unofficial Minecraft 26.3 (Fabric / Create Fly) port, made with AI.**
> The porting work (code changes, data conversion and test runs) was done by **Claude**, an AI model by
> Anthropic, directed by the owner of this repository. Treat the code as AI-written: it has not had a
> line-by-line human review.
>
> It is not made or endorsed by the original authors. Please report problems with this port here, not to them.
>
> - **Started from:** [Create-In-Locomotion/Create-Escalated](https://github.com/Create-In-Locomotion/Create-Escalated) 1.3.2 (NeoForge 1.21.1)
> - **Changes:** ported to Fabric 26.3 and Create Fly 6.0.9-3; see "This port" below
> - **Testing:** walkways, escalators, moving entities and breaking checked on a headless test server; drawing checked
>   with screenshots on a test client; not yet played by a person
> - **License:** MIT, as before (see `LICENSE`)
> - **Modified:** December 2026

## This port

- Needs Create Fly 26.3-6.0.9-3 or newer 6.0.x, and Fabric API. Install it on both the server and the client.
- Server settings are in `config/escalated.properties` (max walkway length, escalator height and widths, and whether
  diving boots stop walkway motion). The file is read at startup and is not sent from server to client, so set it the
  same on both.
- Differences from the original:
  - Walkway steps and handrails are drawn by block entity renderers, not Flywheel instances. They look the same but
    cost more with very many walkways in view.
  - No Sable (Create: Aeronautics) support: walkways on ships and walkways moving ships are left out.
  - The data generators were removed; the generated files are kept as plain resources.
  - The recipes use the iron chain (vanilla renamed the chain).
- Build with Java 25: `./gradlew build`. In-game checks: `./gradlew runGametest` (server) and
  `./gradlew runClientGametest` (client, takes screenshots). Both run in throwaway folders under `build/`.

The original authors' description follows.

# Create: Escalated

A mod that adds functional, aesthetic, and rotation-powered escalators to Create.

[Join the Discord server (Create Big Cannons) here.](https://discord.gg/vgfMMUUgvT)

[![Video](https://img.youtube.com/vi/OPUgmTPTLYM/0.jpg)](https://www.youtube.com/watch?v=OPUgmTPTLYM)

This mod adds a few things:

*   Aesthetic walkways and escalators (two materials) that are powered using rotational force, similar to Create belts
*   Some ponders to help you construct walkways and escalators
*   Some small advancements

An rbasamoyai mod.

Icon by LopyLuna.
