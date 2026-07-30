package com.finance.frauddetection.model;
import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Transaction {
    private int id;
    @JsonProperty("customerId")
    @JsonAlias("customer_id")
    private int customerId;
    private BigDecimal amount;
    @JsonProperty("txnCountry")
    @JsonAlias("txn_country")
    private String txnCountry;
    @JsonProperty("txnTimestamp")
    @JsonAlias({"txn_timestamp", "txn_timeStamp"})
    private LocalDateTime txnTimestamp;
    private String status;

    public Transaction() {}

    public Transaction(int id, int customerId, BigDecimal amount, String txnCountry,
                       LocalDateTime txnTimestamp, String status) {
        this.id = id;
        this.customerId = customerId;
        this.amount = amount;
        this.txnCountry = txnCountry;
        this.txnTimestamp = txnTimestamp;
        this.status = status;
    }

    public Transaction(int id, int customerId, BigDecimal amount, String txnCountry, LocalDateTime txnTimeStamp) {
        this(id, customerId, amount, txnCountry, txnTimeStamp, null);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getTxnCountry() { return txnCountry; }
    public void setTxnCountry(String txnCountry) { this.txnCountry = txnCountry; }
    public LocalDateTime getTxnTimestamp() { return txnTimestamp; }
    public void setTxnTimestamp(LocalDateTime txnTimestamp) { this.txnTimestamp = txnTimestamp; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}