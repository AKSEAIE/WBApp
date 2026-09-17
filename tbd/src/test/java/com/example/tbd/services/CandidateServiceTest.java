package com.example.tbd.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.example.tbd.enums.CandidateStatus;
import com.example.tbd.mappers.CandidateMapper;
import com.example.tbd.models.Candidate;
import com.example.tbd.models.PostListing;
import com.example.tbd.models.User;
import com.example.tbd.repositories.CandidateDAO;

@ExtendWith(MockitoExtension.class)
class CandidateServiceTest {

    @Mock
    private CandidateDAO candidateDAO;
    @Mock
    private ListingService listingService;
    @Mock
    private UserService userService;
    @Mock
    private CandidateMapper candidateMapper;

    private CandidateService candidateService;

    private User owner;
    private User stranger;
    private PostListing listing;

    @BeforeEach
    void setUp() {
        candidateService = new CandidateService(candidateDAO, listingService, userService, candidateMapper);

        owner = new User();
        ReflectionTestUtils.setField(owner, "userId", 1L);

        stranger = new User();
        ReflectionTestUtils.setField(stranger, "userId", 2L);

        listing = new PostListing();
        listing.setListingsUser(owner);
    }

    @Test
    void createCandidate_blocksOwnerFromExpressingInterestInOwnListing() {
        when(listingService.findByListingId(50L)).thenReturn(listing);
        when(userService.findByUserId(1L)).thenReturn(owner);

        assertThatThrownBy(() -> candidateService.createCandidate(50L, 1L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("own listing");
    }

    @Test
    void createCandidate_blocksDuplicateCandidate() {
        when(listingService.findByListingId(50L)).thenReturn(listing);
        when(userService.findByUserId(2L)).thenReturn(stranger);
        when(candidateDAO.findCandidateByListingIdAndUserId(50L, 2L)).thenReturn(Optional.of(new Candidate()));

        assertThatThrownBy(() -> candidateService.createCandidate(50L, 2L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Already a candidate");
    }

    @Test
    void createCandidate_createsCandidateForLegitimateInterest() {
        when(listingService.findByListingId(50L)).thenReturn(listing);
        when(userService.findByUserId(2L)).thenReturn(stranger);
        when(candidateDAO.findCandidateByListingIdAndUserId(50L, 2L)).thenReturn(Optional.empty());
        when(candidateDAO.save(any(Candidate.class))).thenAnswer(inv -> inv.getArgument(0));

        Candidate created = candidateService.createCandidate(50L, 2L);

        assertThat(created.getInitiator()).isEqualTo(stranger);
        assertThat(created.getOwner()).isEqualTo(owner);
    }

    @Test
    void updateCandidateStatus_rejectsNonOwner() {
        Candidate candidate = new Candidate();
        candidate.setOwner(owner);
        when(candidateDAO.findByCandidateId(7L)).thenReturn(Optional.of(candidate));

        assertThatThrownBy(() -> candidateService.updateCandidateStatus(7L, CandidateStatus.DISMISSED, 2L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Not authorized");
    }

    @Test
    void updateCandidateStatus_allowsOwnerToUpdate() {
        Candidate candidate = new Candidate();
        candidate.setOwner(owner);
        when(candidateDAO.findByCandidateId(7L)).thenReturn(Optional.of(candidate));

        candidateService.updateCandidateStatus(7L, CandidateStatus.DISMISSED, 1L);

        assertThat(candidate.getStatus()).isEqualTo(CandidateStatus.DISMISSED);
    }
}
