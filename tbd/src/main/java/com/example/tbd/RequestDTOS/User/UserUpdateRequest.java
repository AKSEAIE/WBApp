package com.example.tbd.RequestDTOS.User;

import com.example.tbd.enums.UserLocation;

public class UserUpdateRequest {
    private String firstName;
    private String lastName;
    private UserLocation location;

    public UserUpdateRequest(String firstName, String lastName, UserLocation location){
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

    public UserLocation getLocation() {
        return location;
    }

    public void setLocation(UserLocation location) {
        this.location = location;
    }

    
}
