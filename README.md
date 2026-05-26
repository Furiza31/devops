# Calculator API

API REST Spring Boot qui execute des calculs simples et persiste chaque operation dans PostgreSQL.

## Fonctionnalites

- Operations supportees : `ADD`, `SUBTRACT`, `MULTIPLY`, `DIVIDE`
- Validation des payloads JSON
- Gestion d'erreur standardisee, dont division par zero
- Persistance PostgreSQL via Spring Data JPA
- Migrations de schema avec Flyway
- Tests unitaires et MVC avec H2
- Lancement complet avec Docker Compose

## Prerequis

- Java 21 pour un lancement local
- Docker et Docker Compose pour PostgreSQL ou le lancement complet

## Configuration

Les valeurs par defaut fonctionnent en local. Un fichier `.env.example` est fourni :

```env
DB_HOST=localhost
DB_PORT=5432
DB_NAME=calculator
DB_USERNAME=postgres
DB_PASSWORD=password
SERVER_PORT=8080
```

Pour personnaliser la configuration, creer un fichier `.env` a la racine du projet.

## Lancer avec Docker Compose

```bash
docker compose up --build
```

L'API est ensuite disponible sur `http://localhost:8080`.

Si le port `8080` est deja utilise :

```bash
SERVER_PORT=18080 docker compose up --build
```

Pour arreter les conteneurs :

```bash
docker compose down
```

Pour repartir d'une base vide :

```bash
docker compose down -v
```

## Lancer en local

Demarrer PostgreSQL :

```bash
docker compose up -d postgres
```

Puis lancer l'application :

```bash
./mvnw spring-boot:run
```

## Utilisation de l'API

Endpoint principal :

```http
POST /api/v1/calculator
Content-Type: application/json
```

Exemple :

```bash
curl -X POST http://localhost:8080/api/v1/calculator \
  -H 'Content-Type: application/json' \
  -d '{"leftTerm":10,"rightTerm":5,"type":"ADD"}'
```

Reponse :

```json
{
  "id": 1,
  "leftTerm": 10.0,
  "rightTerm": 5.0,
  "type": "ADD",
  "result": 15.0
}
```

Exemple d'erreur :

```bash
curl -X POST http://localhost:8080/api/v1/calculator \
  -H 'Content-Type: application/json' \
  -d '{"leftTerm":10,"rightTerm":0,"type":"DIVIDE"}'
```

Retour attendu : `400 Bad Request`.

## Tests et build

```bash
./mvnw test
./mvnw package
```

La CI GitHub Actions execute `./mvnw -B verify`.
