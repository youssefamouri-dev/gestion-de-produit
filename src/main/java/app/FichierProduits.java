package app;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;

final class FichierProduits {

    private static final Path FICHIER = Path.of("produits.csv").toAbsolutePath();

    private FichierProduits() {
    }

    static void ecrire(List<Produit> produits) throws IOException {
        Path temporaire = Files.createTempFile(FICHIER.getParent(), ".produits-", ".tmp");
        try {
            try (BufferedWriter sortie = Files.newBufferedWriter(temporaire, StandardCharsets.UTF_8)) {
                sortie.write("idproduit,productName,prix\r\n");
                for (Produit produit : produits) {
                    String productName = produit.getProductName();
                    sortie.write(Integer.toString(produit.getIdproduit()));
                    sortie.write(",\"");
                    sortie.write(productName == null ? "" : productName.replace("\"", "\"\""));
                    sortie.write("\",");
                    sortie.write(Float.toString(produit.getPrix()));
                    sortie.write("\r\n");
                }
            }
            Files.move(temporaire, FICHIER, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporaire);
        }
    }
}
