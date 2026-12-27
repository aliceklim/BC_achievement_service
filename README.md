# Achievement service

Gives users badges, for example "Storyteller" for 10 published posts.

* Other services send totals to the Kafka topic `activity-totals` (see `ActivityTotalEvent`).
* It tells `notification_service` about each new badge.
* All badges and their goals are in `Badge`. To add one, add a line there.
* A badge stays, even when the total goes down again.
* Everyone who is logged in can see earned badges. Progress is only visible to the user it is about.

| Address | What it does |
|---|---|
| `GET /api/v1/achievements/users/{userId}` | The badges a user has earned |
| `GET /api/v1/achievements/mine` | All badges with your own progress |

## Start it

PostgreSQL, Kafka and Keycloak must be running. The service uses port 8085.

```shell
./gradlew bootJar
java -jar build/libs/service.jar
```
