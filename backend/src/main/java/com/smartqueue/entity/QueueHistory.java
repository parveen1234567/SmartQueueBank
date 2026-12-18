package com.smartqueue.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "queue_history", indexes = @Index(name = "idx_history_token", columnList = "token_id"))
public class QueueHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "token_id", nullable = false)
    private Token token;

    @Enumerated(EnumType.STRING)
    @Column(name = "from_status", length = 20)
    private TokenStatus fromStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "to_status", nullable = false, length = 20)
    private TokenStatus toStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "counter_id")
    private Counter counter;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "acted_by")
    private User actedBy;

    @Column(length = 255)
    private String note;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
    public Token getToken() {
        return token;
    }

    public void setToken(Token token) {
        this.token = token;
    }
    public TokenStatus getFromStatus() {
        return fromStatus;
    }

    public void setFromStatus(TokenStatus fromStatus) {
        this.fromStatus = fromStatus;
    }
    public TokenStatus getToStatus() {
        return toStatus;
    }

    public void setToStatus(TokenStatus toStatus) {
        this.toStatus = toStatus;
    }
    public Counter getCounter() {
        return counter;
    }

    public void setCounter(Counter counter) {
        this.counter = counter;
    }
    public User getActedBy() {
        return actedBy;
    }

    public void setActedBy(User actedBy) {
        this.actedBy = actedBy;
    }
    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
