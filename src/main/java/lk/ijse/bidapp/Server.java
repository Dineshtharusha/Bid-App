package lk.ijse.bidapp;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Server extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        var resource = getClass().getResource("/lk/ijse/bidapp/server-view.fxml");
        if (resource == null) {
            throw new RuntimeException("Could not find server-view.fxml. Check your resources folder!");
        }
        FXMLLoader fxmlLoader = new FXMLLoader(resource);
        Scene scene = new Scene(fxmlLoader.load(), 700, 500);
        stage.setTitle("Auction Server");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}