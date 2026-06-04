package com.example.tbd.ResponseDTOS.Object;

import java.util.List;

import com.example.tbd.enums.Category;
import com.example.tbd.enums.Condition;
import com.example.tbd.models.ObjectImage;
import com.example.tbd.models.User;

public class DetailedPostObjectInfoResponse extends DetailedObjectInfoResponse{
    
    public DetailedPostObjectInfoResponse(String name, Double price, Category category, int quantity, String description, String location, String image, User user, List<ObjectImage> images) {
        super(name, price, category, quantity, description, location, image, user, images);
    }
    private Condition condition;
    private boolean messagingAllowed;
    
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
