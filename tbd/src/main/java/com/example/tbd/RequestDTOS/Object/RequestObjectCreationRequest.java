package com.example.tbd.RequestDTOS.Object;

import com.example.tbd.enums.Category;

public class RequestObjectCreationRequest extends ObjectCreationRequest{

    public RequestObjectCreationRequest(String name, Double price, Category category, int quantity, String description, String location) {
        super(name, price, category, quantity, description, location);
    }
    
    
    
}


