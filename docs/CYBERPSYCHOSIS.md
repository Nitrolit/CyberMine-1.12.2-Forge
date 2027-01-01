# Cyberpsychosis — design and implementation plan

## Design goals

Cyberpsychosis is a hidden, three-stage gameplay system. The affected player receives no meter, warning, stage label, or explicit notification. The player discovers the condition through changes in perception.

The system is inspired by the atmosphere and subjective experience of Cyberpunk: Edgerunners, but all events, entities, and implementation are original to CyberMine.

## Core rules

- Cyberpsychosis state is stored by the server in the player's persisted NBT data.
- Progression is hidden from the affected player. No HUD meter or stage announcement is shown.
- Each player has an independent hallucination set, even when multiple players are at the same stage.
- Hallucinations are client-side visual representations. They must not mutate real entities, change AI, deal damage, alter collision, or affect the world.
- A player must never receive another player's personal hallucinations.
- Shared hallucinations are a separate, explicitly identified class of illusion. The server may select some existing illusion events for shared presentation when the number of affected players is high. Sharing must not turn an illusion into a real entity.
- The real entity state remains authoritative on the server. Client rendering must fall back to the real entity whenever illusion data is missing, stale, or invalid.

## Stages

### Stage 1 — early perceptual distortion

- After ability use and a delay, select a nearby peaceful entity.
- For the affected player only, render it as a randomly selected hostile-looking entity.
- Example mappings are illustrative, not fixed: pig to spider, villager to zombie, cow to creeper.
- The illusion lasts approximately 5–10 seconds, then the real appearance is restored.
- Future visual work may add a short glitch / morph animation.

### Stage 2 — approaching hallucinations

- Up to three nearby peaceful entities may be visually replaced at once.
- If there are not enough suitable entities, create a client-side hallucination entity.
- The hallucination slowly approaches the affected player.
- It vanishes abruptly when it gets very close, or when it is no longer observed, without a death animation or world drop.
- It cannot attack, collide, or affect gameplay.

### Stage 3 — severe perceptual distortion

- Entity appearance substitutions become highly random and can affect both peaceful and hostile entities.
- Four additional hallucination entities may appear from different directions.
- These entities look threatening but cannot attack or affect the player.
- The stage may use stronger visual distortion and short glitch effects.

## Multiplayer perception and sharing

Each player has a personal illusion namespace / event stream. Two players at the same stage can see different entities in the same location.

When the server has many players with active cyberpsychosis, it may switch selected illusion events into a shared stream:
- The server selects and identifies the shared illusion event.
- Only eligible affected clients receive that event.
- Clients render the same shared event consistently, while retaining their own personal events.
- Shared events remain cosmetic and non-interactive.
- A shared event must not overwrite or reveal another player's private hallucination state.

The load threshold and eligibility policy are to be tuned after the first multiplayer prototype. Do not hard-code a guessed threshold before profiling.

## Suggested code boundaries

- `CyberpsychosisManager`: server-side hidden progression and stage lookup.
- `HallucinationManager`: personal illusion selection, lifetimes, and event bookkeeping.
- `SharedHallucinationManager`: server-side selection and distribution of shared illusion events.
- `HallucinationRenderer`: client-only entity appearance substitution and hallucination rendering.
- `CyberpsychosisEffects`: client-only screen distortion, visual noise, and transition effects.
- Network messages must carry only the minimum illusion event data required by the receiving client.

## Implementation order

1. Add server-side hidden state and progression storage without adding a HUD or player-facing warnings.
2. Add personal illusion event messages and client-side event storage.
3. Implement safe entity appearance substitution for the local player.
4. Add stage 2 and stage 3 client-only hallucination entities.
5. Add shared illusion selection and multiplayer distribution.
6. Add transition animations, audio cues, and visual distortion.
7. Test dedicated server, integrated server, reconnect, respawn, dimension changes, and multiple clients.

## Safety and correctness constraints

- Never replace or modify the actual server entity.
- Never send personal hallucinations to unrelated clients.
- Never use an illusion entity as a real combat entity.
- Clean up expired illusion events and all client state on disconnect / world unload.
- Handle entity despawn, dimension changes, unloaded chunks, and missing entity IDs without crashes.
- Keep all new APIs compatible with Java 8 and Forge 1.12.2.
