package lk.ijse.bidapp;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;


public class ServerUIController {
    @FXML private TextArea logArea;
    @FXML private Button startButton;
    @FXML private Button endButton;

    private ServerController serverController;

    @FXML
    private void initialize() {

    }

    @FXML
    private void handleStartServer() {
        startButton.setDisable(true);
        if (endButton != null) {
            endButton.setDisable(false);
        }
        serverController = new ServerController();
        serverController.setUiLogger(this::appendLog);
        new Thread(() -> serverController.startServer()).start();
    }

    @FXML
    private void handleEndServer() {
        if (serverController != null) {
            serverController.stopServer();
        }
        if (startButton != null) {
            startButton.setDisable(false);
        }
        if (endButton != null) {
            endButton.setDisable(true);
        }
    }

    private void appendLog(String line) {
        Platform.runLater(() -> {
            if (logArea != null) {
                logArea.appendText(line + "\n");
            }
        });
    }
}
