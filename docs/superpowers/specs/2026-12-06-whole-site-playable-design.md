# Rendre tout le site jouable

## Intention

Que le parcours de 1996 fonctionne de bout en bout dans un navigateur moderne : accueil, pré-show, jeu. Les fichiers d'origine peuvent être modifiés ; le premier commit du dépôt conserve l'archive intacte.

## Objectifs / non-objectifs

- Objectif : les trois applets (JPlogo, jpopen, JPmaze) tournent sur toutes les pages qui les contiennent, et les liens internes du parcours mènent à des pages qui marchent.
- Non-objectif : réparer les liens externes morts, les pixels de suivi, `cd_extras/lost-world.com` ou les images perdues.
- Anti-objectif : réécrire la logique des applets.

## Approches

- **Modifier les pages d'origine (retenue)** : une ligne de script et un attribut `archive` par page. Simple et robuste.
- Service worker qui réécrit les pages à la volée : écarté, la complexité ne sert qu'à garder des fichiers que git conserve déjà.
- Copies parallèles des pages : écartées, les liens ramènent vers les pages cassées.

## Constats

- 7 pages contiennent un applet : `index.html`, `home.html`, `jurassic.html` (JPlogo), `screen_app.html` (jpopen), `jpmaze/jp.html`, `jpmaze/blank.html`, `jpmaze/cnn.html` (JPmaze).
- `jpopen` contient une boucle d'attente active semblable à celle de JPmaze : il gèlera sous CheerpJ sans correctif.
- `jpmaze/blank.html`, cible du bouton « Start game », force `CODEBASE="C:\jurassic.unicity.com\jpmaze\"`.
- Une entrée du menu du jeu ouvre `http://jurassic.unicity.com/blank2.html` ; la page existe à la racine de l'archive.

## Conception

- Chaque page à applet charge `https://cjrtnc.leaningtech.com/5.0/loader.js` et appelle `cheerpjInit()`. Les balises `<APPLET>` reçoivent un attribut `ARCHIVE` et, si un correctif existe, pointent vers la classe corrigée.
- JARs : `JPlogo.jar` et `jpopen.jar` à la racine, `jpmaze/JPmaze.jar` existant. Tous construits par `restore/build.sh`.
- `restore/jpopenFix.java` : même principe que `JPmazeFix`, une pause dans la boucle d'attente. Le mécanisme exact dépend de la boucle, à lire dans le bytecode.
- `JPmazeFix` redéfinit `getAppletContext()` pour rediriger `http://jurassic.unicity.com/...` vers la même page relative au site.
- `jpmaze/blank.html` : suppression du `CODEBASE`.
- `jpmaze/play.html` reste comme lien direct vers le jeu.
- README : la section « Running it today » présente `index.html` comme point d'entrée et retire la promesse « No original file is modified ».

## Laissé au constructeur

- Vérifier si JPlogo gèle sous CheerpJ ; lui ajouter un correctif seulement si c'est le cas.
- Tester le parcours complet en ligne après publication.
