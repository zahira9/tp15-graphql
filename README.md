# TP 15 — Service GraphQL avec Spring Boot

Catalogue livres/auteurs exposé en GraphQL : schéma déclaratif, résolveurs à la demande,
arguments et variables, relation bidirectionnelle.

📄 **Rapport : [docs/RAPPORT-TP15.md](docs/RAPPORT-TP15.md)**

## Aperçu

![Requêtes GraphQL](docs/screenshots/tp15-requetes.png)

## Lancer

```powershell
mvn clean verify          # 6 tests
java -jar target/tp15-graphql.jar
```

Endpoint : `POST http://localhost:8099/graphql`

```bash
curl -X POST http://localhost:8099/graphql -H "Content-Type: application/json" \
  --data-binary '{"query":"{ livres { titre auteur { nom } } }"}'
```

## Schéma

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

## Points clés

- `@QueryMapping`, `@SchemaMapping`, `@Argument` (spring-graphql)
- résolution **à la demande** : `Livre.auteur` n'est calculé que s'il est demandé
- variables GraphQL (`query($a: Int!)`) au lieu de concaténer des chaînes
- un champ absent du schéma produit une **erreur GraphQL**, pas un 404
- test : `HttpGraphQlTester` nécessite `spring-boot-starter-webflux` en portée test
- piège à retenir : le résolveur imbriqué introduit un risque **N+1** (DataLoader)

## Validation

```
Tests run: 6, Failures: 0, Errors: 0  →  BUILD SUCCESS
```