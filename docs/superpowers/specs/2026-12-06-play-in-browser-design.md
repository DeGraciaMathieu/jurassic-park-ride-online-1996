# Rendre le jeu jouable dans un navigateur moderne

## Intention

Conservation : rendre le jeu de 1996 de nouveau jouable sur une machine actuelle, sans le réécrire et sans modifier les fichiers d'origine.

## Objectifs / non-objectifs

- Objectif : le jeu se lance d'un clic depuis une page publique (GitHub Pages).
- Non-objectif : réparer les liens cassés du site, les images perdues (`elev_nums.jpg`, `elev_nums_gen.jpg`) ou la page `jpmaze/blank.html`.
- Anti-objectif : toucher aux fichiers d'origine ou réécrire la logique du jeu.

## Approches

- **CheerpJ (retenue)** : JVM Java 8 dans le navigateur, exécute le bytecode d'origine. Validée par un essai.
- Lanceur Java de bureau : écarté pour l'instant, demande un JDK et l'API Applet est en cours de retrait.
- Réécriture JavaScript : écartée, contraire à l'objectif de conservation.

## Constats de l'essai

- CheerpJ ne charge pas l'applet en classes séparées : il faut un JAR.
- `JPmaze.run()` attend la fin du décompte par une boucle active (`while (cycles > 0) repaint();`). CheerpJ ordonnance les threads de façon coopérative, la page gèle à « CYCLES REMAINING 47 ».
- Correctif : une sous-classe `JPmazeFix extends JPmaze` qui dort 10 ms dans `repaint()` sur le thread de jeu pendant le décompte. Les classes d'origine restent intactes.

## Conception

Fichiers ajoutés, aucun fichier d'origine modifié :

- `restore/JPmazeFix.java` : la sous-classe correctrice.
- `restore/build.sh` : compile `JPmazeFix` (`javac --release 8`) et produit `jpmaze/JPmaze.jar` avec les six classes d'origine.
- `jpmaze/JPmaze.jar` : le JAR construit, versionné pour que GitHub Pages le serve sans CI.
- `jpmaze/play.html` : charge CheerpJ 5.0 depuis son CDN et lance `JPmazeFix` (600×423). Placée dans `jpmaze/` pour que `getCodeBase()` résolve `graphics/` et `audio/` comme en 1996.

Publication :

- GitHub Pages activé sur `main`, racine du dépôt.
- README : lien « Play », mention « Built with CheerpJ » (licence Community, usage non commercial, chargement depuis le CDN obligatoire), explication du correctif.

## Laissé au constructeur

- Vérifier en ligne que GitHub Pages sert les requêtes Range exigées par CheerpJ.
- Vérifier le son et un parcours complet (portes, ascenseur, raptor) ; tout autre gel de même nature se corrige dans `JPmazeFix`.
