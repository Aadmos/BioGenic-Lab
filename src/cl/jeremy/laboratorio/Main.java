package cl.jeremy.laboratorio;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/jeremy/laboratorio/main-view.fxml"));
        Scene scene = new Scene(loader.load(), 840, 520);
        scene.getStylesheets().add(getClass().getResource("/cl/jeremy/laboratorio/css/styles.css").toExternalForm());
        stage.setTitle("BioGenic Lab - Gestión de Muestras");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
// main es el motor de java fx para que sirva el css