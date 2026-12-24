package ma.uca.mlia.graphql;

public record Livre(Long id, String titre, int annee, Long auteurId) {
    public Auteur auteur() {
        return Catalogue.auteurDe(auteurId);
    }
}
