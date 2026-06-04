package com.example.tbd.ResponseDTOS.Object;

import java.util.List;

import com.example.tbd.enums.Category;
import com.example.tbd.models.ObjectImage;
import com.example.tbd.models.User;

public class DetailedRequestObjectInfoResponse extends DetailedObjectInfoResponse{

    public DetailedRequestObjectInfoResponse(String name, Double price, Category category, int quantity, String description, String location, String image, User user, List<ObjectImage> images) {
        super(name, price, category, quantity, description, location, image, user, images);
    }
    

}
