package com.example.tbd.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.example.tbd.models.Candidate;

public interface CandidateDAO extends JpaRepository<Candidate, Long>{

    Optional<Candidate> findByCandidateId(Long candidateId);

    List<Candidate> findByCandidateListing_ListingId(Long listingId);

    @Query("SELECT c FROM Candidate c WHERE c.candidateListing.listingId = :listingId AND CONCAT(c.initiator.firstName, ' ', c.initiator.lastName) LIKE CONCAT('%', :name ,'%')")
    List<Candidate> findByName(@Param("listingId") Long listingId, @Param("name") String name);

    @Modifying
    @Query("UPDATE Candidate c SET c.status = com.example.tbd.enums.CandidateStatus.DISMISSED WHERE c.candidateListing.listingId = :listingId AND c.status =com.example.tbd.enums.CandidateStatus.PENDING")
    int updateAllStatusToDismissedByListingId(@Param("listingId")Long listingId);

    /**
     * The initiator's own candidacy on a listing. This filtered on the listing's OWNER until now,
     * so it matched nobody and the duplicate guard in CandidateService never fired - a buyer could
     * queue on the same listing repeatedly.
     */
    @Query("SELECT c FROM Candidate c WHERE c.candidateListing.listingId = :listingId AND c.initiator.userId = :initiator")
    Optional<Candidate> findCandidateByListingIdAndUserId(@Param("listingId")Long listingId , @Param("initiator")Long userId);



}
