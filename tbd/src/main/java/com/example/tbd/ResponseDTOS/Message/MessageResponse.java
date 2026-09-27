package com.example.tbd.ResponseDTOS.Message;

import java.time.LocalDateTime;

public class MessageResponse {

    private Long messageId;
    private Long senderId;
    private String senderFirstName;
    private String text;
    private LocalDateTime timeStamp;

    public MessageResponse(Long messageId, Long senderId, String senderFirstName, String text, LocalDateTime timeStamp) {
        this.messageId = messageId;
        this.senderId = senderId;
        this.senderFirstName = senderFirstName;
        this.text = text;
        this.timeStamp = timeStamp;
    }

    public Long getMessageId() {
        return messageId;
    }

    public Long getSenderId() {
        return senderId;
    }

    public String getSenderFirstName() {
        return senderFirstName;
    }

    public String getText() {
        return text;
    }

    public LocalDateTime getTimeStamp() {
        return timeStamp;
    }
}
