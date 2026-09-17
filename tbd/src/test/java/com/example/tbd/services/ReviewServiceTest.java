package com.example.tbd.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.example.tbd.RequestDTOS.Review.CreateReviewRequest;
import com.example.tbd.mappers.ReviewMapper;
import com.example.tbd.models.Candidate;
import com.example.tbd.models.Interaction;
import com.example.tbd.models.Review;
import com.example.tbd.models.User;
import com.example.tbd.repositories.ReviewDAO;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    @Mock
    private ReviewDAO reviewDAO;
    @Mock
    private UserService userService;
    @Mock
    private InteractionService interactionService;
    @Mock
    private ReviewMapper reviewMapper;

    private ReviewService reviewService;

    private User initiator;
    private User owner;
    private Interaction interaction;
    private CreateReviewRequest reviewRequest;

    @BeforeEach
    void setUp() {
        reviewService = new ReviewService(reviewDAO, userService, interactionService, reviewMapper);

        initiator = new User();
        ReflectionTestUtils.setField(initiator, "userId", 1L);

        owner = new User();
        ReflectionTestUtils.setField(owner, "userId", 2L);

        Candidate candidate = new Candidate();
        candidate.setInitiator(initiator);
        candidate.setOwner(owner);

        interaction = new Interaction();
        interaction.setCandidate(candidate);
        interaction.setInitiatorConfirmed(true);
        interaction.setOwnerConfirmed(true);

        reviewRequest = new CreateReviewRequest(5, "Great trade");
    }

    @Test
    void createReview_throwsWhenInteractionNotFullyConfirmed() {
        interaction.setOwnerConfirmed(false);
        when(interactionService.findInteractionById(100L)).thenReturn(interaction);

        assertThatThrownBy(() -> reviewService.createReview(100L, 1L, reviewRequest))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("successful");
    }

    @Test
    void createReview_makesOwnerTheRevieweeWhenReviewerIsInitiator() {
        when(interactionService.findInteractionById(100L)).thenReturn(interaction);
        when(userService.findByUserId(1L)).thenReturn(initiator);
        when(reviewMapper.ReviewRequestToEntity(reviewRequest)).thenReturn(new Review());
        when(reviewDAO.save(org.mockito.ArgumentMatchers.any(Review.class))).thenAnswer(inv -> inv.getArgument(0));

        Review saved = reviewService.createReview(100L, 1L, reviewRequest);

        assertThat(saved.getReviewerUser()).isEqualTo(initiator);
        assertThat(saved.getRevieweeUser()).isEqualTo(owner);
    }

    @Test
    void createReview_makesInitiatorTheRevieweeWhenReviewerIsOwner() {
        when(interactionService.findInteractionById(100L)).thenReturn(interaction);
        when(userService.findByUserId(2L)).thenReturn(owner);
        when(reviewMapper.ReviewRequestToEntity(reviewRequest)).thenReturn(new Review());
        when(reviewDAO.save(org.mockito.ArgumentMatchers.any(Review.class))).thenAnswer(inv -> inv.getArgument(0));

        Review saved = reviewService.createReview(100L, 2L, reviewRequest);

        assertThat(saved.getReviewerUser()).isEqualTo(owner);
        assertThat(saved.getRevieweeUser()).isEqualTo(initiator);
    }

    @Test
    void createReview_rejectsReviewerWhoIsNotAParticipant() {
        User outsider = new User();
        ReflectionTestUtils.setField(outsider, "userId", 999L);

        when(interactionService.findInteractionById(100L)).thenReturn(interaction);
        when(userService.findByUserId(999L)).thenReturn(outsider);

        assertThatThrownBy(() -> reviewService.createReview(100L, 999L, reviewRequest))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Not authorized");
    }
}
