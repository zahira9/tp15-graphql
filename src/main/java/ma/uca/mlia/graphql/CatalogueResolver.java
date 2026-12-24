package ma.uca.mlia.graphql;

import java.util.List;

import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

/**
 * TP 15 - resolvers GraphQL.
 *
 * @QueryMapping     : une operation de lecture du schema (Query)
 * @SchemaMapping    : un champ d'un type GraphQL (ici Livre.auteur, resolu
 *                     a la demande uniquement si le client le demande)
 * @Argument         : un parametre nomme dans la requete GraphQL
 *
 * Aucune URL n'est declaree : le client choisit les champs qu'il veut.
 */
@Controller
public class CatalogueResolver {

    @QueryMapping
    public List<Livre> livres() {
        return Catalogue.tousLesLivres();
    }

    @QueryMapping
    public Livre livre(@Argument Long id) {
        return Catalogue.livre(id);
    }

    @QueryMapping
    public List<Auteur> auteurs() {
        return Catalogue.tousLesAuteurs();
    }

    @QueryMapping
    public List<Livre> livresApres(@Argument int annee) {
        return Catalogue.livresApres(annee);
    }

    // resolution paresseuse : ce code n'est execute que si le client demande "auteur"
    @SchemaMapping(typeName = "Livre", field = "auteur")
    public Auteur auteur(Livre livre) {
        return livre.auteur();
    }
}
