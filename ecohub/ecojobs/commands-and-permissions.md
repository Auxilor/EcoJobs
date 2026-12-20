---
title: "Commands and Permissions"
sidebar_position: 4
---

Every EcoJobs command and the permission that gates it, plus the extra permissions for job limits and XP multipliers.

| Command                                   | Description                                          | Permission               |
|-------------------------------------------|------------------------------------------------------|--------------------------|
| `/ecojobs`                                | The base command                                     | `ecojobs.command.ecojobs` (everyone) |
| `/ecojobs reload`                         | Reloads the plugin                                   | `ecojobs.command.reload` |
| `/ecojobs unlock <player> <job>`          | Unlocks a job for a player                           | `ecojobs.command.unlock` |
| `/ecojobs reset <player/all> <job/all>`   | Reset the job for a player                           | `ecojobs.command.reset`  |
| `/ecojobs givexp <player> <job> <amount>` | Give job xp for a player                             | `ecojobs.command.givexp` |
| `/jobs` (alias `/job`)                    | Opens the jobs GUI                                   | `ecojobs.command.jobs` (everyone) |
| `/jobs <job>`                             | Opens the level GUI of a job you have                | `ecojobs.command.jobs` (everyone) |
| `/jobs top <job> [page]`                  | Shows a job's leaderboard, while `leaderboard.enabled` is on | `ecojobs.command.top` |
| `/jobs join <job>`                        | Joins a job                                          | `ecojobs.command.join`   |
| `/jobs leave <job>`                       | Leaves a job                                         | `ecojobs.command.leave`  |
| `/<category command>`                     | Opens a job category's GUI                           | `ecojobs.command.jobs`   |

### Additional Permissions

| Permission                         | Description                                                                                         |
|------------------------------------|-----------------------------------------------------------------------------------------------------|
| `ecojobs.*`                        | Every EcoJobs permission (operators by default)                                                     |
| `ecojobs.command.*`                | Every EcoJobs command (operators by default)                                                        |
| `ecojobs.limit.<limit>`            | Limit the amount of jobs with no category a player can join at once                                 |
| `ecojobs.limit.<category>.<limit>` | Limit the amount of jobs in a category a player can join at once                                    |
| `ecojobs.xpmultiplier.<%increase>` | Multiply job XP gain. The math is `1 + (<%increase> / 100)`. Example: `200` = 3x XP, `50` = 1.5x XP |
| `ecojobs.xpmultiplier.50percent`   | Gives 50% more job XP (1.5x multiplier)                                                             |
| `ecojobs.xpmultiplier.double`      | Gives double job XP (2x multiplier)                                                                 |
| `ecojobs.xpmultiplier.triple`      | Gives triple job XP (3x multiplier)                                                                 |
| `ecojobs.xpmultiplier.quadruple`   | Gives quadruple job XP (4x multiplier)                                                              |

<hr/>

## Where to go next

- **Make a job:** [How to make a Job](how-to-make-a-custom-job).
- **Placeholders:** [PlaceholderAPI](placeholderapi).
