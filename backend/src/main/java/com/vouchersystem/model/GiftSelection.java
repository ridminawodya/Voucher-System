package com.vouchersystem.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "gift_selections")
public class GiftSelection {

    @Id
    private String id;

    private String voucherId;
    private List<LineItem> lineItems = new ArrayList<>();
    private Instant finalizedAt;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getVoucherId() { return voucherId; }
    public void setVoucherId(String voucherId) { this.voucherId = voucherId; }

    public List<LineItem> getLineItems() { return lineItems; }
    public void setLineItems(List<LineItem> lineItems) { this.lineItems = lineItems; }

    public Instant getFinalizedAt() { return finalizedAt; }
    public void setFinalizedAt(Instant finalizedAt) { this.finalizedAt = finalizedAt; }

    public double getRunningTotal() {
        return lineItems.stream().mapToDouble(LineItem::getSubtotal).sum();
    }
}
