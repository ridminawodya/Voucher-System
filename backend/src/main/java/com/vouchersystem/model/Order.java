package com.vouchersystem.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@Document(collection = "orders")
public class Order {

    @Id
    private String id;

    private String voucherId;
    private String selectionId;

    private List<LineItem> coreItems;
    private List<LineItem> marketplaceItems;

    private ShippingAddress shipTo;
    private OrderStatus status = OrderStatus.PACKING;
    private String trackingNumber;

    private Instant createdAt = Instant.now();

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getVoucherId() { return voucherId; }
    public void setVoucherId(String voucherId) { this.voucherId = voucherId; }

    public String getSelectionId() { return selectionId; }
    public void setSelectionId(String selectionId) { this.selectionId = selectionId; }

    public List<LineItem> getCoreItems() { return coreItems; }
    public void setCoreItems(List<LineItem> coreItems) { this.coreItems = coreItems; }

    public List<LineItem> getMarketplaceItems() { return marketplaceItems; }
    public void setMarketplaceItems(List<LineItem> marketplaceItems) { this.marketplaceItems = marketplaceItems; }

    public ShippingAddress getShipTo() { return shipTo; }
    public void setShipTo(ShippingAddress shipTo) { this.shipTo = shipTo; }

    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }

    public String getTrackingNumber() { return trackingNumber; }
    public void setTrackingNumber(String trackingNumber) { this.trackingNumber = trackingNumber; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
