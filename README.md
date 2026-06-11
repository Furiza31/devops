# Projet DevOps S8 - Calculator API

Ce repository contient une application Spring Boot et les briques DevOps permettant de la deployer sur une infrastructure multi-machines.

L'objectif du projet est de regrouper les notions vues en TP : application conteneurisee, infrastructure as code, configuration Ansible, tests Molecule, gestion des secrets et strategie de backup.

## Application

L'application est une API REST de calculatrice. Elle execute des operations simples et persiste chaque operation dans PostgreSQL.

Fonctionnalites principales :

- operations supportees : `ADD`, `SUBTRACT`, `MULTIPLY`, `DIVIDE`
- validation des payloads JSON
- gestion d'erreur standardisee, notamment la division par zero
- persistence PostgreSQL avec Spring Data JPA
- migrations de schema avec Flyway
- tests unitaires et MVC avec H2
- lancement local avec Docker Compose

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

## Architecture cible

L'architecture visee par le projet est la suivante :

```text
Internet
   |
   v
[ Load Balancer nginx / HTTPS ]
   |
   +---------------------+
   |                     |
   v                     v
[ VM App 1 ]         [ VM App 2 ]
   |                     |
   +----------+----------+
              |
              v
      [ VM PostgreSQL ]
              |
              v
      [ Bucket S3 backups ]
```

Principes retenus :

- le load balancer est le seul point d'entree public
- les VMs applicatives executent le conteneur Docker de l'API
- la base PostgreSQL est sur une machine dediee et non exposee publiquement
- les backups PostgreSQL sont compresses et envoyes vers un bucket S3
- les secrets sont geres avec Ansible Vault et des fichiers exclus de Git

## Structure du repository

```text
.
|-- src/                    # Code source Spring Boot
|-- Dockerfile              # Image Docker de l'application
|-- docker-compose.yml      # Lancement local app + PostgreSQL
|-- ansible/                # Configuration et deploiement Ansible
|-- .github/workflows/      # CI applicative
`-- README.md
```

La partie Ansible est documentee dans [ansible/README.md](ansible/README.md).

La partie Terraform est disponible dans [terraform/](terraform/). Elle provisionne les VMs AWS, le load balancer logiciel, les regles reseau, le bucket S3 et genere l'inventaire Ansible utilise pour le deploiement.

## Prerequis

Pour l'application :

- Java 21
- Docker et Docker Compose

Pour la partie Ansible :

- Python 3
- Ansible
- Molecule
- Vagrant + VirtualBox, ou un autre driver Molecule equivalent

## Configuration locale

Les valeurs par defaut fonctionnent en local. Un fichier `.env.example` est fourni :

```env
DB_HOST=localhost
DB_PORT=5432
DB_NAME=calculator
DB_USERNAME=postgres
DB_PASSWORD=password
SERVER_PORT=8080
```

Pour personnaliser la configuration, creer un fichier `.env` a la racine du projet. Ce fichier ne doit pas etre commit.

## Lancer l'application en local

Avec Docker Compose :

```bash
docker compose up --build
```

L'API est ensuite disponible sur :

```text
http://localhost:8080
```

Si le port `8080` est deja utilise :

```bash
SERVER_PORT=18080 docker compose up --build
```

Arreter les conteneurs :

```bash
docker compose down
```

Supprimer aussi le volume PostgreSQL :

```bash
docker compose down -v
```

## Tests applicatifs

```bash
./mvnw test
./mvnw package
```

La CI GitHub Actions execute :

```bash
./mvnw -B verify
```

## Deploiement Ansible

La partie Ansible contient :

- les inventaires `dev`, `staging` et `production`
- les roles `common`, `database`, `app`, `load_balancer`, `backup` et `restore`
- les scenarios Molecule par role principal
- les fichiers Vault exemples pour chaque environnement
- les commandes de deploiement et de tests

Voir [ansible/README.md](ansible/README.md).

## Infrastructure Terraform AWS

La partie Terraform cree :

- une VM load balancer nginx exposee en HTTP/HTTPS
- deux VMs applicatives minimum
- une VM PostgreSQL dediee
- un bucket S3 chiffre et versionne pour les backups
- un registry ECR prive pour stocker l'image Docker de l'application
- les security groups adaptes a chaque role
- un role IAM permettant a la VM database d'envoyer les backups vers S3
- un inventaire Ansible genere automatiquement dans `terraform/generated/ansible`

Le registry ECR est cree dans le compte AWS de la personne qui lance Terraform. L'image Docker n'est donc pas dependante d'un registry personnel : chaque correcteur peut reconstruire l'image localement, la pousser dans son propre ECR, puis lancer Ansible.

Voir [terraform/README.md](terraform/README.md).

## Captures utiles pour le rendu

Si un rapport ou une presentation est demande, les captures les plus pertinentes sont :

- schema d'architecture cible
- `docker compose up --build` avec l'API lancee localement
- appel `curl` sur `/api/v1/calculator`
- workflow CI GitHub vert
- `ansible-inventory --list` montrant les groupes `load_balancer`, `app` et `database`
- `molecule test` reussi sur les roles Ansible
- plus tard, `terraform plan` ou `terraform apply` reussi

## Securite

Ne jamais commiter :

- `.env`
- `ansible/.vault_pass`
- les fichiers `vault.yml`
- les `.tfstate`
- les `.tfvars`
- les tokens cloud ou credentials AWS
