package ru.promo.finance.core;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public class Operation {

    private UUID id;
    private OperationType type;
    private String category;
    private double amount;
    private LocalDateTime timestamp;
    private String note;

    // Для Jackson
    public Operation() { }

    public Operation(OperationType type, String category, double amount, LocalDateTime timestamp, String note) {
        this(UUID.randomUUID(), type, category, amount, timestamp, note);
    }

    public Operation(UUID id, OperationType type, String category, double amount, LocalDateTime timestamp, String note) {
        this.id = Objects.requireNonNull(id, "id");
        this.type = Objects.requireNonNull(type, "type");
        this.category = Objects.requireNonNull(category, "category");
        this.amount = amount;
        this.timestamp = Objects.requireNonNull(timestamp, "timestamp");
        this.note = note;
    }

    public UUID getId() {
        return id;
    }

    public OperationType getType() {
        return type;
    }

    public String getCategory() {
        return category;
    }

    public double getAmount() {
        return amount;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getNote() {
        return note;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public void setType(OperationType type) {
        this.type = type;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
