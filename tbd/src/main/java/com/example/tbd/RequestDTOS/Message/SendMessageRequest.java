package com.example.tbd.RequestDTOS.Message;

public class SendMessageRequest {

    /** Required only on the message that opens the thread; ignored afterwards. */
    private String reason;
    private String text;

    public SendMessageRequest(String reason, String text) {
        this.reason = reason;
        this.text = text;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }
}
