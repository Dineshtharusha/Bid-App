package lk.ijse.bidapp;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.function.Consumer;


public class ServerController {
    private static final int PORT = 6000;
    private ServerSocket serverSocket;
    private List<ClientHandler> clientList;
    private AuctionState auctionState;
    private boolean running = true;
    private Consumer<String> uiLogger;

    public ServerController() {
        this.clientList = new ArrayList<>();
        this.auctionState = new AuctionState("Old Car", 50000);
    }


    public void startServer() {
        try {
            serverSocket = new ServerSocket(PORT);
            logMessage("=========================================");
            logMessage("Auction Server started on port " + PORT);
            logMessage("=========================================");
            logMessage("Item: " + auctionState.getItemName());
            logMessage("Starting Price: $" + auctionState.getStartingPrice());
            logMessage("=========================================");
            

            new Thread(this::acceptConnections).start();
            

            new Thread(this::handleServerInput).start();
            
        } catch (IOException e) {
            logMessage("Error starting server: " + e.getMessage());
            e.printStackTrace();
        }
    }


    private void acceptConnections() {
        try {
            while (running) {
                Socket clientSocket = serverSocket.accept();
                ClientHandler handler = new ClientHandler(clientSocket, clientList, 
                                                         auctionState, this);
                handler.start();
            }
        } catch (IOException e) {
            if (running) {
                logMessage("Error accepting client connection: " + e.getMessage());
            }
        }
    }


    private void handleServerInput() {
        Scanner scanner = new Scanner(System.in);
        try {
            while (running) {
                String input = scanner.nextLine().trim();
                if (input.equalsIgnoreCase("END")) {
                    endAuction();
                    running = false;
                    break;
                }
            }
        } finally {
            scanner.close();
        }
    }


    private void endAuction() {
        auctionState.endAuction();
        logMessage("============================");
        logMessage("[Auction Closed]");
        
        String winner = auctionState.getWinner();
        double winningBid = auctionState.getWinningBid();
        
        if (winner != null) {
            logMessage("Winner: " + winner + " - $" + winningBid);
        } else {
            logMessage("No bids were placed.");
        }
        logMessage("=========================");
        

        synchronized (clientList) {
            for (ClientHandler client : clientList) {
                client.announceAuctionEnd();
            }
        }

        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        closeServer();
    }

    public void logMessage(String message) {
        if (uiLogger != null) {
            try {
                uiLogger.accept(message);
                return;
            } catch (Exception ignored) {

            }
        }
        System.out.println(message);
    }

    public void setUiLogger(Consumer<String> logger) {
        this.uiLogger = logger;
    }

    private void closeServer() {
        running = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        logMessage("Server stopped.");
    }

    public void stopServer() {
        if (running) {
            endAuction();
        } else {
            closeServer();
        }
    }

    public static void main(String[] args) {
        ServerController server = new ServerController();
        server.startServer();
    }
}