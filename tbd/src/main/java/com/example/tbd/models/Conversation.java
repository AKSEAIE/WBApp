package com.example.tbd.models;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

/**
 * A thread between the two people on a Candidate. Created lazily on the first message,
 * so a candidate that nobody messaged has no row here.
 */
@Entity
@Table(name="conversations")
public class Conversation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long conversationId;

    @OneToOne
    @JoinColumn(name="candidate_id", nullable=false, unique=true)
    private Candidate candidate;

    /** Why the thread was opened — asked for once, before the first message. */
    @Column(length=200, nullable=false)
    private String reason;

    @Column(nullable=false)
    private LocalDateTime dateCreated;

    /** Denormalised so the inbox can sort without touching the messages table. */
    @Column(nullable=false)
    private LocalDateTime lastMessageAt;

    private LocalDateTime initiatorLastReadAt;

    private LocalDateTime ownerLastReadAt;

    @OneToMany(mappedBy="conversation", cascade=CascadeType.ALL, orphanRemoval=true)
    private List<Message> messages;

    public Conversation(){}

    public Long getConversationId() {
        return conversationId;
    }

    public Candidate getCandidate() {
        return candidate;
    }

    public void setCandidate(Candidate candidate) {
        this.candidate = candidate;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public LocalDateTime getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(LocalDateTime dateCreated) {
        this.dateCreated = dateCreated;
    }

    public LocalDateTime getLastMessageAt() {
        return lastMessageAt;
    }

    public void setLastMessageAt(LocalDateTime lastMessageAt) {
        this.lastMessageAt = lastMessageAt;
    }

    public LocalDateTime getInitiatorLastReadAt() {
        return initiatorLastReadAt;
    }

    public void setInitiatorLastReadAt(LocalDateTime initiatorLastReadAt) {
        this.initiatorLastReadAt = initiatorLastReadAt;
    }

    public LocalDateTime getOwnerLastReadAt() {
        return ownerLastReadAt;
    }

    public void setOwnerLastReadAt(LocalDateTime ownerLastReadAt) {
        this.ownerLastReadAt = ownerLastReadAt;
    }

    public List<Message> getMessages() {
        return messages;
    }

    public void setMessages(List<Message> messages) {
        this.messages = messages;
    }
}
