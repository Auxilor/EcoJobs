---
title: How to make a Job
sidebar_position: 1
---

A **job** is something players join and level up by doing a task, like mining or farming. Each job has its own **XP curve**, the **effects** it gives while a player has it, and optional prices and effects for joining and leaving. This page covers making one from scratch.

## Quick start

1. Open the `/jobs/` folder and copy `_example.yml` to a new file, e.g. `miner.yml`. The file name is the job's ID.
2. Set the `name`, `description` and `icon`.
3. Set an XP curve with `xp-formula` or `level-xp-requirements`.
4. Add `xp-gain-methods` so players earn XP, and `effects` for what the job does.
5. Run `/ecojobs reload`, then `/jobs` to join the job and check it levels up.

:::tip
`_example.yml` is included as a reference and is **never loaded**, so copy or rename it to make a real job. You can also organise jobs into subfolders inside `jobs/`, and they'll still load.
:::

## Naming and IDs

The file name without `.yml` is the job's ID. This is what you use in commands, effects and placeholders.

:::warning ID rules
IDs may only contain lowercase letters, numbers, and underscores (a-z, 0-9, _). No spaces, capitals, or hyphens, or the job will not load.
:::

## The structure of a job

| Part | What it controls |
| --- | --- |
| **Job info** | The name, description, icon, category and unlock rules |
| **Joining and leaving** | Prices, lore and effects for joining and leaving |
| **Progression** | The XP curve and how players earn XP |
| **Descriptions** | Custom placeholders and the text shown for each level |
| **Level up** | Messages and effects when the job levels up |
| **Effects** | What the job does while a player has it |

```yaml
# === Job info: what it is and who has it ===
name: "&6Miner" # The display name of the job.
description: "&8&oLevel up by mining blocks" # The description of the job.
title: "&6&lMiner Job Progression" # Optional. The level GUI title for this job. Defaults to level-gui.title in config.yml.
icon: player_head texture:"eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvODU3MDVjZjg2NGRmMmMxODJlMzJjNDg2YjcxNDdjYmY3ODJhMGFhM2RmOGE2ZDYxNDUzOTM5MGJmODRmYjE1ZCJ9fX0=" # The icon in GUIs.
category: classes # Optional. The category this job belongs to. Leave it out to keep it in /jobs.
unlocked-by-default: true # Whether the job is unlocked by default.
reset-on-quit: false # Whether job progress is reset when leaving the job.

# === Joining and leaving: prices, lore and effects ===
join-price: # The price to join. Set the value to 0 for free.
  value: 0
  type: coins
  display: "&a$%value%"
join-lore: [ ] # Lore shown when clicking the job icon to join it, as %join_lore%.
join-effects: # Effects run when the player joins the job.
  - id: broadcast
    args:
      message: "&8» &a%player% &8joined the &6Miner &8job!"
leave-price: # The price to leave. Set the value to 0 for free.
  value: 20000
  type: coins
  display: "&a$%value%"
leave-lore: # Lore shown on the confirm leave button, as %leave_lore%.
  - " &8» This will cost %leave_price%"
leave-effects: # Effects run when the player leaves the job.
  - id: send_message
    args:
      message: "&8» &8You left the &6Miner &8job!"

# === Progression: the XP curve and XP gain ===
level-xp-requirements: # The XP to reach each level, from level 1. The length of the list is the max level.
  - 50
  - 125
  - 200
  - 300
  - 500
xp-gain-methods: # What gives XP.
  - trigger: mine_block
    multiplier: 0.5 # The trigger's value is multiplied by this. Use value instead to give a fixed amount.
    conditions: [ ]
    filters:
      items:
        - "*wooden_pickaxe"
        - "*diamond_pickaxe"

# === Descriptions: custom placeholders and per-level text ===
level-placeholders: # Custom placeholders. The value is a math expression using %level%.
  - id: "money"
    value: "%level% * 0.4"
  - id: "blocks"
    value: "ceil(10 - %level% / 10)"
effects-description: # The text shown for %effects%, by minimum level.
  1:
    - "&8» &8Earn &a$%money%&8 for each &a%blocks%&8 blocks mined"
rewards-description: # The text shown for %rewards%, by minimum level.
  1:
    - "&8» &8Earn &a$%money%&8 for each &a%blocks%&8 blocks mined"

# === Level up: messages and effects ===
level-up-messages: # The message sent on level up, by minimum level.
  1:
    - "&8» &8Earn &a$%money%&8 for each &a%blocks%&8 blocks mined"
level-up-effects: # Effects run when the job levels up.
  - id: give_item
    args:
      items:
        - diamond
      every: 5 # Gives the reward every 5 levels.

# === Effects: what the job does ===
effects:
  - id: give_money
    args:
      every: "ceil(10 - %level% / 10)"
      amount: "0.4 * %level%"
    filters:
      items:
        - "*wooden_pickaxe"
        - "*diamond_pickaxe"
    triggers:
      - mine_block
conditions: [ ] # The conditions required for the effects to activate.
```

### Job info

```yaml
name: "&6Miner"
description: "&8&oLevel up by mining blocks"
title: "&6&lMiner Job Progression"
icon: player_head texture:"..."
category: classes
unlocked-by-default: true
reset-on-quit: false
```

