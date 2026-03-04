# JuiceBiz – Environment setup (Mac & Windows)

Follow the steps for your operating system to install the tools needed to run the JuiceBiz Management System.

---

## 1. Java (JDK 17)

You need **JDK 17** or later.

### Mac

**Option A – Homebrew (recommended)**  
If you have [Homebrew](https://brew.sh) installed:

```bash
brew install openjdk@17
```

Then add to your shell (e.g. in `~/.zshrc` or `~/.bash_profile`):

```bash
export PATH="/opt/homebrew/opt/openjdk@17/bin:$PATH"
```

(On Intel Macs, the path is often `/usr/local/opt/openjdk@17/bin`.)

**Option B – Manual install**  
- Download **Temurin 17 (LTS)** from [Adoptium](https://adoptium.net/) (choose macOS, .pkg).  
- Run the installer and follow the prompts.

**Check:**

```bash
java -version
```

You should see something like `openjdk version "17.x.x"`.

---

### Windows

**Option A – winget**

```powershell
winget install EclipseAdoptium.Temurin.17.JDK
```

**Option B – Chocolatey**  
If you have [Chocolatey](https://chocolatey.org/):

```powershell
choco install temurin17
```

**Option C – Manual install**  
- Download **Temurin 17 (LTS)** from [Adoptium](https://adoptium.net/) (choose Windows, .msi).  
- Run the installer.  
- Ensure **“Set JAVA_HOME variable”** is checked and **“Add to PATH”** is selected.

**Check (new Command Prompt or PowerShell):**

```powershell
java -version
```

---

## 2. Maven

Maven is used to build and run the Spring Boot project.

### Mac

**With Homebrew:**

```bash
brew install maven
```

**Check:**

```bash
mvn -version
```

---

### Windows

**Option A – Chocolatey**

```powershell
choco install maven
```

**Option B – Manual install**  
1. Download the **Binary zip** from [Maven – Download](https://maven.apache.org/download.cgi).  
2. Unzip to a folder, e.g. `C:\Program Files\Apache\maven`.  
3. Add **Maven’s `bin`** to your **PATH** (e.g. `C:\Program Files\Apache\maven\bin`).  
4. (Optional) Set `JAVA_HOME` if not set:  
   - System properties → Advanced → Environment Variables.  
   - Add or edit `JAVA_HOME` to point to your JDK folder (e.g. `C:\Program Files\Eclipse Adoptium\jdk-17.x.x-hotspot`).

**Check (new Command Prompt or PowerShell):**

```powershell
mvn -version
```

---

## 3. MySQL

You need a running **MySQL 8** server (or compatible, e.g. MariaDB).

### Mac

**Option A – Homebrew**

```bash
brew install mysql
brew services start mysql
```

Set root password (optional but recommended):

```bash
mysql_secure_installation
```

**Option B – Official installer**  
- Download the **macOS DMG** from [MySQL Downloads](https://dev.mysql.com/downloads/mysql/).  
- Install and start MySQL from System Preferences or the MySQL pane.

**Create database and user (in Terminal):**

```bash
mysql -u root -p
```

Then in the MySQL prompt:

```sql
CREATE DATABASE IF NOT EXISTS juicebiz;
-- Optional: create a dedicated user
CREATE USER IF NOT EXISTS 'juicebiz'@'localhost' IDENTIFIED BY 'your_password';
GRANT ALL PRIVILEGES ON juicebiz.* TO 'juicebiz'@'localhost';
FLUSH PRIVILEGES;
EXIT;
```

---

### Windows

**Option A – Official installer**  
1. Download the **Windows MSI** from [MySQL Downloads](https://dev.mysql.com/downloads/mysql/).  
2. Run the installer.  
3. Choose “Server only” or “Full” and complete the setup.  
4. Set and remember the **root password**.  
5. Ensure MySQL is running (e.g. as a Windows service).

**Option B – Chocolatey**

```powershell
choco install mysql
```

**Create database (Command Prompt or PowerShell):**

```powershell
mysql -u root -p
```

Then in the MySQL prompt (same as Mac):

```sql
CREATE DATABASE IF NOT EXISTS juicebiz;
-- Optional: create a dedicated user
CREATE USER IF NOT EXISTS 'juicebiz'@'localhost' IDENTIFIED BY 'your_password';
GRANT ALL PRIVILEGES ON juicebiz.* TO 'juicebiz'@'localhost';
FLUSH PRIVILEGES;
EXIT;
```

---

## 4. Configure the project

1. Open the project in your editor (e.g. Cursor/VS Code).
2. Edit **`src/main/resources/application.properties`** and set your MySQL user and password:

```properties
# If using root (replace with your MySQL root password):
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD

# If you created a user 'juicebiz':
# spring.datasource.username=juicebiz
# spring.datasource.password=your_password
```

3. Save the file.

---

## 5. Email notifications (optional)

The app can send notification emails (welcome, order created, payment received, order status). Emails are **disabled by default**. To enable them with **Gmail** (no domain or paid service needed):

1. Use a **Gmail account** and turn on **2-Step Verification**:
   - Go to [Google Account](https://myaccount.google.com) → **Security** → **2-Step Verification** and turn it on.

2. Create an **App Password**:
   - In the same Security page, under **2-Step Verification**, click **App passwords**.
   - Select app: **Mail**, device: **Other** (e.g. “JuiceBiz”), then **Generate**.
   - Copy the **16-character password** (spaces can be included or removed).

3. In `src/main/resources/application.properties` set:
   - `juicebiz.mail.enabled=true`
   - `juicebiz.mail.from=yourname@gmail.com` (the Gmail address that will send)
   - `spring.mail.username=yourname@gmail.com`
   - `spring.mail.password=xxxx xxxx xxxx xxxx` (the 16-character app password)

The app sends from this Gmail to customers and admins as in the notification plan. If you leave `juicebiz.mail.enabled=false` or leave username/password blank, the app runs normally and no emails are sent.

---

## 6. Run the application

Open a terminal in the **project root** (the folder that contains `pom.xml`).

### Mac / Linux (in project root)

```bash
cd /path/to/bisiness
mvn spring-boot:run
```

### Windows (in project root)

```powershell
cd C:\path\to\bisiness
mvn spring-boot:run
```

The first run will download dependencies and may take a few minutes. When you see something like:

```text
Started JuiceBizApplication in X.XXX seconds
```

the app is running.

---

## 7. Open the app in the browser

1. Go to: **http://localhost:8080**
2. You’ll be redirected to login.
3. Use the seeded accounts:
   - **Admin:** `admin@juicebiz.com` / `admin123`
   - **Customer:** `customer@test.com` / `test123`

On first run, the app creates the database tables and inserts sample catalog data (flavors, containers, rentals, services) and the two users above.

---

## Quick reference

| Step        | Mac                          | Windows                          |
|------------|------------------------------|-----------------------------------|
| Java 17    | `brew install openjdk@17`   | `winget install EclipseAdoptium.Temurin.17.JDK` or Adoptium .msi |
| Maven      | `brew install maven`        | Chocolatey or [Maven download](https://maven.apache.org/download.cgi) |
| MySQL      | `brew install mysql` + start | [MySQL download](https://dev.mysql.com/downloads/mysql/) or Chocolatey |
| DB config  | Edit `application.properties` | Same file                         |
| Run        | `mvn spring-boot:run`      | `mvn spring-boot:run`             |

---

## Troubleshooting

- **“java: command not found”**  
  Install JDK 17 and add it to your PATH (see step 1). On Windows, restart the terminal after installing.

- **“mvn: command not found”**  
  Install Maven and add its `bin` folder to PATH (see step 2). On Windows, restart the terminal.

- **“Access denied for user” / MySQL connection errors**  
  Check `application.properties`: correct `spring.datasource.username` and `spring.datasource.password`. Ensure MySQL is running and the user has access to the `juicebiz` database.

- **Port 8080 already in use**  
  Change the port in `application.properties`, e.g. `server.port=8081`, then open http://localhost:8081.

- **Build fails with “Could not resolve dependencies”**  
  Ensure you have internet access. Run again; Maven will retry downloading. If behind a proxy, configure Maven or `JAVA_OPTS` for the proxy.
