package com.example.tbd.ResponseDTOS.User;

import com.example.tbd.enums.UserLocation;

public class UserNameResponse {
    private Long userId;
    private String firstName;
    private String lastName;
    private UserLocation location;

    public UserNameResponse(Long userId, String firstName, String lastName, UserLocation location){
        this.userId = userId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.location = location;
    }

    public String getFirstName() {
        return firstName;
    }
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }
    public String getLastName() {
        return lastName;
    }
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public UserLocation getLocation() {
        return location;
    }

    public void setLocation(UserLocation location) {
        this.location = location;
    }

    
}
