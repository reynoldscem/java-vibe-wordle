# java-vibe-wordle

A small experiment in how it feels to "vibe code" with modern Java — built start to
finish through conversation with an AI assistant.

The headline piece is a **backend-authoritative Wordle**: a Spring Boot web app where
**all game logic lives on the server**. The browser is a dumb terminal that submits
guesses and renders whatever the server scores — the answer is never sent to the
client until the game is over, so you can't cheat by reading the page source or the
network traffic.

## Contents

```
.
├── Dockerfile          # dev box: JDK 25 (LTS) + Maven + JBang
├── Wordle.java         # a single-file JBang warm-up (terminal Wordle)
└── wordle-web/         # the Spring Boot web app
    ├── pom.xml
    └── src/main/
        ├── java/com/example/wordle/   # controller, service, model
        └── resources/
            ├── static/                # vanilla HTML/CSS/JS frontend
            └── valid-words.txt        # accepted-guess dictionary
```

## How it works

- `POST /api/game` mints a game with a random secret and returns a short-lived
  token (a UUID, 30-minute TTL). **No answer in the response.**
- `POST /api/game/{token}/guess` with `{"guess":"crane"}` is scored on the server and
  returns the colored row. Invalid words are rejected **without** consuming a turn.
  The `answer` field is populated **only once the game is over**.
- Two word pools, as in real Wordle: a curated common-word list for **answers**, and a
  broad dictionary (`valid-words.txt`) for **accepted guesses**.

REST + a session token is used rather than WebSockets because Wordle is strictly
turn-based request/response — a persistent socket would add moving parts for no gain.

## Running it

**With Docker (no local JDK needed):**

```bash
docker build -t java-vibe .
docker run -d --name java-vibe -p 8080:8080 -v "$PWD":/work java-vibe sleep infinity
docker exec -w /work/wordle-web java-vibe mvn -q clean package -DskipTests
docker exec -d java-vibe sh -c 'cd /work/wordle-web && java -jar target/wordle-web-*.jar'
# open http://localhost:8080
```

**Locally (requires JDK 21+ and Maven):**

```bash
cd wordle-web
mvn spring-boot:run
# open http://localhost:8080
```

**The JBang warm-up** (requires [JBang](https://www.jbang.dev/)):

```bash
jbang Wordle.java            # random word, play in the terminal
```

## Stack

- Java 21 language level, runs on JDK 25
- Spring Boot 3.3 (embedded Tomcat)
- No frontend framework — plain HTML/CSS/JS
