package lk.ijse.bidapp;

import java.io.Serializable;


public class AuctionState implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String itemName;
    private double startingPrice;
    private double currentHighestBid;
    private String currentHighestBidder;
    private boolean auctionActive;
    
    public AuctionState(String itemName, double startingPrice) {
        this.itemName = itemName;
        this.startingPrice = startingPrice;
        this.currentHighestBid = startingPrice;
        this.currentHighestBidder = "No one";
        this.auctionActive = true;
    }
    
    public synchronized boolean placeBid(double bidAmount, String bidderId) {
        if (!auctionActive) {
            return false;
        }
        if (bidAmount > currentHighestBid) {
            currentHighestBid = bidAmount;
            currentHighestBidder = bidderId;
            return true;
        }
        return false;
    }
    
    public synchronized void endAuction() {
        auctionActive = false;
    }
    
    public synchronized String getItemName() {
        return itemName;
    }
    
    public synchronized double getStartingPrice() {
        return startingPrice;
    }
    
    public synchronized double getCurrentHighestBid() {
        return currentHighestBid;
    }
    
    public synchronized String getCurrentHighestBidder() {
        return currentHighestBidder;
    }
    
    public synchronized boolean isAuctionActive() {
        return auctionActive;
    }
    
    public synchronized String getWinner() {
        return currentHighestBidder.equals("No one") ? null : currentHighestBidder;
    }
    
    public synchronized double getWinningBid() {
        return currentHighestBidder.equals("No one") ? 0 : currentHighestBid;
    }
}
