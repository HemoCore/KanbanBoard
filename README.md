# KanbanBoard

## Équipe

- Anes
- Olfa
- Xavier

## Commandes

Prérequis : JDK 17+ et Maven.

| Commande | Effet |
|---|---|
| `mvn compile` | Compile le code |
| `mvn test` | Lance les tests |
| `mvn spring-boot:run` | Démarre l'application (scénario `DemoKanban` + console H2) |
| `mvn package` | Compile, teste et crée le jar `target/kanban-board-1.0.0.jar` |
| `mvn clean package` | Supprime `target/` et recompile tout |

Les données sont stockées dans `data/` : supprimer ce dossier (application arrêtée) remet la base à zéro, et les données de démonstration seront recréées au prochain démarrage.

## Questions du TP1

### Q1. Pourquoi un record pour Utilisateur mais pas pour Tache ?

Un record est adapté à Utilisateur car ses informations (id, nom et email) n'ont pas besoin d'être modifiées après sa création.

Le record permet également de générer automatiquement le constructeur, les accesseurs, equals(), hashCode() et toString().

En revanche, Tache est une classe mutable, car son statut, sa priorité, son utilisateur assigné et ses étiquettes peuvent évoluer. Une classe classique est donc plus adaptée.

### Q2. Que se passerait-il dans un HashSet de Tache si equals() utilisait aussi le statut, et qu'on changeait le statut d'une tâche après l'avoir ajoutée ?
Si equals() et hashCode() utilisaient le statut, un changement de statut pourrait modifier le hashCode() de la tâche.

Le HashSet chercherait alors la tâche dans un autre seau (bucket), alors qu'elle serait toujours rangée dans son seau initial. Les méthodes contains() et remove() pourraient donc ne plus retrouver la tâche.

C'est pourquoi on utilise uniquement l'identifiant (id) dans equals() et hashCode(), car il est immuable. Ainsi, même si le statut change, le hashCode() reste identique et le HashSet peut toujours retrouver la tâche.

### Q3. Pourquoi getTaches() ne renvoie-t-il pas directement la liste interne ?

Pour respecter le principe d'encapsulation.

Si getTaches() renvoyait directement la liste interne, une personne pourrait ajouter ou supprimer des tâches sans passer par les méthodes ajouterTache() et retirerTache().

Cela permettrait notamment de contourner la vérification des doublons.

Une liste non modifiable ou une copie permet de protéger la liste interne du projet.

### Q4. Pourquoi la borne T extends Identifiable<ID> est-elle nécessaire dans InMemoryRepository ?

La borne T extends Identifiable<ID> garantit que chaque entité possède la méthode getId(). Sans cette borne, le compilateur ne pourrait pas autoriser l'appel à entite.getId() dans le repository.

### Q5. Pourquoi Predicate<? super T> plutôt que Predicate<T> ? Donnez un exemple d'appel qui ne compilerait pas sans le joker.

Predicate<? super T> permet d'accepter un prédicat de type T ou d'un de ses supertypes, contrairement à Predicate<T> qui accepte uniquement un prédicat de type T. Cela rend la méthode plus flexible

**Exemple :**

```text
Predicate<Object> nonNull = o -> o != null;

repoTaches.findAll(nonNull);
```

Cet appel compile avec Predicate<? super T>, mais pas avec Predicate<T>.

## Console H2

Une fois l'application démarrée, accéder à :

http://localhost:8080/h2-console

Paramètres de connexion :

| Paramètre | Valeur |
|---|---|
| Driver Class | `org.h2.Driver` |
| JDBC URL | `jdbc:h2:file:./data/kanban` |
| User Name | `sa` |
| Password | Vide |

Cliquer sur **Connect**.

## Schéma des tables

```text
UTILISATEUR                    PROJET
├── ID (PK)                    ├── ID (PK)
├── NOM                        └── NOM (UNIQUE)
└── EMAIL (UNIQUE)                     │
        │                              │ 1:N
        │ 1:N                          │
        ▼                              ▼
TACHE
├── ID (PK)
├── TITRE
├── DESCRIPTION
├── PRIORITE
├── STATUT
├── ECHEANCE
├── ASSIGNE_ID (FK → UTILISATEUR.ID)
└── PROJET_ID  (FK → PROJET.ID)
        │
        │ 1:N
        ▼
TACHE_ETIQUETTES                COMMENTAIRE
├── TACHE_ID (FK → TACHE.ID)    ├── ID (PK)
└── ETIQUETTE                   ├── DATE
                                ├── TEXTE
                                ├── TACHE_ID  (FK → TACHE.ID)       ← TACHE 1:N COMMENTAIRE
                                └── AUTEUR_ID (FK → UTILISATEUR.ID) ← UTILISATEUR 1:N COMMENTAIRE

CHANGEMENT_STATUT                                                    ← TACHE 1:N CHANGEMENT_STATUT
├── ID (PK)
├── ANCIEN_STATUT
├── NOUVEAU_STATUT
├── DATE
└── TACHE_ID (FK → TACHE.ID)
```

