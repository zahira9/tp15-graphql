package ma.uca.mlia.graphql;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.graphql.tester.AutoConfigureHttpGraphQlTester;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.graphql.test.tester.HttpGraphQlTester;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureHttpGraphQlTester
class CatalogueGraphqlTest {

    @Autowired
    private HttpGraphQlTester graphQl;

    @Test
    void listerLesLivresSansAuteur() {
        graphQl.document("{ livres { id titre annee } }")
                .execute()
                .path("livres")
                .entityList(Map.class)
                .hasSize(4);
    }

    @Test
    void demanderLivreParId() {
        graphQl.document("query($id: ID!) { livre(id: $id) { titre annee } }")
                .variable("id", "3")
                .execute()
                .path("livre.titre").entity(String.class).isEqualTo("Le Petit Prince");
    }

    @Test
    void champAuteurResoluALaDemande() {
        graphQl.document("{ livres { titre auteur { nom pays } } }")
                .execute()
                .path("livres[0].auteur.nom").entity(String.class).isEqualTo("Victor Hugo");
    }

    @Test
    void filtreParArgument() {
        // catalogue : 1862, 1973, 1943, 1831 -> apres 1900 : 1973, 1943
        graphQl.document("{ livresApres(annee: 1900) { titre } }")
                .execute()
                .path("livresApres").entityList(Map.class).hasSize(2);
    }

    @Test
    void relationInverseAuteurVersLivres() {
        graphQl.document("{ auteurs { nom livres { titre } } }")
                .execute()
                .path("auteurs[0].livres").entityList(Map.class).hasSize(2);
    }

    @Test
    void champInexistantRefuseParLeSchema() {
        graphQl.document("{ livres { editeur } }")
                .execute()
                .errors()
                .satisfy(errors -> assertThat(errors).isNotEmpty());
    }
}
