---
title: "PlaceholderAPI"
sidebar_position: 3
---

These are the EcoJobs placeholders you can use anywhere PlaceholderAPI is supported. Swap `<id>` for a job ID, `<category>` for a job category ID, and `<N>` for any position.

| Placeholder                                        | Description                                            |
|----------------------------------------------------|--------------------------------------------------------|
| `%ecojobs_<id>%`                                   | Get the level that a player has for any given job. `%ecojobs_<id>_level%` works too |
| `%ecojobs_<id>_name%`                              | Get the formatted name (icon and color) of any job     |
| `%ecojobs_<id>_active%`                            | Get if a player has the job active (true / false)      |
| `%ecojobs_<id>_percentage_progress%`               | Shows the percentage progress until the next job level |
| `%ecojobs_<id>_current_xp%`                        | Shows the current job XP                               |
| `%ecojobs_<id>_required_xp%`                       | Shows the job XP required for the next job             |
| `%ecojobs_<id>_total_players%`                     | Shows the total amount of players with this job active |
| `%ecojobs_total_job_level%`                        | Shows the level of all jobs combined                   |
| `%ecojobs_limit%`                                  | Shows the max amount of jobs with no category a player can join at once |
| `%ecojobs_in_jobs%`                                | Shows the amount of jobs with no category a player is currently in |
| `%ecojobs_limit_<category>%`                       | Shows the max amount of jobs in a category a player can join at once |
| `%ecojobs_in_jobs_<category>%`                     | Shows the amount of jobs in a category a player is currently in |
| `%ecojobs_top_<id>_<N>_<name/level/amount>%` | The player at position N for a job, and their level |

## Leaderboard placeholders

These only exist while `leaderboard.enabled` is on in [Plugin Config](plugin-config).

| Placeholder | Description |
| --- | --- |
| `%ecojobs_<id>_leaderboard_rank%` | The player's exact position for a job |
| `%ecojobs_<id>_leaderboard_rank_display%` | The player's standing for a job, as `#3` or a top percentage, set in eco's `leaderboards:` config |
| `%ecojobs_<id>_leaderboard_tracked%` | How many players are ranked for a job |
| `%ecojobs_<id>_leaderboard_top_<N>_name%` / `_value%` | The name and level at position N for a job |

<hr/>

## Where to go next

- **Make a job:** [How to make a Job](how-to-make-a-custom-job) covers the placeholders used inside job configs.
- **Commands:** [Commands and Permissions](commands-and-permissions).
