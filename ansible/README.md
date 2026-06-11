# Deploiement Ansible

Ce dossier contient la configuration Ansible du projet DevOps.

Ansible configure les machines provisionnees par Terraform :

- un load balancer nginx avec terminaison HTTPS
- deux VMs applicatives executant l'API Calculator en conteneur Docker
- une VM PostgreSQL dediee
- un mecanisme de backup PostgreSQL vers un bucket S3
- un script de restauration depuis le dernier backup S3

## Structure

```text
ansible/
|-- ansible.cfg
|-- requirements.txt
|-- requirements.yml
|-- inventories/
|   |-- dev/
|   |-- staging/
|   `-- production/
|-- playbooks/
|   |-- site.yml
|   `-- restore.yml
`-- roles/
    |-- app/
    |-- backup/
    |-- common/
    |-- database/
    |-- load_balancer/
    `-- restore/
```

## Installation locale

Depuis le dossier `ansible/` :

```bash
python3 -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
ansible-galaxy collection install -r requirements.yml -p .ansible/collections
```

Verifier l'installation :

```bash
ansible --version
molecule --version
ansible-galaxy collection list
```

## Note WSL / Windows

Si le projet est lance depuis WSL dans un dossier Windows (`/mnt/c/...`), Ansible peut ignorer `ansible.cfg` car le dossier est considere comme `world writable`.

Dans ce cas, exporter explicitement la configuration :

```bash
export ANSIBLE_CONFIG="$PWD/ansible.cfg"
```

Le fichier `.vault_pass` place dans `/mnt/c/...` peut aussi etre vu comme executable par Ansible. Pour eviter ce probleme, utiliser un fichier de mot de passe Vault dans le home WSL :

```bash
printf 'votre-mot-de-passe-vault\n' > ~/.devops_project_vault_pass
chmod 600 ~/.devops_project_vault_pass
export ANSIBLE_VAULT_PASSWORD_FILE="$HOME/.devops_project_vault_pass"
```

Ces deux variables sont a remettre a chaque nouvelle session WSL avant d'executer `ansible-inventory`, `ansible-playbook`, `ansible-lint` ou `molecule`.

## Gestion du Vault

Ansible Vault sert a chiffrer les secrets du projet :

- mot de passe PostgreSQL
- access key S3
- secret key S3

Le fichier `.vault_pass` contient le mot de passe qui permet de dechiffrer les fichiers Vault. Il doit etre un fichier texte simple, pas un script bash.

Exemple :

```bash
printf 'mon-mot-de-passe-vault\n' > .vault_pass
chmod 600 .vault_pass
```

Ce fichier est ignore par Git et ne doit jamais etre commit.

Les secrets sont stockes dans un fichier Vault par environnement :

```text
inventories/dev/group_vars/all/vault.yml
inventories/staging/group_vars/all/vault.yml
inventories/production/group_vars/all/vault.yml
```

Ces fichiers sont aussi ignores par Git. Les fichiers `.example` montrent les variables attendues.

Creer le Vault de dev :

```bash
cp inventories/dev/group_vars/all/vault.yml.example inventories/dev/group_vars/all/vault.yml
ansible-vault encrypt inventories/dev/group_vars/all/vault.yml
```

Quand Ansible demande le mot de passe, il faut mettre la meme valeur que celle contenue dans `.vault_pass`.

Si l'infrastructure est creee avec le Terraform du projet, la VM database dispose deja d'un role IAM autorisant l'ecriture dans le bucket S3. Dans ce cas, les variables Vault `vault_backup_aws_access_key_id` et `vault_backup_aws_secret_access_key` peuvent rester vides. AWS CLI utilisera automatiquement le role IAM de l'instance.

Voir le contenu dechiffre :

```bash
ansible-vault view inventories/dev/group_vars/all/vault.yml
```

Modifier le contenu :

```bash
ansible-vault edit inventories/dev/group_vars/all/vault.yml
```

Changer le mot de passe Vault :

```bash
printf 'ancien-mot-de-passe\n' > .vault_pass.old
printf 'nouveau-mot-de-passe\n' > .vault_pass
chmod 600 .vault_pass.old .vault_pass
ansible-vault rekey \
  --vault-password-file .vault_pass.old \
  --new-vault-password-file .vault_pass \
  inventories/dev/group_vars/all/vault.yml
rm .vault_pass.old
```

Si plusieurs environnements ont deja un `vault.yml`, il faut faire le `rekey` pour chaque fichier Vault.

## Variables par environnement

Chaque environnement definit ses variables dans son propre fichier :

```text
inventories/<env>/group_vars/all/vars.yml
```

Les variables sensibles pointent vers le fichier Vault du meme environnement :

```yaml
database_password: "{{ vault_database_password }}"
backup_aws_access_key_id: "{{ vault_backup_aws_access_key_id }}"
backup_aws_secret_access_key: "{{ vault_backup_aws_secret_access_key }}"
```

