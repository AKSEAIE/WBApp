package com.example.tbd.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.example.tbd.models.Candidate;

public interface CandidateDAO extends JpaRepository<Candidate, Long>{

    Optional<Candidate> findByCandidateId(Long candidateId);

    Page<Candidate> findByCandidateListing_ListingId(Long listingId, Pageable pageable);

    @Query("SELECT c FROM Candidate c WHERE c.candidateListing.listingId = :listingId AND CONCAT(c.initiator.firstName, ' ', c.initiator.lastName) LIKE CONCAT('%', :name ,'%')")
    Page<Candidate> findByName(@Param("listingId") Long listingId, @Param("name") String name, Pageable pageable);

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

    /** Erasure only: every candidacy the departing user is a party to, either side. */
    @Query("SELECT c FROM Candidate c WHERE c.initiator.userId = :userId OR c.owner.userId = :userId")
    List<Candidate> findAllByParticipant(@Param("userId") Long userId);

}
