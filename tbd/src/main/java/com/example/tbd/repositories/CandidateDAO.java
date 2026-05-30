package com.example.tbd.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.tbd.extra.CandidateStatus;
import com.example.tbd.models.Candidate;

public interface CandidateDAO extends JpaRepository<Candidate, Long>{

    Optional<Candidate> findByCandidateId(Long candidateId);

    List<Candidate> findByListingId(Long listingId);

    List<Candidate> findByStatus(CandidateStatus status);


    @Query("SELECT c FROM Candidate c WHERE c.name LIKE name%")
    List<Candidate> findByName(@Param("name") String name);

    int updateCandidateStatus(Long candidateId, CandidateStatus cStatus);


}
