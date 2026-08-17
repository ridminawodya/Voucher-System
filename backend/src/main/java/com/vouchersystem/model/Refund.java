package com.vouchersystem.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "refunds")
public class Refund {

    @Id
    private String id;

    private String voucherId;
    private double amount;
    private RefundTrigger trigger;
    private Instant issuedAt = Instant.now();

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getVoucherId() { return voucherId; }
    public void setVoucherId(String voucherId) { this.voucherId = voucherId; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public RefundTrigger getTrigger() { return trigger; }
    public void setTrigger(RefundTrigger trigger) { this.trigger = trigger; }

    public Instant getIssuedAt() { return issuedAt; }
    public void setIssuedAt(Instant issuedAt) { this.issuedAt = issuedAt; }
}
