<a href="README.md"><img src="docs/langs/en.svg" alt="English"></a> <a href="README.uk.md"><img src="docs/langs/uk.svg" alt="Українська"></a> <a href="README.de.md"><img src="docs/langs/de.svg" alt="Deutsch"></a> <a href="README.es.md"><img src="docs/langs/es.svg" alt="Español"></a> <a href="README.fr.md"><img src="docs/langs/fr-on.svg" alt="Français"></a> <a href="README.zh-CN.md"><img src="docs/langs/zh-CN.svg" alt="简体中文"></a> <a href="README.hi.md"><img src="docs/langs/hi.svg" alt="हिन्दी"></a>

<img src="docs/stats/fr.svg" alt="Likhtar Home">

[![étoiles](https://img.shields.io/github/stars/Syvyj/likhtar-home?style=flat-square&labelColor=27231E&color=4A4238&label=%C3%A9toiles)](https://github.com/Syvyj/likhtar-home/stargazers) [![version](https://img.shields.io/github/v/release/Syvyj/likhtar-home?style=flat-square&labelColor=27231E&color=4A4238&label=version)](https://github.com/Syvyj/likhtar-home/releases/latest)

![Likhtar Home — Votre télé. Votre chez-vous.](docs/readme-hero-en.webp)

# Likhtar Home

Un écran d'accueil paisible pour Android TV et Google TV. Vos films, jeux et applications à portée de main, sans distractions.

[Découvrez les fonctionnalités ↓](#faites-comme-chez-vous) · [Comment installer ↓](#installation) · [Site web](https://likhtar.syvyj.dev/fr/)

Android TV / Google TV · Android 7.0+ · GPL-3.0

## Faites comme chez vous

<table><tr><td width="50%"><img src="docs/screenshots/1920x1080/06-likhtaryk.png" alt="Likhtaryk — vos séries et une idée pour ce soir"></td><td width="50%"><strong>Likhtaryk — vos séries et une idée pour ce soir</strong><br><br>Suit les séries que vous regardez : nouveaux épisodes, diffusions de la semaine et calendrier complet. Choisissez un format et une ambiance pour trouver quoi regarder ce soir ; vous pouvez connecter votre propre IA.</td></tr></table>

<table><tr><td width="50%"><strong>Cinéma et vos services de streaming</strong><br><br>Explorez les nouveautés, les rangées par ambiance et les catalogues de streaming ; une pression ouvre directement le titre dans son application.</td><td width="50%"><img src="docs/screenshots/1920x1080/02-cinema-hero.png" alt="Cinéma et vos services de streaming"></td></tr></table>

<table><tr><td width="50%"><img src="docs/screenshots/1920x1080/18-games.png" alt="Où jouer, et pas seulement quoi regarder"></td><td width="50%"><strong>Où jouer, et pas seulement quoi regarder</strong><br><br>Plus de 2 900 jeux Boosteroid, GeForce NOW et Xbox Cloud, chacun avec sa fiche : service de streaming, boutique, mode coopératif et compatibilité manette. Vos ROM apparaissent dans les mêmes rangées grâce à RetroArch.</td></tr></table>

<table><tr><td width="50%"><strong>Films et vos bibliothèques</strong><br><br>Retrouvez vos bibliothèques Jellyfin et Plex et la synchronisation de <em>Reprendre la lecture</em> ; DLNA et SMB sont également pris en charge.</td><td width="50%"><img src="docs/screenshots/1920x1080/08-title.png" alt="Films et vos bibliothèques"></td></tr></table>

<table><tr><td width="50%"><img src="docs/screenshots/1920x1080/09-live-tv.png" alt="TV en direct depuis votre playlist"></td><td width="50%"><strong>TV en direct depuis votre playlist</strong><br><br>Ajoutez vos sources M3U et XMLTV pour retrouver les chaînes, les groupes et le guide des programmes sur votre télé.</td></tr></table>

<table><tr><td width="50%"><strong>Maison connectée depuis le canapé</strong><br><br>Contrôlez vos pièces et appareils Home Assistant avec la télécommande ou votre propre assistant vocal.</td><td width="50%"><img src="docs/screenshots/1920x1080/16-smart-home.png" alt="Maison connectée depuis le canapé"></td></tr></table>

<table><tr><td width="50%"><img src="docs/screenshots/1920x1080/15-from-phone-qr.png" alt="Votre téléphone fait office de clavier"></td><td width="50%"><strong>Votre téléphone fait office de clavier</strong><br><br>Scannez un code QR pour organiser les sections, saisir des mots de passe et des adresses, ou envoyer des fichiers et des liens.</td></tr></table>

[Toutes les fonctionnalités et captures d'écran →](docs/features.md)

## Installation

### Depuis votre téléphone (le plus simple)

1. Sur la télé : *Paramètres → Système → À propos*, appuyez sept fois sur OK sur *Build du système d'exploitation Android TV*. Puis, dans
   *Options pour les développeurs*, activez *Débogage USB* (appelé *Débogage réseau* sur certaines télés).
2. Sur un téléphone Android connecté au même Wi-Fi, installez [**Likhtar Installer**](https://github.com/Syvyj/likhtar-home/releases/latest/download/likhtar-installer.apk).
   Appuyez sur *Trouver la télé*, puis sur *Installer*, et autorisez le débogage lorsque la télé le demande.
3. Likhtar s'ouvre sur la télé et vous propose de devenir votre écran d'accueil. C'est tout.

L'installateur ne prend pas encore en charge les télés qui n'autorisent que le débogage sans fil avec appairage ; utilisez la
méthode classique.

### Ou avec la méthode classique

1. Téléchargez [**likhtar-home.apk**](https://github.com/Syvyj/likhtar-home/releases/latest/download/likhtar-home.apk) et installez-le avec l'application *Downloader*, depuis
   une clé USB ou avec `adb install likhtar-home.apk`.
2. Ouvrez Likhtar Home et suivez les instructions pour en faire votre écran d'accueil. Google TV fait tout pour
   conserver son propre lanceur : Likhtar vous guide donc dans une configuration à effectuer une seule fois sur la télé — sans
   ordinateur.

| Vous souhaitez… | Voici comment faire |
|---|---|
| Simplement essayer | Installez et ouvrez Likhtar comme n'importe quelle application. Rien ne change sur la télé. |
| En faire votre écran d'accueil | Appuyez sur *Faire de Likhtar votre écran d'accueil* dans l'application. Une confirmation sur la télé, sans ordinateur. |
| Revenir à l'accueil d'origine | *Paramètres → Accueil → Bouton Accueil → Rétablir l'écran d'accueil d'origine.* Un seul bouton. |

Fonctionne sur les télés et les box sous Android TV ou Google TV, à partir d'Android 7.0. L'interface est conçue
pour le 1080p et s'adapte au 720p et à la 4K. La façon dont une télé autorise une autre application à devenir l'écran d'accueil varie
selon le fabricant : le changement peut donc se dérouler un peu différemment sur la vôtre. Consultez les [appareils compatibles](#appareils-compatibles).

## Sans risque à essayer, facile à annuler

Changer d'écran d'accueil sur Google TV peut inquiéter : voici donc exactement ce qui se passe.

- **Rien n'est désinstallé.** Likhtar devient l'activité d'accueil et *désactive* — sans les supprimer —
  le lanceur Google TV d'origine et son assistant de configuration. Rien d'autre n'est modifié.
- **La connexion reste sur la télé.** Le changement utilise la connexion de débogage de la télé
  (`127.0.0.1`) : aucun ordinateur ni câble n'est nécessaire. Vous l'autorisez une seule fois à l'écran.
- **Votre Wi-Fi est vérifié au préalable.** Si un réseau enregistré appartient à une application qui serait désactivée, Likhtar
  refuse de poursuivre : sa désactivation pourrait faire oublier votre réseau Wi-Fi.
- **Un bouton pour revenir en arrière.** *Paramètres → Accueil → Bouton Accueil → Rétablir l'écran d'accueil d'origine* réactive
  tous les éléments dans l'ordre inverse.
- **Une protection en cas de plantages répétés.** Si Likhtar plante trois fois en cinq minutes, il tente de rendre
  automatiquement la main au lanceur d'origine. Cette protection couvre les boucles de plantage habituelles, mais pas toutes
  les pannes possibles : le bouton ci-dessus reste donc le moyen de revenir en arrière.

> ⚠️ **Avant de désinstaller Likhtar, appuyez d'abord sur *Rétablir l'écran d'accueil d'origine*.** Android ne permet pas à une
> application d'annuler ses modifications pendant sa désinstallation.

### Vous l'avez désinstallé et l'écran est noir ?

Rien n'est cassé : l'écran d'accueil d'origine est simplement désactivé, et la télé n'a donc plus d'écran d'accueil à afficher.
Réactivez-le avec l'une de ces méthodes :

<details>
<summary><b>Afficher les trois méthodes pour revenir en arrière</b></summary>


1. **Sans ordinateur.** Ouvrez les paramètres de la télé : dites *« Ouvrir les paramètres »* à l'Assistant (avec le
   bouton du microphone), ou appuyez sur le bouton ⚙ Paramètres si votre télécommande en possède un. Allez dans *Applications → Voir toutes les
   applications → Afficher les applications système*, ouvrez **Google TV Home** et **Google TV Setup** (les noms varient légèrement
   selon les marques), puis appuyez sur **Activer** pour chacun. Appuyez ensuite sur HOME ou redémarrez la télé.
2. **Depuis un ordinateur** connecté au même réseau — le débogage USB est toujours activé :
   ```bash
   adb connect <TV address>:5555
   adb shell pm enable com.google.android.tungsten.setupwraith
   adb shell pm enable com.google.android.apps.tv.launcherx
   ```
   Acceptez la demande de débogage sur la télé si elle apparaît.
3. **Ou réinstallez Likhtar** (`adb install likhtar-home.apk`), ouvrez-le, appuyez sur *Rétablir l'écran d'accueil
   d'origine*, puis désinstallez-le seulement après.

</details>

## La confidentialité, en toute simplicité

- Votre historique, vos listes, profils, codes PIN et paramètres restent sur la télé.
- Les clés, jetons, mots de passe et adresses de playlists sont stockés sous forme chiffrée.
- Les données des films proviennent de TMDB via une petite passerelle Likhtar en lecture seule : aucune clé API à
  saisir. Comme tout site web, elle voit votre adresse IP, les titres consultés et les recherches effectuées — mais
  pas votre historique, vos listes, vos paramètres ni vos demandes à l'IA. Les requêtes normales ne sont pas journalisées.
- Tous les détails : [docs/privacy-policy.md](docs/privacy-policy.md).

## L'IA, à votre façon (facultatif)

Connectez un modèle d'IA et dites simplement ce qui vous ferait envie : *« quelque chose comme Interstellar, mais
plus léger »*, *« une série réconfortante pour un week-end pluvieux »*, *« que regarder avec un enfant de sept ans »*. Likhtaryk
vous propose un titre, une phrase expliquant ce choix et une rangée d'autres suggestions.

**Un conseiller cinéma par IA qui fonctionne dans tous les pays, sans compte Google, avec le modèle de votre
choix** — dans votre langue, sur toute télé ou box sous Android TV, sans se limiter aux derniers téléviseurs de quelques marchés.

- **Votre clé, votre modèle.** Utilisez votre propre clé API pour **Anthropic Claude, OpenAI, Google Gemini ou
  OpenRouter** — ou connectez Likhtar à un modèle exécuté sur votre ordinateur (**Ollama, LM Studio**),
  gratuitement et en toute confidentialité.
- **Saisie sur votre téléphone**, transmise par code QR, stockée sur la télé et chiffrée avec une clé de l'Android
  Keystore qui ne quitte jamais l'appareil.
- **Directement au fournisseur.** Votre demande est envoyée directement au fournisseur d'IA choisi. Le serveur de Likhtar
  ne la reçoit pas.
- **Chaque titre est vérifié.** Chaque suggestion est comparée aux données de TMDB selon son titre et son année avant d'être
  affichée : un film inventé par le modèle n'arrive donc pas à l'écran.
- **Résumés des saisons.** Avant la saison 3, demandez un bref résumé de la saison 2, rédigé à partir des
  résumés des épisodes — sans rien dévoiler au-delà de votre progression.

Sans IA connectée, Likhtaryk fonctionne toujours : les suggestions par format et par ambiance proviennent d'une sélection de cartes,
et la recherche utilise TMDB.

## Questions fréquentes

**Est-ce gratuit ?** Oui, et il est open source sous licence GPL-3.0. Aucun abonnement ni formule payante.

**Ai-je besoin d'un serveur ou d'un ordinateur ?** Non. La version publique fonctionne de manière autonome ; les données des films passent par une
petite passerelle en lecture seule. Un ordinateur n'est nécessaire que si vous souhaitez installer l'application avec `adb`.

**L'application lit-elle les films elle-même ?** Non. Likhtar vous indique ce qui est disponible et où, puis ouvre l'application
officielle — Netflix, Disney+, YouTube, le lecteur de votre fournisseur. La TV en direct lit la playlist que *vous* ajoutez.

**Faut-il un abonnement à une IA ?** Non. Les suggestions par ambiance, la recherche et toutes les sections fonctionnent sans IA. Connecter
votre propre modèle ajoute seulement les demandes libres et les résumés des saisons — et un modèle local ne coûte rien.

**Les mises à jour de Google TV peuvent-elles perturber le fonctionnement ?** Une mise à jour système peut réactiver le lanceur d'origine. Au
démarrage suivant, Likhtar reprend discrètement sa place d'écran d'accueil — tant que le débogage USB reste activé. Vos
paramètres ne sont jamais modifiés.

**Dois-je laisser le débogage USB activé ?** Seulement si vous souhaitez ce rétablissement automatique après les mises à jour. Désactivez-le
et Likhtar reste votre écran d'accueil ; après une mise à jour, il faudra appuyer à nouveau sur *Définir comme écran d'accueil*
(Paramètres → Accueil → Bouton Accueil).

**Comment jouer à mes propres jeux ?** Consultez [docs/games.md](docs/games.md). Likhtar ne fournit ni ne télécharge aucun jeu.

**Quelles langues sont disponibles ?** L'interface suit la langue de votre télé : anglais ou ukrainien.

## Appareils compatibles

Likhtar Home fonctionne sur les télés et les box sous Android TV ou Google TV, à partir d'Android 7.0. Les
appareils ci-dessous sont des exemples sur lesquels nous l'avons testé, pas la liste des seuls appareils compatibles.

| Appareil | Android | État |
|---|---|---|
| Box Google TV Skyworth / RockTek (4K) | 14 | Utilisation quotidienne depuis août 2026 |
| Émulateur Google TV d'Android Studio | 14 | Chaque version |

Vous l'utilisez sur une autre télé ou box ? [Ouvrez un ticket](https://github.com/Syvyj/likhtar-home/issues) en indiquant le modèle et ce qui fonctionne ou non — cela nous aide à corriger les particularités de chaque appareil et à compléter la liste.

## Pour les développeurs

Les signalements de bugs, retours sur les appareils, correctifs et traductions sont les bienvenus : consultez [CONTRIBUTING.md](CONTRIBUTING.md)
et les [tickets](https://github.com/Syvyj/likhtar-home/issues).

### Compiler à partir du code source

Prérequis : Android Studio (dernière version stable), JDK 17.

```bash
./gradlew assemblePlayDebug        # public build, debug
./gradlew assemblePlayRelease      # public build, release (needs your own key, see below)
./gradlew testPlayDebugUnitTest lintPlayRelease
```

Facultatif, dans un fichier `.env` local (jamais ajouté au dépôt) :

```properties
TMDB_key=your-tmdb-api-key            # use TMDB directly instead of the gateway
LIKHTAR_KEYSTORE=/path/to/release.jks # required for release builds: your own key
LIKHTAR_KEYSTORE_PASSWORD=…
LIKHTAR_KEY_ALIAS=…
LIKHTAR_KEY_PASSWORD=…
```

Le projet est divisé en `app`, `core/*` (système de design, données, catalogue, TV, maison connectée,
fonds d'écran) et `feature/*` (un module par écran).

## L'histoire de Likhtar

Likhtar arrive alors que tout le monde parle de libérer sa télé — mais ce n'est pas son point de départ, et ce n'était
pas un lanceur à l'origine. Il a grandi au fil des petits agacements, sur une vraie télé dans un vrai salon.

| Quand | Ce qui s'est passé |
|---|---|
| **Janv. 2026** | *Studios Master* : un petit plugin pour l'application multimédia Lampa qui rassemblait dans sa barre latérale les collections TMDB des grands studios et services de streaming. Uniquement des métadonnées, environ 400 lignes de JavaScript. |
| **Mars 2026** | *Likhtar* apparaît — une page d'accueil personnalisée pour cette application, avec une grande bannière, des logos de titres et des badges, centrée sur les contenus en ukrainien. |
| **5 août 2026** | *Likhtaryk*, l'assistant qui aide à choisir un film, voit le jour dans le plugin — d'abord avec un modèle local sur un PC à la maison. |
| **11 août 2026** | Le plugin atteint les limites d'une application tierce. Premier commit d'un lanceur Android TV natif en Kotlin et Compose. |
| **12 août 2026** | TV en direct avec une véritable grille des chaînes et un guide des programmes, et section Cinéma reposant sur le catalogue TMDB. |
| **Sept. 2026** | Section Téléréalité, fiches des titres avec épisodes et sagas, refonte complète du système de navigation à la télécommande. Likhtaryk dispose désormais de sa propre page. |
| **20 oct. 2026** | Une version publique qui ne nécessite aucun serveur à domicile, et des paramètres accessibles depuis le téléphone par code QR. |
| **23 oct. 2026** | Connexion à votre propre IA, chiffrement des secrets et ce README. |
| **29 oct. 2026** | Organisation de la télé depuis le téléphone, et application mobile pour installer Likhtar par Wi-Fi. |

Le point de départ est toujours public : [le plugin d'origine sur GitHub](https://github.com/Syvyj/studios_4lampa).
Ce dépôt prend un nouveau départ avec la première version publique du lanceur.

## Autres projets de l'auteur

[![Dropyk](https://raw.githubusercontent.com/Syvyj/Syvyj/main/assets/dropyk-card.png)](https://dropyk.syvyj.dev)

**Dropyk.** Des fichiers et des liens de votre téléphone à la télé en un scan. Et [Quick Share sur Mac](https://github.com/Syvyj/dropyk-mac). [Site web](https://dropyk.syvyj.dev) · [GitHub](https://github.com/Syvyj/dropyk-android)

[![Shotleaf](https://raw.githubusercontent.com/Syvyj/Syvyj/main/assets/shotleaf-card.png)](https://shotleaf.syvyj.dev)

**Shotleaf.** Captures d'écran, historique du presse-papiers et extraits dans la barre des menus du Mac. [Site web](https://shotleaf.syvyj.dev) · [GitHub](https://github.com/Syvyj/shotleaf)

## Soutenir le projet

Likhtar est gratuit et le restera. S'il vous a simplifié les soirées, vous pouvez donner un coup de pouce :
[Ko-fi](https://ko-fi.com/syvyj) · [Buy Me a Coffee](https://buymeacoffee.com/syvyj) ·
[Cagnotte Monobank](https://send.monobank.ua/jar/5juJPj142b). Ces mêmes liens figurent sur le
[site web](https://likhtar.syvyj.dev/#support) et, sous forme de code QR, dans *Paramètres → À propos → Soutenir l'auteur*.

## Crédits

- Données et images des films et séries : [TMDB](https://www.themoviedb.org). Ce produit utilise l'API TMDB,
  mais n'est ni approuvé ni certifié par TMDB. Disponibilité sur les plateformes : JustWatch, via TMDB.
- Météo : [Open-Meteo](https://open-meteo.com) (CC BY 4.0).
- Jaquettes et captures d'écran des jeux : [libretro-thumbnails](https://github.com/libretro-thumbnails). Les noms Boosteroid,
  Xbox, GeForce NOW et PlayStation ainsi que les icônes de leurs applications appartiennent à leurs propriétaires et servent uniquement de liens vers leurs applications.
- Le client ADB intégré à l'appareil, qui permet de faire de Likhtar votre écran d'accueil, est adapté de
  [Free My TV](https://github.com/simbasjungles/free-my-tv) (MIT).
- Polices : Manrope, JetBrains Mono, Oswald (SIL OFL 1.1).
- Chaque composant tiers et sa licence sont répertoriés dans l'application sous *Paramètres → À propos* et dans
  [NOTICE.md](NOTICE.md).

## Licence

Copyright © 2026 Syvyj. Likhtar Home est un logiciel libre sous [licence publique générale GNU v3.0](LICENSE).

Le nom « Likhtar Home » et le logo en forme de lanterne ne sont pas couverts par la GPL. Vous pouvez créer un fork du code, mais merci de lui donner un nom et une icône propres, afin de permettre à chacun de le distinguer de l'original.

Créé en Ukraine, pour les salons du monde entier. Répertorié dans le [CleanYourTV Showcase](https://github.com/Gathin23/cleanyourtv/blob/main/SHOWCASE.md).
