# Whole Site Playable Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Faire fonctionner le parcours de 1996 (accueil, pré-show, jeu) de bout en bout dans un navigateur moderne.

**Architecture:** Chaque page à applet charge CheerpJ 5.0 et désigne un JAR. Les gels dus aux boucles d'attente actives sont corrigés par des sous-classes (`JPmazeFix`, `jpopenFix`) ; `JPmazeFix` redirige aussi le lien mort vers `jurassic.unicity.com`.

**Tech Stack:** HTML 3.0 d'origine, Java 1.0 bytecode, CheerpJ 5.0 (CDN), JDK ≥ 9 pour `javac --release 8`.

**Spec:** `docs/superpowers/specs/2026-12-06-whole-site-playable-design.md`

## Global Constraints

- Loader : `<script src="https://cjrtnc.leaningtech.com/5.0/loader.js"></script>` dans le `<HEAD>`, `<script>cheerpjInit();</script>` juste avant `</BODY>`.
- Classes correctrices compilées avec `javac --release 8`, dans le paquetage par défaut.
- Les JARs sont versionnés et produits uniquement par `restore/build.sh`.
- Travail sur la branche `whole-site-playable`, livré par PR vers `main`.

## Review Focus

- Un navigateur en cache sert l'ancien `jpmaze/JPmaze.jar` : la page doit rester jouable (le JAR garde `JPmazeFix` et `JPmaze`, seule la classe change).
- Clic sur l'entrée du menu qui ouvrait `blank2.html` : la page de l'archive s'ouvre, pas une erreur réseau (testé en Task 2).
- `home.html` et `jurassic.html` sont des doublons de l'accueil : ils doivent recevoir exactement le même traitement que `index.html` (vérifié en Task 3).
- `jpmaze/cnn.html` et `jpmaze/jp.html` ne sont liées par aucune page du parcours mais doivent marcher si on les ouvre directement (vérifié en Task 3).
- JPlogo n'a pas de boucle active ; s'il gèle quand même en navigateur, un `JPlogoFix` suit le même modèle (vérifié en Task 3, étape 4).

---

### Task 1: Correctif jpopen et JARs racine

**Files:**
- Create: `restore/jpopenFix.java`
- Modify: `restore/build.sh`
- Create (généré): `JPlogo.jar`, `jpopen.jar`

**Interfaces:**
- Produces: `jpopen.jar` contenant `jpopen.class` et `jpopenFix.class` ; `JPlogo.jar` contenant `JPlogo.class`.

- [ ] **Step 1:** Écrire `public class jpopenFix extends jpopen` qui redéfinit `public void repaint()` exactement comme `JPmazeFix` : `super.repaint()`, puis `Thread.sleep(10)` si `cycles > 0 && Thread.currentThread() == runner`. Même commentaire d'en-tête que `JPmazeFix`, adapté.
- [ ] **Step 2:** Étendre `restore/build.sh` : compiler `jpopenFix.java` avec la racine du dépôt en classpath, produire `jpopen.jar` (`jpopen.class` + `jpopenFix.class`) et `JPlogo.jar` (`JPlogo.class`) à la racine.
- [ ] **Step 3:** Run: `PATH=/usr/local/opt/openjdk@17/bin:$PATH restore/build.sh && jar tf jpopen.jar && jar tf JPlogo.jar`
  Expected: `jpopen.class`, `jpopenFix.class` dans le premier ; `JPlogo.class` dans le second.
- [ ] **Step 4:** Commit `Add jpopen fix and root applet JARs`.

### Task 2: Rediriger le lien mort du menu du jeu

**Files:**
- Modify: `restore/JPmazeFix.java`
- Create: `restore/JPmazeFixTest.java`

**Interfaces:**
- Produces: `static URL localize(URL documentBase, URL target)` dans `JPmazeFix` ; `public AppletContext getAppletContext()` renvoie un contexte qui délègue tout au contexte réel, sauf `showDocument(URL)` et `showDocument(URL, String)` qui passent l'URL par `localize`.

