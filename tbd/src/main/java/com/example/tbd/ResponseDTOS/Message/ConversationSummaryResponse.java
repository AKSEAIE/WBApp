package com.example.tbd.ResponseDTOS.Message;

import java.time.LocalDateTime;

/**
 * One row of the messaging inbox. Carries the listing it hangs off so threads can be grouped
 * by item without a second request per conversation.
 */
public class ConversationSummaryResponse {

    private Long conversationId;
    private Long candidateId;
    private Long listingId;
    private String listingName;
    private String counterpartName;
    private String reason;
    private LocalDateTime lastMessageAt;
    private boolean unread;
    /** False once the candidate is dismissed: the thread stays readable but takes no new messages. */
    private boolean canSend;

    public ConversationSummaryResponse(Long conversationId, Long candidateId, Long listingId, String listingName,
            String counterpartName, String reason, LocalDateTime lastMessageAt, boolean unread, boolean canSend) {
        this.conversationId = conversationId;
        this.candidateId = candidateId;
        this.listingId = listingId;
        this.listingName = listingName;
        this.counterpartName = counterpartName;
        this.reason = reason;
        this.lastMessageAt = lastMessageAt;
        this.unread = unread;
        this.canSend = canSend;
    }

    public Long getConversationId() {
        return conversationId;
    }

    public Long getCandidateId() {
        return candidateId;
    }

    public Long getListingId() {
        return listingId;
    }

    public String getListingName() {
        return listingName;
    }

    public String getCounterpartName() {
        return counterpartName;
    }

    public String getReason() {
        return reason;
    }

    public LocalDateTime getLastMessageAt() {
        return lastMessageAt;
    }

    public boolean isUnread() {
        return unread;
    }

    public boolean isCanSend() {
        return canSend;
    }
}
