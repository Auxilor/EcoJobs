---
title: "Plugin Config"
sidebar_position: 5
---

The main settings for EcoJobs live in `config.yml`, found at `/plugins/EcoJobs/config.yml`. It controls job limits, leaderboards, the experience bar and every GUI. Edit the file and run `/ecojobs reload` to apply your changes.

## Default config.yml

```yaml
use-local-storage: false

leaderboard:
  # You can disable the top leaderboard if you don't want it.
  enabled: true

  # The leaderboard is refreshed by eco, on the schedule set by the
  # leaderboards: section of eco's own config.yml.

# Worlds that EcoJobs should be disabled in.
disabled-in-worlds: []

# XP only applies to jobs a player has actually joined. Granting XP for a job a player has
# not joined - through the give_job_xp effect or the API - does nothing and logs a warning;
# it does not silently unlock the job.
jobs:
  limit: 3 # The most jobs a player can have at once.
  # You can set custom limits with the ecojobs.limit.<number> permission.
  prevent-levelling-while-afk: true # If the player is AFK then don't give xp.
  reset-on-quit-relocks: false # If reset-on-quit puts a job that is not unlocked by default back to locked.

gui:

  # The title of the jobs menu.
  # Supports %page% and %max_page% placeholders.
  title: "Jobs &7(&f%page%&7/&f%max_page%&7)"

  mask:
    # The way the mask works is by having a list of materials
    # And then a pattern to use those materials.

    # The pattern is the rows in the GUI
    # Each line must be 9 long, and the number of lines sets the number of rows in the GUI (1 to 6)
    # A zero represents nothing
    # A 1 represents the first material
    # A 2 represents the second material
    # And so on, you can add up to 9.

    materials:
      - black_stained_glass_pane
    pattern:
      - "111101111"
      - "111111111"
      - "100000001"
      - "100000001"
      - "100000001"
      - "111101111"

  job-area:
    top-left:
      row: 3
      column: 2
    bottom-right:
      row: 5
      column: 8

  player-info:
    row: 1
    column: 5
    locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.

    # Set to false to hide the player info icon.
    enabled: true

    # The item to show, as an item lookup. %player% is the player viewing the menu.
    item: player_head head:%player%

    name: "&r%player%&f's Jobs:"

    no-jobs:
      - ""
      - "&cYou do not currently have a job active"
      - "&fPick one from the options below!"
      - ""
      - "&fYou can have up to &a%ecojobs_limit% &fjobs at once!"
      - ""

    has-jobs:
      - ""
      - "%jobs%"
      - ""
      - "&fJob slots in use: &a%ecojobs_in_jobs%&8/&a%ecojobs_limit%"

    job-line:
      - " %job% &fLvl. &a%level%"

  job-icon:
    name: "%job% &fLvl. &a%level%"
    lore:
      - "%description%"
      - "&f"
      - "&fJob Rewards:"
      - "%effects%"
      - ""
      - "&fProgress:"
      - "&8» &e%percentage_progress%%"
      - "&8» &e%current_xp%&8/&7%required_xp% &fXP"

    # %join_price% and %leave_price% are also available as placeholders.

    # The click that opens the leave menu on an active job: left, right, shift-left or shift-right.
    # The other plain click opens the level progression. Bedrock (Geyser) players cannot right-click in menus.
    # Change the hint in active-lore to match.
    leave-click: right

    active-lore:
      - ""
      - "&eClick to view Level Progression!"
      - "&eRight-click to leave this job!"

    too-many-jobs-lore:
      - ""
      - "&cYou have too many jobs already!"

    join-lore:
      - ""
      - "&eClick to join this job!"

    click:
      enabled: true
      sound: ui_button_click
      pitch: 1
      volume: 1
      category: MASTER

  prev-page:
    item:
      active: arrow
      inactive: gray_dye
    name:
      active: "&fPrevious Page"
      inactive: "&7Previous Page"
    location:
      row: 6
      column: 4
    locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.

  next-page:
    item:
      active: arrow
      inactive: gray_dye
    name:
      active: "&fNext Page"
      inactive: "&7Next Page"
    location:
      row: 6
      column: 6
    locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.

  page-change-sound:
    enabled: true
    sound: ui_button_click
    pitch: 1
    volume: 1
    category: MASTER

  close:
    enabled: true
    item: barrier
    name: "&cClose"
    location:
      row: 6
      column: 5
    locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.

  # Custom GUI slots. See here for a how-to: https://hub.auxilor.io/wiki/eco/pages#custom-gui-slots
  custom-slots: [ ]

level-gui:

  # The title of the job level menu.
  # Supports %job%, %page% and %max_page% placeholders.
  # Can be overridden per-job with the job's own 'title' option.
  title: "%job% &7(&f%page%&7/&f%max_page%&7)"

  mask:
    # The way the mask works is by having a list of materials
    # And then a pattern to use those materials.

    # The pattern is the rows in the GUI
    # Each line must be 9 long, and the number of lines sets the number of rows in the GUI (1 to 6)
    # A zero represents nothing
    # A 1 represents the first material
    # A 2 represents the second material
    # And so on, you can add up to 9.

    materials:
      - black_stained_glass_pane
    pattern:
      - "111111111"
      - "111111111"
      - "111111111"
      - "111111111"
      - "111111111"
      - "111111111"

  progression-slots:
    # To set the order of the pattern,
    # Use 1-9 and then a-z: a goes after 9.
    pattern:
      - "109ab0jkl"
      - "2080c0i0m"
      - "3070d0h0n"
      - "4560efg0o"
      - "00000000p"
      - "00000000q"

    # If the amount of the item should be the level.
    level-as-amount: true

    prev-page:
      item: arrow
      name: "&fPrevious Page"
      location:
        row: 6
        column: 4
      locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.

    next-page:
      item:
        active: arrow
        inactive: gray_dye
      name:
        active: "&fNext Page"
        inactive: "&7Next Page"
      location:
        row: 6
        column: 6
      locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.

    page-change-sound:
      enabled: true
      sound: ui_button_click
      pitch: 1
      volume: 1
      category: MASTER

    close:
      enabled: true
      item: barrier
      name: "&cClose"
      location:
        row: 6
        column: 5
      locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.

    unlocked:
      item: lime_stained_glass_pane
      name: "%job% &fLvl. &a%level%"
      lore:
        - "&f"
        - "&fRewards:"
        - "%rewards%"
        - "&f"
        - "&aUNLOCKED"
    in-progress:
      item: yellow_stained_glass_pane
      name: "%job% &fLvl. &a%level%"
      lore:
        - "&f"
        - "&fRewards:"
        - "%rewards%"
        - "&f"
        - "&fProgress:"
        - "&8» &e%percentage_progress%%"
        - "&8» &e%current_xp%&8/&7%required_xp% &fXP"
    locked:
      item: red_stained_glass_pane
      name: "%job% &fLvl. &a%level%"
      lore:
        - "&f"
        - "&fRewards:"
        - "%rewards%"

  # Custom GUI slots. See here for a how-to: https://hub.auxilor.io/wiki/eco/pages#custom-gui-slots
  custom-slots: [ ]

leave-gui:

  title: "Confirm Leaving %job%"

  mask:
    # The way the mask works is by having a list of materials
    # And then a pattern to use those materials.

    # The pattern is the rows in the GUI
    # Each line must be 9 long, and the number of lines sets the number of rows in the GUI (1 to 6)
    # A zero represents nothing
    # A 1 represents the first material
    # A 2 represents the second material
    # And so on, you can add up to 9.

    materials:
      - black_stained_glass_pane
    pattern:
      - "111111111"
      - "110111011"
      - "111111111"

  cancel:
    item: arrow
    name: "&eCancel"
    lore:
      - ""
      - "&fGo back to the Jobs menu"
    location:
      row: 2
      column: 3
    locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.

  confirm:
    item: player_head texture:eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNTRiZDlhNDViOTY4MWNlYTViMjhjNzBmNzVhNjk1NmIxZjU5NGZlYzg0MGI5NjA3Nzk4ZmIxZTcwNzc2NDQzMCJ9fX0=
    name: "&cLeave %job%"
    lore:
      - ""
      - "&cAre you sure?"
      - "%leave_lore%"
    location:
      row: 2
      column: 7
    locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.

  # Custom GUI slots. See here for a how-to: https://hub.auxilor.io/wiki/eco/pages#custom-gui-slots
  custom-slots: [ ]

# Show job progress and level on the vanilla experience bar.
# This is display only: real experience and levels are not changed.
exp-bar:
  # If the experience bar should be overridden.
  enabled: false
  # permanent: always show the job.
  # temporary: show the job for a short time after gaining job xp.
  mode: temporary
  # How long the job is shown for in temporary mode (in milliseconds).
  duration: 2500
  # The ID of the only job to show, leave empty to show the last job xp was gained in.
  # It only shows while the player has the job active.
  job: ""
  # The priority against experience bars from other plugins. The highest priority active bar is shown.
  priority: 40

level-up:
  message:
    enabled: true
    message:
      - "&f"
      - " &#964B00You levelled up %job%&#964B00 to &eLevel %level%&#964B00!"
      - "&f"
      - " &#964B00&lREWARDS:"
      - " %level_up_messages%"
      - "&f"
  sound:
    enabled: true
    sound: entity_player_levelup
    pitch: 1.3
    volume: 0.8
    category: PLAYER
```

## Showing jobs on the experience bar

Set `exp-bar.enabled: true` to show job progress and level on the vanilla experience bar. The bar shows the job the player last gained XP in, while they still have that job. Set `job` to a job ID, such as `miner`, to show only that job.

| Mode | What it does |
|---|---|
| `permanent` | Always shows the job. Players see their real experience while they do not have the job. If `job` is empty, they also see it until they gain job XP for the first time. |
| `temporary` | Shows the job for `duration` after each job XP gain, then goes back to real experience. |

This is display only, so real experience and levels never change. Players see their real level while an enchanting table or anvil is open, because those menus use it for costs.

If EcoSkills or EcoPets also use the experience bar, the one with the highest `priority` shows. A permanent bar hides every bar with a lower priority, so give a temporary bar the higher number.

:::warning
While the job shows, it also hides experience bar values sent by other plugins, such as countdowns.
:::

<hr/>

## Where to go next

- **Make a job:** [How to make a Job](how-to-make-a-custom-job).
- **Permissions:** the limit and multiplier permissions are in [Commands and Permissions](commands-and-permissions).
