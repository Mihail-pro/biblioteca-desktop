package md.ceiti.biblioteca;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("main.fxml"));
        Parent root = loader.load();
        Scene scene = new Scene(root, 1000, 600);
        scene.getStylesheets().addAll(
                MainApp.class.getResource("luminoasa.css").toExternalForm(),
                MainApp.class.getResource("comun.css").toExternalForm());
        MainController ctrl =loader.getController();
        ctrl.setScene(scene);
        stage.setTitle("Biblioteca");
        stage.setScene(scene);
        stage.show();
    }
    public static void main(String[] args) { launch(args); }
}
