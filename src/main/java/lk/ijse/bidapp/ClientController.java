package lk.ijse.bidapp;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;


public class ClientController {
    @FXML private VBox mainContainer;
    @FXML private Label usernameLabel;
    @FXML private Label itemNameLabel;
    @FXML private Label startingPriceLabel;
    @FXML private Label currentHighestBidLabel;
    @FXML private TextArea bidHistoryArea;
    @FXML private TextField bidAmountField;
    @FXML private Button placeBidButton;
    @FXML private Button disconnectButton;
    

    @FXML private TextField usernameTextField;
    @FXML private Button joinButton;
    @FXML private VBox joinPanel;
    @FXML private VBox auctionPanel;
    
    private ClientConnection clientConnection;
    private String currentUsername;
    private boolean auctionEnded = false;

    public void initialize() {

        if (joinPanel != null) {
            joinPanel.setVisible(true);
            joinPanel.setManaged(true);
        }
        if (auctionPanel != null) {
            auctionPanel.setVisible(false);
            auctionPanel.setManaged(false);
        }
        
        clientConnection = new ClientConnection(this);
        

    }


    @FXML
    private void handleJoin() {
        String username = usernameTextField.getText().trim();
        String serverIP = "localhost";
        
        if (username.isEmpty()) {
            showError("Please enter a username!");
            return;
        }
        
        currentUsername = username;
        

        new Thread(() -> {
            if (clientConnection.connect(serverIP, 6000, username)) {
                Platform.runLater(this::switchToAuctionView);
            }
        }).start();
    }


    private void switchToAuctionView() {
        if (joinPanel != null) {
            joinPanel.setVisible(false);
            joinPanel.setManaged(false);
        }
        if (auctionPanel != null) {
            auctionPanel.setVisible(true);
            auctionPanel.setManaged(true);
        }
        
        if (usernameLabel != null) {
            usernameLabel.setText("Logged in as: " + currentUsername);
        }
    }


    @FXML
    private void handlePlaceBid() {
        if (auctionEnded) {
            showError("Auction has ended!");
            return;
        }
        
        String bidText = bidAmountField.getText().trim();
        if (bidText.isEmpty()) {
            showError("Please enter a bid amount!");
            return;
        }
        
        try {
            double bidAmount = Double.parseDouble(bidText);
            if (bidAmount <= 0) {
                showError("Bid amount must be positive!");
                return;
            }
            clientConnection.placeBid(bidAmount);
            bidAmountField.clear();
        } catch (NumberFormatException e) {
            showError("Please enter a valid number!");
        }
    }


    @FXML
    private void handleDisconnect() {
        clientConnection.disconnect();
        Platform.runLater(() -> {
            if (joinPanel != null) {
                joinPanel.setVisible(true);
                joinPanel.setManaged(true);
            }
            if (auctionPanel != null) {
                auctionPanel.setVisible(false);
                auctionPanel.setManaged(false);
            }
        });
    }


    public void updateAuctionState(AuctionState state) {
        Platform.runLater(() -> {
            if (itemNameLabel != null) {
                itemNameLabel.setText("Item: " + state.getItemName());
            }
            if (startingPriceLabel != null) {
                startingPriceLabel.setText("Starting Price: $" + state.getStartingPrice());
            }
            if (currentHighestBidLabel != null) {
                currentHighestBidLabel.setText("Current Highest Bid: $" + state.getCurrentHighestBid() + 
                                              " by " + state.getCurrentHighestBidder());
            }
        });
    }


    public void addBidLog(String message) {
        Platform.runLater(() -> {
            if (bidHistoryArea != null) {
                bidHistoryArea.appendText(message + "\n");
            }
        });
    }


    public void showAuctionEnd(String winner, String message) {
        auctionEnded = true;
        Platform.runLater(() -> {
            if (placeBidButton != null) {
                placeBidButton.setDisable(true);
            }
            if (bidAmountField != null) {
                bidAmountField.setDisable(true);
            }
            
            if (bidHistoryArea != null) {
                bidHistoryArea.appendText("\n========================================\n");
                bidHistoryArea.appendText("[AUCTION ENDED]\n");
                if (winner != null && !winner.isEmpty()) {
                    bidHistoryArea.appendText("WINNER: " + winner + "\n");
                } else {
                    bidHistoryArea.appendText("No bids were placed.\n");
                }
                bidHistoryArea.appendText("========================================\n");
            }
            
            showAlert("Auction Ended", message);
        });
    }


    public void showError(String message) {
        Platform.runLater(() -> {
            if (bidHistoryArea != null) {
                bidHistoryArea.appendText("[ERROR] " + message + "\n");
            }
            showAlert("Error", message);
        });
    }


    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}