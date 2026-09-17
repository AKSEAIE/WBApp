package com.example.tbd.ResponseDTOS.Object;

import java.util.List;

import com.example.tbd.ResponseDTOS.ObjectImage.ObjectImageResponse;
import com.example.tbd.ResponseDTOS.User.UserNameResponse;
import com.example.tbd.enums.Category;
import com.example.tbd.models.ObjectImage;
import com.example.tbd.models.User;

public class DetailedRequestObjectInfoResponse extends DetailedObjectInfoResponse{

    public DetailedRequestObjectInfoResponse(Long objectId, String name, Double price, Category category, int quantity, String description, String location, String image, UserNameResponse user, List<ObjectImageResponse> images) {
        super(objectId, name, price, category, quantity, description, location, image, user, images);
    }
    

}
