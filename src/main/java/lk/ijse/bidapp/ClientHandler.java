package lk.ijse.bidapp;

import java.io.*;
import java.net.Socket;
import java.util.List;


public class ClientHandler extends Thread {
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private String username;
    private List<ClientHandler> clientList;
    private AuctionState auctionState;
    private ServerController serverController;
    private volatile boolean connected = true;

    public ClientHandler(Socket socket, List<ClientHandler> clientList, 
                        AuctionState auctionState, ServerController serverController) {
        this.socket = socket;
        this.clientList = clientList;
        this.auctionState = auctionState;
        this.serverController = serverController;
    }

    @Override
    public void run() {
        try {
            out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();
            in = new ObjectInputStream(socket.getInputStream());

            Message connectMsg = (Message) in.readObject();
            if (connectMsg.getType() == Message.MessageType.CONNECT) {
                username = connectMsg.getUsername();
                
                synchronized (clientList) {
                    clientList.add(this);
                }

                serverController.logMessage("Client connected: " + username);
                

                sendMessage(new Message(Message.MessageType.UPDATE_STATE, auctionState));
                broadcastStateUpdate();
            }


            while (connected) {
                try {
                    Message msg = (Message) in.readObject();
                    
                    if (msg.getType() == Message.MessageType.BID) {
                        handleBid(msg);
                    } else if (msg.getType() == Message.MessageType.DISCONNECT) {
                        break;
                    }
                } catch (EOFException e) {
                    break;
                }
            }

        } catch (IOException | ClassNotFoundException e) {
            serverController.logMessage("Error handling client " + username + ": " + e.getMessage());
        } finally {
            disconnect();
        }
    }


    private void handleBid(Message bidMsg) {
        double bidAmount = bidMsg.getBidAmount();
        
        if (!auctionState.isAuctionActive()) {
            Message response = new Message(Message.MessageType.BID_REJECTED, 
                                          "Auction has ended!");
            sendMessage(response);
            return;
        }
        
        if (auctionState.placeBid(bidAmount, username)) {
            serverController.logMessage("Bid accepted - " + username + ": " + bidAmount + " (new high)");
            Message acceptMsg = new Message(Message.MessageType.BID_ACCEPTED,
                                           "Your bid of " + bidAmount + " was accepted!");
            sendMessage(acceptMsg);
            

            broadcastStateUpdate();
        } else {

            serverController.logMessage("Bid rejected - " + username + ": " + bidAmount + " (too low)");
            
            Message rejectMsg = new Message(Message.MessageType.BID_REJECTED, 
                                           "Your bid of " + bidAmount + " is too low. Current highest: " 
                                           + auctionState.getCurrentHighestBid());
            sendMessage(rejectMsg);
        }
    }


    private synchronized void sendMessage(Message msg) {
        try {
            out.writeObject(msg);
            out.reset();
            out.flush();
        } catch (IOException e) {
            serverController.logMessage("Error sending message to " + username + ": " + e.getMessage());
            connected = false;
        }
    }


    private void broadcastStateUpdate() {
        Message updateMsg = new Message(Message.MessageType.UPDATE_STATE, auctionState);
        synchronized (clientList) {
            for (ClientHandler client : clientList) {
                client.sendMessage(updateMsg);
            }
        }
    }


    public void announceAuctionEnd() {
        String winner = auctionState.getWinner();
        double winningBid = auctionState.getWinningBid();
        String announcement = winner != null ? 
            "Auction Closed! Winner: " + winner + " - $" + winningBid :
            "Auction Closed! No bids placed.";
        
        Message endMsg = new Message(Message.MessageType.AUCTION_END, announcement);
        endMsg.setContent(winner);
        sendMessage(endMsg);
    }

    /**
     * Disconnect this client
     */
    private void disconnect() {
        connected = false;
        try {
            synchronized (clientList) {
                clientList.remove(this);
            }
            socket.close();
            serverController.logMessage("Client disconnected: " + username);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public String getUsername() {
        return username;
    }
}
