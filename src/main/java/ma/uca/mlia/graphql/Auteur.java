package ma.uca.mlia.graphql;

import java.util.List;

public record Auteur(Long id, String nom, String pays) {
    public List<Livre> livres() {
        return Catalogue.livresDe(id);
    }
}
