# Configurer Maven sur Windows

Guide simple pour installer Maven et pouvoir lancer `mvn compile`, `mvn spring-boot:run`, etc.

---

## 1. Vérifier que Java est installé

Maven a besoin de Java (JDK 17 pour ce projet).

Ouvre PowerShell et tape :

```powershell
java -version
```

Tu dois voir une version (idéalement 17 ou plus). Si la commande n’existe pas, installe d’abord un JDK (par exemple [Eclipse Temurin](https://adoptium.net/) ou le JDK Oracle).

---

## 2. Télécharger Maven

1. Va sur : **https://maven.apache.org/download.cgi**
2. Télécharge le **Binary zip archive** (par ex. `apache-maven-3.9.x-bin.zip`).
3. Décompresse l’archive où tu veux, par exemple :  
   `C:\Programmes\apache-maven-3.9.6`  
   (note le chemin exact, sans espaces c’est mieux).

---

## 3. Configurer les variables d’environnement

1. Ouvre **Paramètres Windows** → **Système** → **À propos** → **Paramètres système avancés** (ou cherche “variables d’environnement” dans la recherche Windows).
2. Clique sur **Variables d’environnement**.
3. Dans **Variables système** (ou Variables utilisateur), clique sur **Nouvelle** :
   - Nom : `MAVEN_HOME`
   - Valeur : le chemin du dossier Maven, ex. `C:\Programmes\apache-maven-3.9.6`
4. Toujours dans **Variables système**, sélectionne la variable **Path**, puis **Modifier** → **Nouveau**, et ajoute :
   ```
   %MAVEN_HOME%\bin
   ```
5. Valide avec **OK** partout.

---

## 4. Vérifier l’installation

Ferme puis rouvre PowerShell (pour prendre en compte les nouvelles variables), puis tape :

```powershell
mvn -version
```

Tu dois voir la version de Maven et celle de Java. Si ça affiche une erreur “commande non reconnue”, revérifie le chemin `MAVEN_HOME` et que `%MAVEN_HOME%\bin` est bien dans `Path`.

---

## 5. Utiliser Maven dans le projet

Dans un terminal, va dans le dossier du projet puis :

```powershell
cd "c:\Users\ELATRI\Downloads\base code"
mvn compile
mvn spring-boot:run
```

- `mvn compile` : compile le code.
- `mvn spring-boot:run` : lance l’application Spring Boot (après avoir ajouté le controller).

---

## Alternative : Maven via l’IDE

- **IntelliJ IDEA** : souvent Maven est déjà intégré ; tu peux faire clic droit sur `pom.xml` → Maven → Reload project, puis Run sur la classe principale.
- **VS Code / Cursor** : installe l’extension “Extension Pack for Java” ou “Maven for Java” ; l’IDE peut utiliser un Maven installé sur la machine (après l’avoir configuré comme ci-dessus) ou embarqué.

Une fois Maven configuré (en ligne de commande ou via l’IDE), tu peux tout faire depuis l’IDE sans toucher au terminal si tu préfères.
