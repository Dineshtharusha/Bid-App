package lk.ijse.bidapp;

import java.io.*;
import java.net.Socket;


public class ClientConnection {
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private String username;
    private ClientController controller;
    private volatile boolean connected = false;

    public ClientConnection(ClientController controller) {
        this.controller = controller;
    }


    public boolean connect(String serverIP, int port, String username) {
        try {
            this.username = username;
            socket = new Socket(serverIP, port);
            
            out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();
            in = new ObjectInputStream(socket.getInputStream());
            
            connected = true;
            

            Message connectMsg = new Message(Message.MessageType.CONNECT, username);
            sendMessage(connectMsg);
            

            new Thread(this::listenForMessages).start();
            
            return true;
        } catch (IOException e) {
            controller.showError("Cannot connect to server: " + e.getMessage());
            return false;
        }
    }


    public void placeBid(double amount) {
        if (!connected) {
            controller.showError("Not connected to server!");
            return;
        }
        try {
            Message bidMsg = new Message(Message.MessageType.BID, username, amount);
            sendMessage(bidMsg);
        } catch (Exception e) {
            controller.showError("Error placing bid: " + e.getMessage());
        }
    }


    private synchronized void sendMessage(Message msg) {
        try {
            out.writeObject(msg);
            out.reset();
            out.flush();
        } catch (IOException e) {
            controller.showError("Error sending message: " + e.getMessage());
            connected = false;
        }
    }


    private void listenForMessages() {
        try {
            while (connected) {
                Message msg = (Message) in.readObject();
                handleMessage(msg);
            }
        } catch (EOFException e) {

            controller.showError("Server disconnected");
        } catch (IOException | ClassNotFoundException e) {
            if (connected) {
                controller.showError("Connection error: " + e.getMessage());
            }
        }
    }


    private void handleMessage(Message msg) {
        switch (msg.getType()) {
            case UPDATE_STATE:
                AuctionState state = msg.getAuctionState();
                controller.updateAuctionState(state);
                break;
                
            case BID_ACCEPTED:
                controller.addBidLog(username + " placed bid: " + msg.getContent());
                break;
                
            case BID_REJECTED:
                controller.addBidLog("BID REJECTED: " + msg.getContent());
                break;
                
            case AUCTION_END:
                controller.showAuctionEnd(msg.getContent(), msg.getContent());
                connected = false;
                break;
                
            case CONNECT:
            case BID:
            case DISCONNECT:

                break;
        }
    }


    public void disconnect() {
        if (connected) {
            try {
                Message disconnectMsg = new Message(Message.MessageType.DISCONNECT, username);
                sendMessage(disconnectMsg);
                connected = false;
                socket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public boolean isConnected() {
        return connected;
    }

    public String getUsername() {
        return username;
    }
}
