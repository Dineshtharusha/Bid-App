package lk.ijse.bidapp;

import java.io.Serializable;


public class Message implements Serializable {
    private static final long serialVersionUID = 1L;
    
    public enum MessageType {
        CONNECT,
        BID,
        BID_ACCEPTED,
        BID_REJECTED,
        UPDATE_STATE,
        AUCTION_END,
        DISCONNECT
    }
    
    private MessageType type;
    private String username;
    private double bidAmount;
    private String content;      // For messages, error descriptions
    private AuctionState auctionState;  // For state updates
    
    private Message() {}
    

    public static Message createUserMessage(MessageType type, String username) {
        Message msg = new Message();
        msg.type = type;
        msg.username = username;
        return msg;
    }
    

    public static Message createBidMessage(String username, double bidAmount) {
        Message msg = new Message();
        msg.type = MessageType.BID;
        msg.username = username;
        msg.bidAmount = bidAmount;
        return msg;
    }
    

    public static Message createResponseMessage(MessageType type, String content) {
        Message msg = new Message();
        msg.type = type;
        msg.content = content;
        return msg;
    }

    public static Message createStateUpdateMessage(AuctionState state) {
        Message msg = new Message();
        msg.type = MessageType.UPDATE_STATE;
        msg.auctionState = state;
        return msg;
    }

    public Message(MessageType type, String username) {
        this.type = type;
        this.username = username;
    }
    
    public Message(MessageType type, String username, double bidAmount) {
        this.type = type;
        this.username = username;
        this.bidAmount = bidAmount;
    }
    
    public Message(MessageType type, AuctionState state) {
        this.type = type;
        this.auctionState = state;
    }
    
    public MessageType getType() {
        return type;
    }
    
    public String getUsername() {
        return username;
    }
    
    public double getBidAmount() {
        return bidAmount;
    }
    
    public String getContent() {
        return content;
    }
    
    public AuctionState getAuctionState() {
        return auctionState;
    }
    
    public void setContent(String content) {
        this.content = content;
    }
}


