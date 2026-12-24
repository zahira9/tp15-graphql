# TP 15 — Service GraphQL avec Spring Boot

**Cours :** Architecture Microservices — API et communication entre services

**Objectif :** exposer un catalogue (livres / auteurs) en **GraphQL** : schéma déclaratif,
résolution à la demande, arguments et variables, relation bidirectionnelle.

> Le lab (168) est protégé par connexion ; ce TP s'appuie sur son titre officiel :
> **« TP 15 : Service GraphQL avec Spring Boot »**.

---

## Capture d'exécution

![Requêtes GraphQL](screenshots/tp15-requetes.png)

---

## 1. Principe : un seul endpoint, un schéma

Contrairement à REST (une URL par ressource), GraphQL expose **un POST `/graphql`** et un
**schéma** qui décrit ce qui est interrogeable. C'est le client qui choisit les champs.

```graphql
type Query {
    livres: [Livre!]!
    livre(id: ID!): Livre
    auteurs: [Auteur!]!
    livresApres(annee: Int!): [Livre!]!
}

type Livre { id: ID! titre: String! annee: Int! auteur: Auteur }
type Auteur { id: ID! nom: String! pays: String livres: [Livre!]! }
```

Dépendances :

```xml
<dependency>
  <groupId>org.springframework.boot</groupId>
  <artifactId>spring-boot-starter-graphql</artifactId>
</dependency>
```

Le fichier `src/main/resources/graphql/schema.graphqls` est chargé au démarrage.

---

## 2. Résolveurs

| Annotation | Rôle |
|---|---|
| `@QueryMapping` | lie une méthode à une opération du type `Query` |
| `@SchemaMapping(typeName=…, field=…)` | résout **un champ** d'un type (ex. `Livre.auteur`) |
| `@Argument` | récupère un argument nommé de la requête |

```java
@QueryMapping
public Livre livre(@Argument Long id) { ... }

@SchemaMapping(typeName = "Livre", field = "auteur")
public Auteur auteur(Livre livre) { return livre.auteur(); }
```

Le nom de la méthode doit correspondre au champ du schéma (sinon, préciser le nom).

---

## 3. La résolution « à la demande » (le vrai intérêt)

```
{ livres { titre annee } }              -> le resolver Livre.auteur nest PAS appele
{ livres { titre auteur { nom } } }     -> il est appele, un fois par livre
```

Sur une API REST, `GET /livres` renvoie toujours la même charge utile ; ici, le client
ne paie **que** les champs qu'il demande. C'est la réponse au sur-fetching (trop de
données) et au sous-fetching (trop d'allers-retours des clients mobiles).

### Arguments et variables

```graphql
query($a: Int!) { livresApres(annee: $a) { titre annee } }     # variables: {"a": 1900}
```

Les variables évitent de concaténer des chaînes dans la requête (et donc l'injection).

---

## 4. Vérifications

```
Tests run: 6, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Cas couverts : liste sans relation, lecture par id (variable `ID!`), champ `auteur`
résolu à la demande, filtre par argument, **relation inverse** `auteur -> livres`,
et rejet d'un champ inexistant par le schéma (erreur GraphQL, pas 404 HTTP).

Appels réels (`POST /graphql`) :

```json
{"data":{"livres":[{"titre":"Les Miserables","annee":1862,"auteur":{"nom":"Victor Hugo"}}, ...]}}
{"data":{"livresApres":[{"titre":"Le Petit Prince"},{"titre":"Le Pain nu"}]}}
```

### Piège rencontré

Le test HTTP GraphQL (`HttpGraphQlTester`) exige un `WebTestClient`, donc
**`spring-boot-starter-webflux`** même si l'application reste servie par Tomcat :
sans cette dépendance (portée `test`), Spring ne peut pas créer le bean de test
(`No qualifying bean of type WebTestClient`).

---

## 5. GraphQL ou REST ?

| Critère | GraphQL | REST |
|---|---|---|
| requêtes sur mesure | oui (le client choisit) | non (réponse fixe) |
| nombre d'allers-retours | réduit (agrégation) | souvent élevé |
| cache HTTP | difficile (POST unique) | natif (GET + CDN) |
| courbe d'apprentissage | schéma + résolveurs | intuitive |
| risque N+1 | **réel** (résolveurs imbriqués) | maîtrisé par requête |

En pratique : GraphQL pour un **BFF** (Backend For Frontend) ou un client mobile
hétérogène ; REST pour des API publiques simples et cachable.

> Le problème **N+1** est le piège majeur : `{ auteurs { livres { titre } } }` déclenche
> un résolveur `livres` par auteur. La réponse s'appelle **DataLoader** (batching) — à
> creuser si le TP est poursuivi.