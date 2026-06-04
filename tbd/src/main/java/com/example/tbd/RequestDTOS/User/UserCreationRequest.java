package com.example.tbd.RequestDTOS.User;

import com.example.tbd.enums.UserLocation;

public class UserCreationRequest {
    private String firstName;
    private String lastName;
    private String email;
    private UserLocation location;


    public UserCreationRequest(String firstName, String lastName, String email, UserLocation location){
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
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
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public UserLocation getLocation() {
        return location;
    }
    public void setLocation(UserLocation location) {
        this.location = location;
    }

    
    
}
