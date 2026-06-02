package com.example.tbd.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.tbd.enums.CandidateStatus;
import com.example.tbd.models.Candidate;
import com.example.tbd.repositories.CandidateDAO;
import com.example.tbd.utilities.Validation;

import jakarta.transaction.Transactional;

@Transactional
@Service
public class CandidateService {

    private CandidateDAO candidateDAO;

    @Autowired
    public CandidateService(CandidateDAO candidateDAO){
        this.candidateDAO = candidateDAO;
    }

    public List<Candidate> findByStatus(CandidateStatus status){
        return this.candidateDAO.findByStatus(status);
    }

    public List<Candidate> findByName(String name){
        if(!Validation.nameValidation(name)){
            throw new RuntimeException("Incorrect name format");
        }
        return this.candidateDAO.findByName(name);
    }

    public void updateCandidateStatus(Long candidateId, CandidateStatus cStatus){
        Candidate requestedCandidate = this.candidateDAO.findByCandidateId(candidateId).orElseThrow(()-> new RuntimeException("Candidate not found"));

        requestedCandidate.setStatus(cStatus);

        this.candidateDAO.save(requestedCandidate);

    }

}
