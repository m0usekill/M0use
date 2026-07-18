# Clue Casket Simulator

A fully offline clue scroll reward simulator. There is no connection to
your actual game account anywhere in this codebase - no `Client`
injection for reading player state, no event subscriptions to anything
happening in a live game session. `CasketSimulatorPlugin` only injects
`ClientToolbar` (to add the sidebar icon), `ItemManager` (to render item
sprites), and `ConfigManager` (to persist your simulated collection
locally). You could technically run "Open x1" while sitting at the
RuneLite login screen and it would work identically.

## How it works

- Pick a tier from the dropdown.
- "Open x1" simulates a single casket and logs what it gave you.
- "Open x100" batch-simulates 100 opens at once (useful for eyeballing
  long-run drop rates without clicking 100 times).
- The grid below fills in like a collection log as your simulated pulls
  hit each possible item; unhit items stay greyscale with a "?".
- "Reset tier" wipes the simulated collection and open counter for that
  tier only.

All state persists across RuneLite restarts via config storage, entirely
separate from anything server-side.

## What's fake vs. what's structurally real

The **mechanism** is real and reusable: `CasketOpener.java` does
weighted-random rolls against a main table plus independent rare "unique"
rolls, which is a reasonable general shape for how OSRS reward tables
work. What's **not** verified is the actual data:

- `ClueTier.java` has placeholder roll-count-per-casket numbers
  (`mainTableRolls`) for each tier.
- `src/main/resources/rewards/*.json` has a tiny seed list of 2-3 items
  per tier with made-up weights, just enough to make the simulator run
  and demonstrate the UI.

To make this actually reflect real odds, pull the real reward lists and
drop rates from the wiki's per-tier reward pages:

- oldschool.runescape.wiki/w/Clue_scrolls_(easy)/Rewards
- oldschool.runescape.wiki/w/Clue_scrolls_(medium)/Rewards
- oldschool.runescape.wiki/w/Clue_scrolls_(hard)/Rewards
- oldschool.runescape.wiki/w/Clue_scrolls_(elite)/Rewards
- oldschool.runescape.wiki/w/Clue_scrolls_(master)/Rewards

Those pages list each item with its rarity (e.g. "1/500"). For main-table
items, convert rarities to relative integer weights (rarer = smaller
weight, relative to the most common item). For items you want treated as
independent rare unique rolls (the `"unique": true` flag), the wiki's
stated rarity denominator can go directly into `"weight"` as-is, since
the simulator already treats that as a 1-in-weight independent roll.

Also correct `mainTableRolls` per tier in `ClueTier.java` once you've
confirmed the real per-tier roll count from those same pages.
