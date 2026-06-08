package com.example.tbd.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.tbd.enums.CandidateStatus;
import com.example.tbd.models.Candidate;

public interface CandidateDAO extends JpaRepository<Candidate, Long>{

    Optional<Candidate> findByCandidateId(Long candidateId);

    List<Candidate> findByStatus(CandidateStatus status);

    List<Candidate> findByListing_ListingId(Long listingId);

    @Query("SELECT c FROM Candidate c WHERE c.initiator.name LIKE CONCAT('%', :name ,'%'")
    List<Candidate> findByName(@Param("name") String name);


    @Query("UPDATE Candidate c SET c.Status = DISMISSED WHERE c.candidateListing.listingId != :listingId")
    int updateAllStatusToDismissedByListingId(@Param("id")Long listingId);

    @Query("SELECT c FROM Candidate c WHERE c.candidateListing.listingId = :listingId AND c.candidateListing.listingsUser.userId = :initiator")
    Optional<Candidate> findCandidateByListingIdAndUserId(@Param("listingId ")Long listingId , @Param("initiator")Long userId);



}