### Relation Projet ↔ Tache (US-5)

- `Tache.projet` est annoté `@ManyToOne` + `@JoinColumn(name = "projet_id")` : c'est le **côté propriétaire**, celui qui porte la clé étrangère.
- `Projet.taches` est annoté `@OneToMany(mappedBy = "projet", cascade = CascadeType.REMOVE, orphanRemoval = true)` : c'est le **côté inverse**. Grâce à la cascade, **supprimer un projet supprime ses tâches**.
- `Projet.ajouterTache(tache)` met à jour les deux côtés de la relation en une seule fois, pour qu'ils restent cohérents en mémoire.
- Les tâches d'un projet sont listées par la requête dérivée `TacheRepository.findByProjetId`.

### Commentaires (US-6)

- `Commentaire` a deux `@ManyToOne` obligatoires : `tache` (colonne `tache_id`) et `auteur` (colonne `auteur_id`, un `Utilisateur`). La date est fixée à la création.
- `Tache.commentaires` est le côté inverse : `@OneToMany(mappedBy = "tache", cascade = CascadeType.REMOVE, orphanRemoval = true)`. **Supprimer une tâche supprime ses commentaires** (et donc supprimer un projet supprime aussi les commentaires de ses tâches).
- Les commentaires d'une tâche sont listés du plus ancien au plus récent par la requête dérivée `CommentaireRepository.findByTacheIdOrderByDateAsc`.

### Historique des changements de statut (US-8)

- `ChangementStatut` est une entité horodatée : `ancienStatut` et `nouveauStatut` (`@Enumerated(STRING)`), `date` (`LocalDateTime`) et un `@ManyToOne` obligatoire vers `tache` (colonne `tache_id`).
- Le changement est enregistré dans `TacheService.changerStatut`, annoté `@Transactional` : la tâche et son historique sont enregistrés ensemble. Une transition refusée n'est pas enregistrée (l'exception est levée avant), et un statut inchangé non plus.
- `Tache.historique` est le côté inverse : `@OneToMany(mappedBy = "tache", cascade = CascadeType.REMOVE, orphanRemoval = true)`. **Supprimer une tâche (ou son projet) supprime son historique.**
- L'historique d'une tâche est lu par la requête dérivée `ChangementStatutRepository.findByTacheIdOrderByDateAscIdAsc` (le tri par id départage deux changements au même instant).
- Visible dans `DemoKanban` (section US-8) et dans le menu console (choix 5).

### Limite de tâches en cours (US-10)

- La limite est réglée dans `application.properties` : `kanban.wip.limite-par-personne=3`. Elle est injectée dans `TacheService` par le constructeur (`@Value`).
- Elle est vérifiée par la requête dérivée `TacheRepository.countByAssigneIdAndStatut(utilisateurId, EN_COURS)` :
  - quand une tâche assignée passe `EN_COURS` (`changerStatut`) ;
  - quand une tâche déjà `EN_COURS` est assignée à une autre personne (`assigner`).
- Au-delà de la limite, l'exception métier `LimiteEnCoursAtteinteException` est levée. Une tâche sans personne assignée n'est pas limitée.

### US-11 — Tri et pagination des tâches

- Utilisation de `Sort` et `Pageable` de Spring Data JPA pour effectuer le tri et la pagination directement en base de données.
- Mise en place du design pattern **Strategy** avec l'interface `StrategieTri` et quatre stratégies :
    - `TriParPriorite` : priorité décroissante, échéance croissante (dates nulles à la fin), puis identifiant.
    - `TriParTitre` : ordre alphabétique des titres.
    - `TriParEcheance` : échéance croissante, dates nulles à la fin, puis identifiant.
    - `TriParStatut` : tri par statut, puis par titre.
- Utilisation de l'annotation Hibernate `@Formula` pour calculer le poids des priorités sans ajouter de colonne physique en base.
- Conservation de l'ordre naturel des tâches défini par le `Comparator` Java.
- Pagination combinable avec les différentes stratégies de tri.
- Démonstration des quatre tris et du parcours de toutes les pages dans `DemoKanban`.

**Choix de conception :** le pattern Strategy permet de choisir ou d'ajouter une stratégie de tri sans modifier la logique de `TacheService`. L'annotation Hibernate `@Formula` permet de reproduire l'ordre naturel des priorités directement en base, tout en restant compatible avec Sort et Pageable, sans ajouter de colonne physique.

### US-13 — Tests automatiques des repositories

- Mise en place de tests d'intégration avec JUnit 5, AssertJ et `@DataJpaTest`.
- Utilisation d'une base H2 en mémoire pour isoler les tests de la base de données de l'application.
- Couverture des quatre repositories :
  - `TacheRepositoryTest` : requêtes dérivées, recherche multicritère JPQL, statistiques, tri et pagination.
  - `UtilisateurRepositoryTest` : recherche et existence par email, sans distinction de casse.
  - `ProjetRepositoryTest` : recherche et existence par nom, sans distinction de casse.
  - `CommentaireRepositoryTest` : recherche par tâche, tri chronologique et comptage des commentaires.
