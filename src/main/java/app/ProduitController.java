package app;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.Optional;

public class ProduitController {

    // ----- Éléments liés au FXML (fx:id) -----
    @FXML private TableView<Produit> tableProduits;
    @FXML private TableColumn<Produit, Integer> colId;
    @FXML private TableColumn<Produit, String> colProductName;
    @FXML private TableColumn<Produit, Float> colPrix;

    @FXML private TextField champId;
    @FXML private TextField champProductName;
    @FXML private TextField champPrix;

    @FXML private Button btnAjouter;
    @FXML private Button btnModifier;
    @FXML private Button btnSupprimer;
    @FXML private Label message;

    // ----- Logique métier existante (JDBC) -----
    private final Traitment traitment = new Traitment();
    private final ObservableList<Produit> produits = FXCollections.observableArrayList();

    /** Appelée automatiquement par JavaFX après le chargement du FXML. */
    @FXML
    private void initialize() {
        // Chaque colonne lit un getter de Produit : getIdproduit(), getProductName(), getPrix()
        colId.setCellValueFactory(new PropertyValueFactory<>("idproduit"));
        colProductName.setCellValueFactory(new PropertyValueFactory<>("productName"));
        colPrix.setCellValueFactory(new PropertyValueFactory<>("prix"));

        tableProduits.setItems(produits);

        // Quand on sélectionne une ligne, on remplit le formulaire
        tableProduits.getSelectionModel().selectedItemProperty().addListener((obs, ancien, p) -> {
            if (p != null) {
                champId.setText(String.valueOf(p.getIdproduit()));
                champProductName.setText(p.getProductName());
                champPrix.setText(String.valueOf(p.getPrix()));
            }
            majEtatBoutons();
        });

        majEtatBoutons();
        rafraichir();
        if (!traitment.isConnected()) {
            erreur("Connexion à la base MySQL impossible (voir la console).");
        } else if (!traitment.synchroniserFichier()) {
            erreurEnregistrement("Impossible de synchroniser produits.csv (voir la console).");
        }
    }

    // ----- Actions des boutons (onAction="#...") -----

    @FXML
    private void onAjouter() {
        Integer id = lireId();
        String productName = champProductName.getText().trim();
        Float prix = lirePrix();
        if (id == null || prix == null || !productNameValide(productName)) {
            return;
        }
        if (traitment.getProduitById(id) != null) {
            erreur("Un produit avec l'ID " + id + " existe déjà.");
            return;
        }
        if (traitment.createProduit(new Produit(id, productName, prix))) {
            succes("Produit ajouté.");
            rafraichir();
            vider();
        } else {
            erreurEnregistrement("Échec de l'ajout (voir la console).");
        }
    }

    @FXML
    private void onModifier() {
        Produit selection = tableProduits.getSelectionModel().getSelectedItem();
        if (selection == null) {
            erreur("Sélectionnez d'abord un produit dans le tableau.");
            return;
        }
        String productName = champProductName.getText().trim();
        Float prix = lirePrix();
        if (prix == null || !productNameValide(productName)) {
            return;
        }
        // L'ID ne change pas : on modifie le produit sélectionné
        Produit modifie = new Produit(selection.getIdproduit(), productName, prix);
        if (traitment.updateProduit(modifie)) {
            succes("Produit modifié.");
            rafraichir();
            vider();
        } else {
            erreurEnregistrement("Échec de la modification (voir la console).");
        }
    }

    @FXML
    private void onSupprimer() {
        Produit selection = tableProduits.getSelectionModel().getSelectedItem();
        if (selection == null) {
            erreur("Sélectionnez d'abord un produit dans le tableau.");
            return;
        }
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                "Supprimer « " + selection.getProductName() + " » ?",
                ButtonType.YES, ButtonType.NO);
        confirmation.setHeaderText(null);
        confirmation.setTitle("Confirmation");
        Optional<ButtonType> choix = confirmation.showAndWait();

        if (choix.isPresent() && choix.get() == ButtonType.YES) {
            if (traitment.deleteProduit(selection.getIdproduit())) {
                succes("Produit supprimé.");
                rafraichir();
                vider();
            } else {
                erreurEnregistrement("Échec de la suppression (voir la console).");
            }
        }
    }

    @FXML
    private void onVider() {
        vider();
        message.setText("");
    }

    // ----- Méthodes utilitaires -----

    private void rafraichir() {
        produits.setAll(traitment.getAllProduits());
    }

    private void vider() {
        tableProduits.getSelectionModel().clearSelection();
        champId.clear();
        champProductName.clear();
        champPrix.clear();
        majEtatBoutons();
    }

    /** Ajouter : seulement sans sélection. Modifier/Supprimer : seulement avec une sélection. */
    private void majEtatBoutons() {
        boolean aSelection = tableProduits.getSelectionModel().getSelectedItem() != null;
        btnAjouter.setDisable(aSelection);
        btnModifier.setDisable(!aSelection);
        btnSupprimer.setDisable(!aSelection);
        champId.setDisable(aSelection); // l'ID n'est pas modifiable
    }

    private Integer lireId() {
        String texte = champId.getText().trim();
        if (texte.isEmpty()) {
            erreur("Veuillez saisir l'ID.");
            return null;
        }
        try {
            return Integer.parseInt(texte);
        } catch (NumberFormatException e) {
            erreur("L'ID doit être un nombre entier.");
            return null;
        }
    }

    private Float lirePrix() {
        String texte = champPrix.getText().trim().replace(',', '.');
        if (texte.isEmpty()) {
            erreur("Veuillez saisir le prix.");
            return null;
        }
        try {
            float prix = Float.parseFloat(texte);
            if (prix < 0) {
                erreur("Le prix ne peut pas être négatif.");
                return null;
            }
            return prix;
        } catch (NumberFormatException e) {
            erreur("Le prix doit être un nombre (ex : 80.5).");
            return null;
        }
    }

    private boolean productNameValide(String productName) {
        if (productName.isEmpty()) {
            erreur("Veuillez saisir le nom du produit.");
            return false;
        }
        return true;
    }

    private void succes(String texte) {
        afficher(texte, "succes");
    }

    private void erreur(String texte) {
        afficher(texte, "erreur");
    }

    private void erreurEnregistrement(String texte) {
        if (traitment.aErreurFichier()) {
            erreur("Impossible d'écrire dans produits.csv. Fermez-le dans Excel, puis réessayez.");
        } else {
            erreur(texte);
        }
    }

    private void afficher(String texte, String styleClasse) {
        message.getStyleClass().removeAll("succes", "erreur");
        message.getStyleClass().add(styleClasse);
        message.setText(texte);
    }
}
