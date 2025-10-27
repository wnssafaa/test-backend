# 📋 ÉTAPES DE DÉPLOIEMENT - À FAIRE MANUELLEMENT

## ⚠️ Important
Vous devez exécuter ces commandes depuis votre machine (Windows/Mac/Linux).

---

## 🔑 Option 1: Avec PuTTY (Windows)

1. **Télécharger PuTTY** si pas déjà installé
2. **Ouvrir PuTTY**
   - Host: 68.183.71.119
   - Port: 22
   - Username: root
3. **Cliquer sur "Open"** et entrer votre mot de passe
4. **Une fois connecté, copier/coller ces commandes:**

```bash
cd Richbond__backend

# Copier d'abord les nouveaux fichiers si nécessaire
# (depuis votre machine locale, utiliser WinSCP ou SCP)

# Rendre le script exécutable
chmod +x deploy.sh

# Exécuter le déploiement
./deploy.sh
```

---

## 💻 Option 2: Avec PowerShell (Windows)

Ouvrez PowerShell et exécutez:

```powershell
ssh root@68.183.71.119
cd Richbond__backend
chmod +x deploy.sh
./deploy.sh
```

---

## 🖥️ Option 3: Avec Terminal Mac/Linux

```bash
ssh root@68.183.71.119
cd Richbond__backend
chmod +x deploy.sh
./deploy.sh
```

---

## 📝 Si SSH ne fonctionne pas, faîte-le manuellement:

```bash
# 1. Arrêter l'app
pkill -f Richbondbakend-0.0.1-SNAPSHOT.jar

# 2. Compiler
./mvnw clean package -DskipTests

# 3. Configurer nginx
cp nginx.conf /etc/nginx/nginx.conf
nginx -t
systemctl restart nginx

# 4. Lancer
java -jar -Dspring.profiles.active=prod target/Richbondbakend-0.0.1-SNAPSHOT.jar &

# 5. Vérifier
tail -f logs/richbond-backend.log
```

---

## ✅ Après le déploiement

Testez l'API:
- http://68.183.71.119/api/merchendiseurs/all
- http://68.183.71.119/api/superviseur/all
- http://68.183.71.119/api/auth/login

Vérifiez les logs:
```bash
tail -f logs/richbond-backend.log
```