- [ ] **Step 1: Test qui échoue.** `restore/JPmazeFixTest.java`, un `main` lancé avec `java -ea` :
  - `localize(new URL("https://x.github.io/repo/jpmaze/play.html"), new URL("http://jurassic.unicity.com/blank2.html"))` vaut `https://x.github.io/repo/blank2.html`.
  - `localize(base, new URL("http://www.universalstudios.com/"))` renvoie l'URL inchangée.
- [ ] **Step 2:** Run: `javac --release 8 -cp jpmaze -d /tmp/jpfix restore/JPmazeFix.java restore/JPmazeFixTest.java && java -ea -cp jpmaze:/tmp/jpfix JPmazeFixTest`
  Expected: échec de compilation, `localize` n'existe pas.
- [ ] **Step 3:** Implémenter `localize` : si l'hôte est `jurassic.unicity.com`, résoudre le chemin de `target` sans son `/` initial contre la racine du site, c'est-à-dire `new URL(documentBase, "../")` puisque le jeu vit dans `jpmaze/`. Implémenter `getAppletContext()` avec une classe interne qui délègue à `super.getAppletContext()`.
- [ ] **Step 4:** Relancer la commande de l'étape 2. Expected: aucune sortie, code retour 0.
- [ ] **Step 5:** `restore/build.sh`, puis commit `Redirect the dead jurassic.unicity.com link to the archived page`.

### Task 3: Brancher CheerpJ dans les pages

**Files:**
- Modify: `index.html`, `home.html`, `jurassic.html`, `screen_app.html`, `jpmaze/jp.html`, `jpmaze/blank.html`, `jpmaze/cnn.html`

- [ ] **Step 1:** Dans chaque page, ajouter le loader et l'appel `cheerpjInit()` (Global Constraints), et réécrire la balise applet :
  - accueil (3 pages) : `<APPLET ARCHIVE="JPlogo.jar" CODE="JPlogo.class" WIDTH=280 HEIGHT=249>`
  - `screen_app.html` : `<APPLET ARCHIVE="jpopen.jar" CODE="jpopenFix.class" WIDTH=274 HEIGHT=264>`
  - `jpmaze/*.html` : `<APPLET ARCHIVE="JPmaze.jar" CODE="JPmazeFix.class" WIDTH=600 HEIGHT=423 BORDER=0 VSPACE=0>`, sans `CODEBASE` dans `blank.html`.
- [ ] **Step 2:** Run: `grep -c 'loader.js' index.html home.html jurassic.html screen_app.html jpmaze/jp.html jpmaze/blank.html jpmaze/cnn.html; grep -rc 'C:\\' jpmaze/blank.html`
  Expected: `1` pour chaque page, `0` pour le chemin `C:\`.
- [ ] **Step 3:** Servir le dépôt avec `npm exec --yes --package=http-server@14.1.1 -- http-server -p 8765 -c-1 .`, ouvrir `http://127.0.0.1:8765/index.html` et suivre le parcours : logo animé, Start game, pré-show (animation jpopen et son), icône vers le jeu, décompte jusqu'au couloir, entrée du menu vers `blank2.html`.
  Expected: aucune page ne gèle, chaque applet s'affiche.
- [ ] **Step 4:** Si JPlogo gèle, ajouter `restore/JPlogoFix.java` sur le modèle de Task 1 et pointer les trois pages d'accueil dessus.
- [ ] **Step 5:** Commit `Load CheerpJ on every applet page`.

### Task 4: README et PR

**Files:**
- Modify: `README.md`

- [ ] **Step 1:** Section « Running it today » : le point d'entrée devient `index.html` (lien Pages `https://degraciamathieu.github.io/jurassic-park-ride-online-1996/`), `jpmaze/play.html` reste comme raccourci vers le jeu ; supprimer « No original file is modified » ; lister `JPlogo.jar`, `jpopen.jar`, `restore/jpopenFix.java` ; mentionner la redirection de `blank2.html`. Dans « Known issues », retirer l'entrée sur `blank.html` et celle sur le lien codé en dur dans `JPmaze.class`.
- [ ] **Step 2:** Commit `Document the whole-site restoration`, push, ouvrir la PR vers `main` avec un plan de test reprenant Task 3 Step 3.
