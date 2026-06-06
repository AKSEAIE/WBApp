package com.example.tbd.ResponseDTOS.Candidate;


public class CandidateResponse {
    private Long candidateId;
    private String firstName;
    private String lastName;

    

    public CandidateResponse(Long candidateId, String firstName, String lastName) {
        this.candidateId = candidateId;
        this.firstName = firstName;
        this.lastName = lastName;
    }
    public Long getCandidateId() {
        return candidateId;
    }
    public void setCandidateId(Long candidateId) {
        this.candidateId = candidateId;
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

    
}
