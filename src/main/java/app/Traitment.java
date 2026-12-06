package app;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class Traitment {

    private Connection cnx;
    private static final String INSERT_PRODUIT =
            "INSERT INTO produit(idproduit, description, prix) VALUES(?,?,?)";
    private static final String SELECT_ALL_PRODUITS =
            "SELECT * FROM produit";
    private static final String SELECT_PRODUIT_BY_ID =
            "SELECT * FROM produit WHERE idproduit=?";
    private static final String UPDATE_PRODUIT =
            "UPDATE produit SET description=?, prix=? WHERE idproduit=?";
    private static final String DELETE_PRODUIT =
            "DELETE FROM produit WHERE idproduit=?";
    public Traitment() {
        try {
            cnx = new Connexion().getInstance();
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
    public boolean isConnected() {
        return cnx != null;
    }

    public boolean createProduit(Produit p) {
        if (cnx == null) return false;

        try {
            PreparedStatement pd =
                    cnx.prepareStatement(INSERT_PRODUIT);

            pd.setInt(1, p.getIdproduit());
            pd.setString(2, p.getDesc());
            pd.setFloat(3, p.getPrix());

            pd.executeUpdate();

            return true;

        } catch (SQLException e) {
            System.out.println(e.getMessage());
            return false;
        }
    }


    public ArrayList<Produit> getAllProduits() {

        ArrayList<Produit> liste = new ArrayList<>();
        if (cnx == null) return liste;

        try {

            PreparedStatement pd =
                    cnx.prepareStatement(SELECT_ALL_PRODUITS);

            ResultSet rs = pd.executeQuery();

            while (rs.next()) {

                Produit p = new Produit(
                        rs.getInt("idproduit"),
                        rs.getString("description"),
                        rs.getFloat("prix")
                );

                liste.add(p);
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return liste;
    }


    public Produit getProduitById(int id) {

        Produit p = null;
        if (cnx == null) return p;

        try {

            PreparedStatement pd =
                    cnx.prepareStatement(SELECT_PRODUIT_BY_ID);

            pd.setInt(1, id);

            ResultSet rs = pd.executeQuery();

            if (rs.next()) {

                p = new Produit(
                        rs.getInt("idproduit"),
                        rs.getString("description"),
                        rs.getFloat("prix")
                );
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return p;
    }


    public boolean updateProduit(Produit p) {
        if (cnx == null) return false;

        try {

            PreparedStatement pd =
                    cnx.prepareStatement(UPDATE_PRODUIT);

            pd.setString(1, p.getDesc());
            pd.setFloat(2, p.getPrix());
            pd.setInt(3, p.getIdproduit());

            pd.executeUpdate();

            return true;

        } catch (SQLException e) {
            System.out.println(e.getMessage());
            return false;
        }
    }


    public boolean deleteProduit(int id) {
        if (cnx == null) return false;

        try {

            PreparedStatement pd =
                    cnx.prepareStatement(DELETE_PRODUIT);

            pd.setInt(1, id);

            pd.executeUpdate();

            return true;

        } catch (SQLException e) {
            System.out.println(e.getMessage());
            return false;
        }
    }
}