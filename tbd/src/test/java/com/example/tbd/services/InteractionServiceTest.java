package com.example.tbd.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.example.tbd.enums.Status;
import com.example.tbd.models.Candidate;
import com.example.tbd.models.Interaction;
import com.example.tbd.models.Listing;
import com.example.tbd.models.Object;
import com.example.tbd.models.PostListing;
import com.example.tbd.models.PostObject;
import com.example.tbd.models.User;
import com.example.tbd.repositories.InteractionDAO;

@ExtendWith(MockitoExtension.class)
class InteractionServiceTest {

    @Mock
    private InteractionDAO interactionDAO;
    @Mock
    private CandidateService candidateService;
    @Mock
    private ListingService listingService;
    @Mock
    private ObjectService objectService;

    private InteractionService interactionService;

    private User initiator;
    private User owner;
    private Candidate candidate;
    private Interaction interaction;

    @BeforeEach
    void setUp() {
        interactionService = new InteractionService(interactionDAO, candidateService, listingService, objectService);

        initiator = new User();
        ReflectionTestUtils.setField(initiator, "userId", 1L);

        owner = new User();
        ReflectionTestUtils.setField(owner, "userId", 2L);

        candidate = new Candidate();
        candidate.setInitiator(initiator);
        candidate.setOwner(owner);

        interaction = new Interaction();
        interaction.setCandidate(candidate);
    }

    @Test
    void confirm_rejectsUserWhoIsNotAParticipant() {
        when(interactionDAO.findByInteractionId(10L)).thenReturn(Optional.of(interaction));

        assertThatThrownBy(() -> interactionService.confirm(10L, 999L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Not authorized");

        assertThat(interaction.isInitiatorConfirmed()).isFalse();
        assertThat(interaction.isOwnerConfirmed()).isFalse();
    }

    @Test
    void confirm_setsOnlyInitiatorFlagWhenInitiatorConfirmsAlone() {
        when(interactionDAO.findByInteractionId(10L)).thenReturn(Optional.of(interaction));

        int result = interactionService.confirm(10L, 1L);

        assertThat(result).isZero();
        assertThat(interaction.isInitiatorConfirmed()).isTrue();
        assertThat(interaction.isOwnerConfirmed()).isFalse();
    }

    @Test
    void confirm_decrementsQuantityWhenBothConfirmAndQuantityAboveOne() {
        interaction.setInitiatorConfirmed(true);
        when(interactionDAO.findByInteractionId(10L)).thenReturn(Optional.of(interaction));

        PostObject object = new PostObject();
        object.setQuantity(3);
        PostListing listing = new PostListing();
        ReflectionTestUtils.setField(listing, "listingId", 5L);
        listing.setObject(object);
        candidate.setCandidateListing(listing);

        when(listingService.findByListingId(5L)).thenReturn(listing);

        int result = interactionService.confirm(10L, 2L);

        assertThat(result).isEqualTo(1);
        assertThat(interaction.isOwnerConfirmed()).isTrue();
        verify(objectService).decrementQuantity(object);
        assertThat(listing.getStatus()).isNotEqualTo(Status.INTERACTION_INACTIVE);
    }

    @Test
    void confirm_marksListingInteractionInactiveWhenBothConfirmAndQuantityIsOne() {
        interaction.setInitiatorConfirmed(true);
        when(interactionDAO.findByInteractionId(10L)).thenReturn(Optional.of(interaction));

        PostObject object = new PostObject();
        object.setQuantity(1);
        PostListing listing = new PostListing();
        ReflectionTestUtils.setField(listing, "listingId", 5L);
        listing.setObject(object);
        candidate.setCandidateListing(listing);

        when(listingService.findByListingId(5L)).thenReturn(listing);

        int result = interactionService.confirm(10L, 2L);

        assertThat(result).isEqualTo(2);
        assertThat(listing.getStatus()).isEqualTo(Status.INTERACTION_INACTIVE);
    }
}
