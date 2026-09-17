package com.example.tbd.ResponseDTOS.Object;

public class ObjectCreationResponse {
    private Long objectId;
    private String name;
    private String message;

    
    public ObjectCreationResponse(Long objectId, String name, String message) {
        this.objectId = objectId;
        this.name = name;
        this.message = message;
    }
    public Long getObjectId() {
        return objectId;
    }
    public void setObjectId(Long objectId) {
        this.objectId = objectId;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public String getMessage() {
        return message;
    }
    public void setMessage(String message) {
        this.message = message;
    }
    
    
}
