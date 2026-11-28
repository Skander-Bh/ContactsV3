# Contacts V3 — Android (Kotlin, XML, Fragments, RecyclerView, Google Maps)

Application de gestion de contacts : une `MainActivity` + 3 fragments dynamiques
(`ListeContactsFragment`, `DetailContactFragment`, `CarteContactFragment`).

## Lancer le projet
1. Ouvrir le dossier dans Android Studio (Ladybug ou plus récent, JDK 17). Laisser la synchronisation Gradle se faire.
2. Clé Google Maps (obligatoire pour voir les tuiles de la carte) :
   - Créer une clé « Maps SDK for Android » dans la console Google Cloud (API activée, facturation selon les conditions de Google).
   - Ajouter dans le fichier **`local.properties`** (à la racine, ignoré par Git) :
     `MAPS_API_KEY=VOTRE_CLE`
   - La clé est injectée dans le manifeste au build (`secrets-gradle-plugin`). Rien n'est versionné :
     `local.defaults.properties` ne contient qu'une valeur factice.
   - Conseil : restreindre la clé à l'application (package `com.example.contactsv3` + empreinte SHA-1).
3. Lancer sur un émulateur « Google APIs / Play » ou un appareil réel.

## Tests unitaires
`./gradlew testDebugUnitTest` (filtrage et validation des coordonnées).
Les tests manuels de l'énoncé (§9) sont décrits dans le compte rendu.
