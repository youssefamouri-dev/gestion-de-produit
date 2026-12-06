package app;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

public class Traitment {

    private static final String INSERT_PRODUIT =
            "INSERT INTO produit(idproduit, productName, prix) VALUES(?,?,?)";
    private static final String SELECT_ALL_PRODUITS =
            "SELECT idproduit, productName, prix FROM produit ORDER BY idproduit";
    private static final String SELECT_PRODUIT_BY_ID =
            "SELECT idproduit, productName, prix FROM produit WHERE idproduit=?";
    private static final String UPDATE_PRODUIT =
            "UPDATE produit SET productName=?, prix=? WHERE idproduit=?";
    private static final String DELETE_PRODUIT =
            "DELETE FROM produit WHERE idproduit=?";
    private static final String VERROU_EXPORT =
            "SELECT GET_LOCK('Stock_conn.produit.csv', 5)";

    private final Connection cnx = new Connexion().getInstance();
    private boolean erreurFichier;

    public boolean isConnected() {
        return cnx != null;
    }

    public boolean aErreurFichier() {
        return erreurFichier;
    }

    public boolean synchroniserFichier() {
        erreurFichier = false;
        try (Connection connexion = ouvrirConnexionExport()) {
            FichierProduits.ecrire(lireProduits(connexion));
            return true;
        } catch (SQLException | IOException e) {
            erreurFichier = e instanceof IOException;
            System.err.println(e.getMessage());
            return false;
        }
    }

    public boolean createProduit(Produit p) {
        return modifierEtExporter(INSERT_PRODUIT, requete -> {
            requete.setInt(1, p.getIdproduit());
            requete.setString(2, p.getProductName());
            requete.setFloat(3, p.getPrix());
        });
    }

    public ArrayList<Produit> getAllProduits() {
        if (cnx == null) {
            return new ArrayList<>();
        }
        try {
            return lireProduits(cnx);
        } catch (SQLException e) {
            System.err.println(e.getMessage());
            return new ArrayList<>();
        }
    }

    public Produit getProduitById(int id) {
        if (cnx == null) {
            return null;
        }
        try (PreparedStatement requete = cnx.prepareStatement(SELECT_PRODUIT_BY_ID)) {
            requete.setInt(1, id);
            try (ResultSet resultat = requete.executeQuery()) {
                return resultat.next() ? lireProduit(resultat) : null;
            }
        } catch (SQLException e) {
            System.err.println(e.getMessage());
            return null;
        }
    }

    public boolean updateProduit(Produit p) {
        return modifierEtExporter(UPDATE_PRODUIT, requete -> {
            requete.setString(1, p.getProductName());
            requete.setFloat(2, p.getPrix());
            requete.setInt(3, p.getIdproduit());
        });
    }

    public boolean deleteProduit(int id) {
        return modifierEtExporter(DELETE_PRODUIT, requete -> requete.setInt(1, id));
    }

    private boolean modifierEtExporter(String sql, Parametres parametres) {
        erreurFichier = false;
        try (Connection connexion = ouvrirConnexionExport()) {
            connexion.setAutoCommit(false);
            boolean fichierPublie = false;
            try {
                try (PreparedStatement requete = connexion.prepareStatement(sql)) {
                    parametres.appliquer(requete);
                    if (requete.executeUpdate() == 0) {
                        connexion.rollback();
                        return false;
                    }
                }

                FichierProduits.ecrire(lireProduits(connexion));
                fichierPublie = true;
                connexion.commit();
                return true;
            } catch (SQLException | IOException e) {
                try {
                    connexion.rollback();
                    if (fichierPublie) {
                        FichierProduits.ecrire(lireProduits(connexion));
                    }
                } catch (SQLException | IOException restauration) {
                    e.addSuppressed(restauration);
                }
                throw e;
            }
        } catch (SQLException | IOException e) {
            erreurFichier = e instanceof IOException;
            System.err.println("Impossible de mettre à jour MySQL et produits.csv.");
            e.printStackTrace(System.err);
            return false;
        }
    }

    private static Connection ouvrirConnexionExport() throws SQLException {
        Connection connexion = new Connexion().getInstance();
        if (connexion == null) {
            throw new SQLException("Connexion à la base MySQL impossible.");
        }

        // La fermeture de cette connexion libère le verrou MySQL.
        try (Statement requete = connexion.createStatement();
                ResultSet resultat = requete.executeQuery(VERROU_EXPORT)) {
            if (!resultat.next() || resultat.getInt(1) != 1) {
                throw new SQLException("Le fichier des produits est en cours de mise à jour.");
            }
        } catch (SQLException e) {
            try {
                connexion.close();
            } catch (SQLException fermeture) {
                e.addSuppressed(fermeture);
            }
            throw e;
        }
        return connexion;
    }

    private static ArrayList<Produit> lireProduits(Connection connexion) throws SQLException {
        ArrayList<Produit> produits = new ArrayList<>();
        try (PreparedStatement requete = connexion.prepareStatement(SELECT_ALL_PRODUITS);
                ResultSet resultat = requete.executeQuery()) {
            while (resultat.next()) {
                produits.add(lireProduit(resultat));
            }
        }
        return produits;
    }

    private static Produit lireProduit(ResultSet resultat) throws SQLException {
        return new Produit(
                resultat.getInt("idproduit"),
                resultat.getString("productName"),
                resultat.getFloat("prix")
        );
    }

    @FunctionalInterface
    private interface Parametres {
        void appliquer(PreparedStatement requete) throws SQLException;
    }
}
