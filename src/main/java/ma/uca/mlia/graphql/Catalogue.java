package ma.uca.mlia.graphql;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

// Donnees en memoire : suffisant pour illustrer GraphQL.
public final class Catalogue {

    private static final Map<Long, Auteur> AUTEURS = new ConcurrentHashMap<>();
    private static final Map<Long, Livre> LIVRES = new ConcurrentHashMap<>();

    static {
        AUTEURS.put(1L, new Auteur(1L, "Victor Hugo", "France"));
        AUTEURS.put(2L, new Auteur(2L, "Mohamed Choukri", "Maroc"));
        AUTEURS.put(3L, new Auteur(3L, "Saint-Exupery", "France"));

        LIVRES.put(1L, new Livre(1L, "Les Miserables", 1862, 1L));
        LIVRES.put(2L, new Livre(2L, "Le Pain nu", 1973, 2L));
        LIVRES.put(3L, new Livre(3L, "Le Petit Prince", 1943, 3L));
        LIVRES.put(4L, new Livre(4L, "Notre-Dame de Paris", 1831, 1L));
    }

    private Catalogue() {
    }

    public static List<Livre> tousLesLivres() {
        return LIVRES.values().stream().sorted((a, b) -> Long.compare(a.id(), b.id())).toList();
    }

    public static List<Auteur> tousLesAuteurs() {
        return AUTEURS.values().stream().sorted((a, b) -> Long.compare(a.id(), b.id())).toList();
    }

    public static Livre livre(Long id) {
        return LIVRES.get(id);
    }

    public static Auteur auteur(Long id) {
        return AUTEURS.get(id);
    }

    public static List<Livre> livresDe(Long auteurId) {
        return LIVRES.values().stream().filter(l -> l.auteurId().equals(auteurId)).toList();
    }

    public static Auteur auteurDe(Long id) {
        return AUTEURS.get(id);
    }

    public static List<Livre> livresApres(int annee) {
        return LIVRES.values().stream().filter(l -> l.annee() > annee)
                .sorted((a, b) -> Integer.compare(a.annee(), b.annee()))
                .collect(Collectors.toList());
    }
}
