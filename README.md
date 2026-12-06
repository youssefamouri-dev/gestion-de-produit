# Gestion de produit

Gestion de produit is a JavaFX desktop app for adding, editing, and deleting products stored in MySQL. The interface is in French.

## 1. Install the prerequisites

- Install Git and [JDK 21](https://adoptium.net/temurin/releases/?version=21). Open a new terminal and check that `git --version` works and `java -version` reports version 21.
- Install and start [Docker Desktop](https://docs.docker.com/desktop/), or use Docker Engine on Linux. Run `docker info` to check that Docker is running.
- Keep an internet connection for the first run. The Gradle wrapper downloads Gradle, JavaFX, and MySQL Connector/J automatically.

## 2. Clone the project

```sh
git clone https://github.com/youssefamouri-dev/gestion-de-produit.git
cd gestion-de-produit
```

Run the remaining terminal commands from the project folder.

## 3. Start MySQL

The app connects to `127.0.0.1:3307` as `root`. If you already have MySQL listening on that port, use its existing `root` password for `.db-password` below and skip the `docker run` command. On a fresh setup, choose a password at the prompt. The app reads it from `.db-password`, which Git ignores.

**Windows PowerShell**

```powershell
$mysqlCredential = Get-Credential -UserName root -Message 'Enter a password for local MySQL'
$env:MYSQL_ROOT_PASSWORD = $mysqlCredential.GetNetworkCredential().Password
[System.IO.File]::WriteAllText((Join-Path (Get-Location).Path '.db-password'), $env:MYSQL_ROOT_PASSWORD)
docker run -d --name gestion-de-produit-mysql -p 127.0.0.1:3307:3306 -e MYSQL_ROOT_PASSWORD -e 'MYSQL_ROOT_HOST=%' -v gestion-de-produit-mysql-data:/var/lib/mysql mysql:8.4
Remove-Item Env:MYSQL_ROOT_PASSWORD
```

**macOS or Linux (Bash)**

```bash
read -r -s -p 'Enter a password for local MySQL: ' MYSQL_ROOT_PASSWORD
printf '\n'
export MYSQL_ROOT_PASSWORD
(umask 077; printf '%s\n' "$MYSQL_ROOT_PASSWORD" > .db-password)
docker run -d --name gestion-de-produit-mysql -p 127.0.0.1:3307:3306 -e MYSQL_ROOT_PASSWORD -e 'MYSQL_ROOT_HOST=%' -v gestion-de-produit-mysql-data:/var/lib/mysql mysql:8.4
unset MYSQL_ROOT_PASSWORD
```

The first startup can take a minute. If the login in the next step fails because MySQL is still starting, check `docker logs gestion-de-produit-mysql` and retry once the server is ready. On later runs, start the existing container with `docker start gestion-de-produit-mysql`. The Docker volume keeps your products when the container stops.

## 4. Create the database and table

Open the MySQL prompt in the container and enter the password you chose:

```sh
docker exec -it gestion-de-produit-mysql mysql -u root -p
```

If you reused a MySQL container, replace `gestion-de-produit-mysql` with its name from `docker ps`. If you already use phpMyAdmin with the same server, you can run the following SQL in its **SQL** tab instead.

Paste this SQL:

```sql
CREATE DATABASE IF NOT EXISTS Stock_conn;
USE Stock_conn;

CREATE TABLE IF NOT EXISTS produit (
    idproduit INT PRIMARY KEY,
    productName VARCHAR(255) NOT NULL,
    prix FLOAT NOT NULL
);
```

Type `exit` to leave the MySQL prompt.

If you already have the old `description` column, run this one-time migration in MySQL or phpMyAdmin. It renames the column and preserves the existing values.

```sql
ALTER TABLE Stock_conn.produit RENAME COLUMN description TO productName;
```

## 5. Run and verify the app

**Windows PowerShell**

```powershell
.\gradlew.bat run
```

**macOS or Linux**

```sh
./gradlew run
```

In the **Gestion des produits** window, enter an unused integer ID, a product name, and a price. Click **Ajouter** and check that the product appears in the table. Close and reopen the app to verify that the product was saved.

The app creates `produits.csv` in the project folder when it starts. Adding, editing, or deleting a product updates MySQL and refreshes the CSV. MySQL is the source of data, so opening the app again rebuilds the file from the database. Git ignores the generated CSV.

## Troubleshooting

- **Connection refused or communications link failure** — Check that MySQL is running and that `docker ps` shows host port `3307` mapped to container port `3306`.
- **Access denied for user `root`** — Verify that `.db-password` contains the password for the running server. If `BAHLOUL_DB_PASSWORD` is set, the app uses that value first.
- **Unknown database or missing `produit` table** — Run the SQL from step 4 on the same server the app uses.
- **Unable to write `produits.csv`** — Close the CSV in Excel, then retry the change in JavaFX. Reopen the CSV to see the updated rows.
