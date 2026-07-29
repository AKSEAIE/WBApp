package com.example.tbd.RequestDTOS.Object;

import com.example.tbd.enums.Category;
import com.example.tbd.enums.Condition;

public class PostObjectCreationRequest extends ObjectCreationRequest{
    private Condition condition = null;
    private boolean messagingAllowed = false;
    public PostObjectCreationRequest(String name, Double price, Category category, int quantity, String description, String location, String image, Condition condition) {
        super(name, price, category, quantity, description, location, image);
        this.condition = condition;
    }

   

    
    public Condition getCondition() {
        return condition;
    }

    public void setCondition(Condition condition) {
        this.condition = condition;
    }

    public boolean isMessagingAllowed() {
        return messagingAllowed;
    }

    public void setMessagingAllowed(boolean messagingAllowed) {
        this.messagingAllowed = messagingAllowed;
    }
    
    
    
}
