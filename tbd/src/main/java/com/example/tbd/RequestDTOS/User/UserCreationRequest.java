package com.example.tbd.RequestDTOS.User;


public class UserCreationRequest {
    private String firstName;
    private String lastName;
    private String email;
    private String googleSubjectIdentifier;
    


    public UserCreationRequest(String firstName, String lastName, String email, String googleSubjectIdentifier){
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.googleSubjectIdentifier =googleSubjectIdentifier;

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

    public String getGoogleSubjectIdentifier() {
        return googleSubjectIdentifier;
    }

    public void setGoogleSubjectIdentifier(String googleSubjectIdentifier) {
        this.googleSubjectIdentifier = googleSubjectIdentifier;
    }

    
    
}
