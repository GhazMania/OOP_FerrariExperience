# Ferrari Experience – Backend

Spring Boot 3 backend for the Ferrari Experience game. It is a **separate module** next to
`Frontend_FerrariExperience`; no frontend file is touched.

It takes over three things that are currently hard-coded in the frontend:

| Frontend (hard-coded)                       | Backend                              |
|---------------------------------------------|--------------------------------------|
| `LeaderboardShow.createLeaderboard()`       | persistent leaderboard (H2 file DB)  |
| `GrandPrix.resultCalculator()` points table | `GET /api/points`                    |
| `MainGame.upgradePlayerSpeed()` rules       | `POST /api/upgrades/speed`           |

## Run

Requires JDK 17+. No database to install – H2 creates `./data/ferrari.mv.db` by itself.

```
./gradlew bootRun        # Windows: gradlew.bat bootRun
./gradlew test           # unit tests
```

Server: http://localhost:8080

## Endpoints

| Method | Path                       | Purpose |
|--------|----------------------------|---------|
| GET    | `/api/leaderboard?limit=10`| Top scores (limit 1–50, default 10) |
| POST   | `/api/leaderboard`         | Submit a finished run, returns the rank |
| GET    | `/api/points`              | Full F1 points table (positions 1–10) |
| GET    | `/api/points/{position}`   | Points for one finishing position |
| POST   | `/api/upgrades/speed`      | Validate/apply a speed upgrade |
| GET    | `/api/config`              | Game constants (speeds, costs, races, grid size, max score) |

```
curl localhost:8080/api/leaderboard
curl -X POST localhost:8080/api/leaderboard -H "Content-Type: application/json" \
     -d '{"playerName":"Charles Leclerc - Ferrari","score":72}'
# -> {"rank":1,"playerName":"Charles Leclerc - Ferrari","score":72}

curl -X POST localhost:8080/api/upgrades/speed -H "Content-Type: application/json" \
     -d '{"currentSpeed":60,"currency":100}'
# -> {"success":true,"speed":70.0,"currency":92,"message":"Upgrade successful"}
```

Bad input returns HTTP 400 with `{"error": "..."}`. A refused upgrade (too few coins / max speed)
is a normal `200` with `"success": false`.

## Rules (all in `config/GameRules.java`)

Start speed 60, max 100, +10 per upgrade, 8 coins each, 5 races, 10-car grid.
Submitted scores are limited to 0–125 (5 wins × 25 points), which rejects impossible scores.
The leaderboard is seeded with the four rivals from the old hard-coded list.

## Layout

```
config/       GameRules, GameConfig
scoring/      PointsTable
leaderboard/  entity, repository, service, controller, seeder, DTOs
upgrade/      UpgradeService + DTOs
web/          GameController, ApiExceptionHandler
```
