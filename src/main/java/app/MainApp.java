package app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * A small starter JavaFX app: type your name, click "Say hello", and a counter
 * goes up.
 *
 * Structure of every JavaFX app:
 * Stage (the window) -> Scene (the content) -> root layout (VBox, HBox, ...) ->
 * controls
 */
public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        // 1. Charger la vue (FXML) : le contrôleur est indiqué dans le fichier
        FXMLLoader loader = new FXMLLoader(getClass().getResource("produits.fxml"));
        Parent root = loader.load();

        // 2. Créer la Scene et lui attacher la feuille CSS
        Scene scene = new Scene(root, 760, 520);
        scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());

        // 3. Configurer et afficher la Stage (la fenêtre)
        stage.setTitle("Gestion des produits");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