`icon` uses the [Item Lookup System](https://hub.auxilor.io/wiki/eco/the-item-lookup-system-the-item-lookup-system). A job with a `category` shows in that category's GUI and counts towards its limit instead of `jobs.limit`, see [How to make a Job Category](how-to-make-a-job-category).

With `reset-on-quit: true`, leaving the job resets its progress. Set `jobs.reset-on-quit-relocks: true` in [Plugin Config](plugin-config) to also lock a job that is not unlocked by default again.

XP only counts for jobs the player has joined. XP given for any other job, by the `give_job_xp` effect or another plugin, does nothing and logs a warning; it does not unlock the job.

### Joining and leaving

```yaml
join-price:
  value: 0
  type: coins
  display: "&a$%value%"
leave-price: 20000
```

`join-price` and `leave-price` use the [Price Lookup System](https://hub.auxilor.io/wiki/eco/the-price-lookup-system). A plain number, such as `leave-price: 20000`, is an amount of money.

`join-effects` and `leave-effects` run once when the player joins or leaves. `join-lore` and `leave-lore` are shown in the GUI as `%join_lore%` and `%leave_lore%`.

### Progression

There are two ways to set the XP curve. A formula gives as many levels as you want:

```yaml
xp-formula: (2 ^ %level%) * 25 # The XP for each level, where %level% is the level.
max-level: 100 # Optional. The max level. Leave it out for no max level.
```

Or a list sets the XP for each level, and the length of the list is the max level:

```yaml
level-xp-requirements:
  - 50 # XP to reach level 1.
  - 125 # XP to reach level 2.
  - 200
```

`xp-formula` uses [Math](https://hub.auxilor.io/wiki/eco/math) expressions.

`xp-gain-methods` take a `trigger`, a `multiplier` or a `value`, and optional `conditions`, `filters` and `args`. `multiplier` multiplies the trigger's own value, and `value` gives a fixed amount. Use one or the other: an entry with both does not load. `args` takes effect arguments such as `chance` or `every`.

### Descriptions

`level-placeholders` add custom placeholders for the descriptions and messages. Don't add `%` to the IDs: `money` is used as `%money%`. The value is a math expression and can use `%level%`.

`effects-description` and `rewards-description` set the text shown for `%effects%` and `%rewards%`. The number is the minimum level for that text, and a higher number overrides it from that level up.

### Level up

`level-up-messages` work like the descriptions, by minimum level. `level-up-effects` run when the job levels up. Use `every` to run a reward every few levels, or `require` to limit it, e.g. `require: "%level% >= 20"`.

The chain runs once per level gained, so an XP grant large enough to cross several levels runs it once for each level rather than once for the whole grant. These placeholders resolve inside it:

| Placeholder | Resolves to |
| --- | --- |
| `%level%` | The level just reached. |
| `%level_numeral%` | The level just reached, as a Roman numeral. |
| `%previous_level%` | The level before this one, i.e. `%level%` minus 1. |
| `%previous_level_numeral%` | The previous level, as a Roman numeral. |

To react to a job level-up from an effect somewhere else, use the `level_up_job` trigger instead.

### Effects

`effects` and `conditions` are the core of the job: they run while the player has it.

:::danger Effects are their own system
Effects, conditions, filters, mutators and triggers are configured by the shared libreforge system:

- [Configuring an Effect](https://hub.auxilor.io/wiki/libreforge/configuring-an-effect)
- [Configuring an Effect Chain](https://hub.auxilor.io/wiki/libreforge/configuring-a-chain)
:::

## Internal placeholders

| Placeholder | Value |
| --- | --- |
| `%level%` | The player's job level. Useful for creating scaling effects |
| `%level_numeral%` | The player's job level shown in Roman numerals |
| `%level_x%` | The player's job level, +/- a value, e.g. `%level_-1%` is the current level minus 1 |
| `%level_x_numeral%` | The player's job level, +/- a value, shown as numerals |
| `%<id>%` | Each of the job's `level-placeholders` |

These also work in the job GUI lore in `config.yml`:

| Placeholder | Value |
| --- | --- |
| `%job%` | The job's name |
| `%description%` | The job's description |
| `%current_xp%` | The player's XP in the job |
| `%required_xp%` | The XP needed for the next level |
| `%percentage_progress%` | The player's progress to the next level |
| `%rank%` | The player's leaderboard position for the job |
| `%join_price%` / `%leave_price%` | The price to join or leave |
| `%join_lore%` / `%leave_lore%` | The job's `join-lore` or `leave-lore` |
| `%effects%` / `%rewards%` | The job's `effects-description` or `rewards-description` |
| `%level_up_messages%` | The job's `level-up-messages` |

:::tip Troubleshooting
- **Job won't load?** Check the file name is lowercase letters, numbers, and underscores only, then run `/ecojobs reload`.
- **Job has no levels?** Set `xp-formula` or `level-xp-requirements`. A list under any other key is ignored.
- **No XP when working?** Check the player has joined the job, and that the `xp-gain-methods` trigger and filters match what they are doing.
:::

<hr/>

## Where to go next

- **Group jobs:** [How to make a Job Category](how-to-make-a-job-category) puts jobs in their own GUI with their own limit.
- **Commands:** [Commands and Permissions](commands-and-permissions).
- **Defaults:** the shipped jobs live [here](https://github.com/Auxilor/EcoJobs/tree/master/eco-core/core-plugin/src/main/resources/jobs).
