package com.vouchersystem.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "vouchers")
public class Voucher {

    @Id
    private String id;

    private String giverId;
    private String recipientId;
    private String recipientContact;

    private double budgetAmount;
    private double spentAmount = 0;

    private VoucherStatus status = VoucherStatus.PURCHASED;

    private ShipTo shipToDefault;
    private ShipTo shipToFinal;

    private Instant createdAt = Instant.now();
    private Instant expiresAt;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getGiverId() { return giverId; }
    public void setGiverId(String giverId) { this.giverId = giverId; }

    public String getRecipientId() { return recipientId; }
    public void setRecipientId(String recipientId) { this.recipientId = recipientId; }

    public String getRecipientContact() { return recipientContact; }
    public void setRecipientContact(String recipientContact) { this.recipientContact = recipientContact; }

    public double getBudgetAmount() { return budgetAmount; }
    public void setBudgetAmount(double budgetAmount) { this.budgetAmount = budgetAmount; }

    public double getSpentAmount() { return spentAmount; }
    public void setSpentAmount(double spentAmount) { this.spentAmount = spentAmount; }

    public VoucherStatus getStatus() { return status; }
    public void setStatus(VoucherStatus status) { this.status = status; }

    public ShipTo getShipToDefault() { return shipToDefault; }
    public void setShipToDefault(ShipTo shipToDefault) { this.shipToDefault = shipToDefault; }

    public ShipTo getShipToFinal() { return shipToFinal; }
    public void setShipToFinal(ShipTo shipToFinal) { this.shipToFinal = shipToFinal; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getExpiresAt() { return expiresAt; }
    public void setExpiresAt(Instant expiresAt) { this.expiresAt = expiresAt; }
}