- Utilisation de `@BeforeEach` pour préparer les données de test.
- Annulation automatique des transactions après chaque test.

**Choix de conception :** injection de `java.time.Clock` dans les services `CommentaireService`, `TacheService` et `StatistiquesService` afin de maîtriser la dépendance au temps et de faciliter les tests déterministes. Les entités et les classes métier reçoivent directement les dates nécessaires à leurs traitements.

**Exécution des tests :**

```bash
mvn clean test
```

La suite comprend 30 tests d'intégration répartis dans les quatre classes de test.

### Bonus — Optimisation du chargement avec `@EntityGraph`

**Problème identifié :** lors de l'affichage de toutes les tâches, Hibernate exécutait plusieurs requêtes supplémentaires pour charger les utilisateurs assignés, le projet et les étiquettes. Le problème N+1 était particulièrement visible lors du chargement des étiquettes.

**Solution :** redéfinition de la méthode `findAll(Sort sort)` dans `TacheRepository` avec l'annotation `@EntityGraph(attributePaths = {"assigne", "projet", "etiquettes"})`.

Hibernate récupère désormais les tâches et leurs associations dans une seule requête SQL utilisant des jointures `LEFT JOIN`.

**Résultats :** comparaison effectuée sur les mêmes cinq tâches avec `spring.jpa.show-sql=true`.

| Requêtes SQL | Avant | Après |
|---|---:|---:|
| Chargement des tâches | 1 | 1 |
| Chargement des utilisateurs | 2 | 0 |
| Chargement du projet | 1 | 0 |
| Chargement des étiquettes | 5 | 0 |
| **Total** | **9** | **1** |

**Gain :** réduction de 88,9 % du nombre de requêtes SQL, avec conservation du résultat et de l'ordre de tri.

**Choix de conception :** l'optimisation cible uniquement la méthode `findAll(Sort sort)` afin de ne pas perturber la pagination de l'US-11. Aucune modification des entités ni des règles métier n'est nécessaire.

### US-7 — Menu console

Après la démonstration, un menu (`config/MenuConsole`) permet de piloter le Kanban au clavier :

| Choix | Action |
|---|---|
| 1 | Lister les tâches |
| 2 | Créer une tâche (titre, description, priorité, échéance, étiquettes) |
| 3 | Faire avancer une tâche (id puis nouveau statut) |
| 4 | Rechercher des tâches (statut, priorité, personne, mot, étiquette : tous facultatifs) |
| 5 | Historique des changements de statut d'une tâche (US-8) |
| 6 | Assigner une tâche à une personne (la limite WIP de l'US-10 s'applique) |
| 0 | Quitter |

- Les erreurs métier (`KanbanException`) et les saisies invalides (nombre, statut, date) s'affichent sous la forme `Refuse : ...`, puis le menu revient : le programme ne s'arrête pas.
- Le menu ne contient aucune règle métier : il lit la saisie et appelle `TacheService`.
- `@Order` fait passer la démonstration (`DemoKanban`, ordre 1) avant le menu (ordre 2).
- Le menu est activé par `kanban.menu.actif=true` dans `application.properties`. Avec `false`, seule la démonstration s'exécute.

### US-12 — Base PostgreSQL avec Docker

H2 reste la base **par défaut** : `mvn spring-boot:run` fonctionne sans Docker. PostgreSQL s'active avec le profil Spring `postgres`.

| Fichier | Rôle |
|---|---|
| `docker-compose.yml` | Conteneur `kanban-postgres` (image `postgres:16`, base/utilisateur/mot de passe `kanban`), données gardées dans le volume `kanban-pgdata` |
| `application-postgres.properties` | Complète `application.properties` : URL `jdbc:postgresql://localhost:5434/kanban`, console H2 désactivée |
| `pom.xml` | Pilote JDBC `org.postgresql:postgresql` (scope `runtime`) |

**Lancer :**

```bash
docker compose up -d                                        # démarre PostgreSQL
mvn spring-boot:run "-Dspring-boot.run.profiles=postgres"   # ou : java -jar target/kanban-board-1.0.0.jar --spring.profiles.active=postgres
```

**Voir les tables :**

```bash
docker exec -it kanban-postgres psql -U kanban -d kanban -c "\dt"
```

**Arrêter :** `docker compose down` (les données sont conservées) ; `docker compose down -v` supprime aussi le volume et remet la base à zéro.

**Choix de conception :**
- Le port **5434** est utilisé sur la machine pour ne pas entrer en conflit avec un PostgreSQL déjà installé sur 5432.
- Le code n'a pas changé : JPQL, requêtes dérivées, `@Formula` et `@EntityGraph` fonctionnent sur les deux bases. Hibernate choisit le dialecte selon l'URL, et `ddl-auto=update` crée les tables PostgreSQL au premier lancement.
- La démonstration produit exactement la même sortie sur H2 et sur PostgreSQL (tris, pagination et recherches compris).
- Les tests `@DataJpaTest` (US-13) restent sur H2 en mémoire.