Cela evite de definir une variable uniquement dans `dev` et de la reutiliser implicitement dans `staging` ou `production`.

Verifier un inventaire :

```bash
ansible-inventory -i inventories/dev/hosts.ini --list
ansible-inventory -i inventories/staging/hosts.ini --list
ansible-inventory -i inventories/production/hosts.ini --list
```

## Playbooks

Deploiement complet :

```bash
ansible-playbook -i inventories/staging/hosts.ini playbooks/site.yml
ansible-playbook -i inventories/production/hosts.ini playbooks/site.yml
```

Restauration :

```bash
ansible-playbook -i inventories/staging/hosts.ini playbooks/restore.yml
```

## Tags

Le playbook principal est tague pour pouvoir lancer seulement une partie du deploiement.

```bash
ansible-playbook -i inventories/staging/hosts.ini playbooks/site.yml --tags common
ansible-playbook -i inventories/staging/hosts.ini playbooks/site.yml --tags database
ansible-playbook -i inventories/staging/hosts.ini playbooks/site.yml --tags app
ansible-playbook -i inventories/staging/hosts.ini playbooks/site.yml --tags load_balancer
ansible-playbook -i inventories/staging/hosts.ini playbooks/site.yml --tags backup
```

## Roles

`common`
: Installe les paquets communs et evite les conflits avec les mises a jour apt automatiques.

`database`
: Installe PostgreSQL, configure l'ecoute reseau, restreint les acces via `pg_hba.conf`, cree l'utilisateur et la base applicative.

`app`
: Installe Docker, s'authentifie a ECR si l'inventaire Terraform fournit un registry, puis lance le conteneur de l'API Calculator avec les variables de connexion PostgreSQL.

`load_balancer`
: Installe nginx, configure les backends applicatifs, redirige HTTP vers HTTPS et termine TLS.

`backup`
: Installe cron, `postgresql-client` et AWS CLI dans un virtualenv systeme dedie, cree un script de dump PostgreSQL compresse et l'envoie vers S3.

`restore`
: Installe un script permettant de recuperer le dernier dump S3 et de le restaurer dans PostgreSQL.

## Strategie de backup

La VM PostgreSQL execute le script suivant via cron :

```text
/usr/local/bin/calculator-backup.sh
```

Le script :

- cree un dump PostgreSQL avec `pg_dump`
- compresse le dump en `.sql.gz`
- l'envoie vers `s3://<bucket>/<prefix>/` avec AWS CLI installe dans `/opt/awscli`
- supprime les vieux dumps locaux selon la retention configuree

Retentions par environnement :

- `dev` : 7 jours
- `staging` : 14 jours
- `production` : 30 jours

Le bucket S3 doit etre cree par Terraform. Ansible configure uniquement la machine pour envoyer les backups vers ce bucket.

## Tests Molecule

Chaque role principal dispose d'un scenario Molecule :

```bash
cd roles/database
molecule test

cd ../app
molecule test

cd ../load_balancer
molecule test

cd ../backup
molecule test
```

Sous WSL avec un projet stocke dans `/mnt/c`, les scenarios Molecule fixent explicitement :

- le chemin des roles Ansible, pour permettre a un role teste de charger le role commun `common`
- la racine pytest, pour eviter que Testinfra remonte jusqu'a `/mnt/c` et scanne des fichiers Windows proteges
- le chemin du module `vagrant` fourni par `molecule-vagrant`

Si un fichier `molecule.yml` est modifie, nettoyer l'etat Molecule avant de relancer le test :

```bash
molecule reset
molecule test
```

Le scenario `backup` telecharge AWS CLI via `pip` dans la VM Molecule. Il a donc besoin d'un acces Internet pendant le test.

Les tests verifient au minimum :

- service PostgreSQL actif et port `5432` ouvert
- conteneur applicatif demarre et port applicatif ouvert
- nginx actif et HTTPS disponible sur `443`
- AWS CLI disponible, script de backup installe et cron configure

## Qualite

Depuis `ansible/` :

```bash
ansible-lint -c .ansible-lint.yml
yamllint -c .yamllint.yml .
```

Les linters n'ignorent que les dossiers techniques locaux :

- `.venv/`
- `.ansible/`
- `.molecule/`

Les roles du projet ne sont pas ignores.

## Captures utiles

Pour une presentation ou un rapport, il est pertinent de capturer :

- `ansible-inventory -i inventories/staging/hosts.ini --list`
- la fin d'un `molecule test` reussi pour chaque role, sans capturer tout le log
- un `ansible-lint` sans erreur
- un `yamllint` sans erreur
- la structure des inventaires multi-environnements
- le contenu chiffre d'un `vault.yml`, sans montrer les secrets dechiffres
