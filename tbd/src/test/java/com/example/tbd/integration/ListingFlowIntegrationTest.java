package com.example.tbd.integration;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import com.example.tbd.models.Candidate;
import com.example.tbd.models.Interaction;
import com.example.tbd.models.User;
import com.example.tbd.repositories.CandidateDAO;
import com.example.tbd.repositories.InteractionDAO;
import com.example.tbd.repositories.ListingDAO;
import com.example.tbd.repositories.ReviewDAO;
import com.example.tbd.repositories.UserDAO;
import com.example.tbd.services.JWTService;

import software.amazon.awssdk.services.s3.S3Client;

/**
 * Drives the candidate -> accept -> interaction -> confirm -> review chain over real HTTP
 * against a real Postgres, using real JWTs through the real security filter chain.
 */
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "spring.jpa.hibernate.ddl-auto=create-drop",
                "spring.jpa.properties.hibernate.hbm2ddl.auto=create-drop",
                "logging.level.org.hibernate.tool.schema=DEBUG",
                "logging.level.org.hibernate.SQL=DEBUG"
        })
@AutoConfigureTestRestTemplate
@Testcontainers
class ListingFlowIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    // Never reach Cloudflare R2 from a test.
    @MockitoBean
    S3Client s3Client;

    @Autowired
    TestRestTemplate rest;
    @Autowired
    JWTService jwtService;
    @Autowired
    UserDAO userDAO;
    @Autowired
    ListingDAO listingDAO;
    @Autowired
    CandidateDAO candidateDAO;
    @Autowired
    InteractionDAO interactionDAO;
    @Autowired
    ReviewDAO reviewDAO;

    private Long ownerId;
    private Long buyerId;
    private String ownerToken;
    private String buyerToken;

    @BeforeEach
    void seedUsers() {
        reviewDAO.deleteAll();
        interactionDAO.deleteAll();
        candidateDAO.deleteAll();
        listingDAO.deleteAll();
        userDAO.deleteAll();

        ownerId = userDAO.save(newUser("Owner", "Seller", "owner@example.com", "google-owner")).getUserId();
        buyerId = userDAO.save(newUser("Buyer", "Purchaser", "buyer@example.com", "google-buyer")).getUserId();
        ownerToken = jwtService.generateToken(ownerId);
        buyerToken = jwtService.generateToken(buyerId);
    }

    private User newUser(String first, String last, String email, String subject) {
        User user = new User();
        user.setFirstName(first);
        user.setLastName(last);
        user.setEmail(email);
        user.setGoogleSubjectIdentifier(subject);
        return user;
    }

    private HttpHeaders authHeaders(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }

    private ResponseEntity<String> send(HttpMethod method, String path, String token, Object body) {
        return rest.exchange(path, method, new HttpEntity<>(body, authHeaders(token)), String.class);
    }

    private Long createSaleListing(String name) {
        ResponseEntity<String> created = send(HttpMethod.POST, "/listing/newPostListing", ownerToken, Map.of(
                "name", name,
                "price", 100,
                "category", "OTHER",
                "quantity", 1,
                "description", "integration test listing",
                "location", "DUBAI",
                "condition", "USED",
                "messagingAllowed", false));
        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.ACCEPTED);
        return listingDAO.findAll().stream()
                .filter(listing -> listing.getObject().getName().equals(name))
                .findFirst()
                .orElseThrow()
                .getListingId();
    }

    @Test
    void candidateThroughReviewChainCompletes() {
        Long listingId = createSaleListing("chain-listing");

        // buyer puts themselves forward
        ResponseEntity<String> candidate = send(HttpMethod.POST,
                "/listing/" + listingId + "/candidate/createCandidate", buyerToken, null);
        assertThat(candidate.getStatusCode()).isEqualTo(HttpStatus.ACCEPTED);

        // owner sees the queue
        ResponseEntity<String> queue = send(HttpMethod.GET,
                "/listing/" + listingId + "/candidate", ownerToken, null);
        assertThat(queue.getStatusCode()).isEqualTo(HttpStatus.ACCEPTED);
        assertThat(queue.getBody()).contains("Buyer").contains("Purchaser");

        Long candidateId = candidateDAO.findAll().get(0).getCandidateId();

        // owner accepts -> should create an interaction
        ResponseEntity<String> accepted = send(HttpMethod.PATCH,
                "/listing/" + listingId + "/candidate/" + candidateId + "/status/accept?candidateId=" + candidateId,
                ownerToken, null);
        assertThat(accepted.getStatusCode()).isEqualTo(HttpStatus.ACCEPTED);

        List<Interaction> interactions = interactionDAO.findAll();
        assertThat(interactions).hasSize(1);
        Long interactionId = interactions.get(0).getInteractionId();

        // both sides confirm
        assertThat(send(HttpMethod.PATCH, "/interaction/" + interactionId + "/confirm", buyerToken, null)
                .getStatusCode()).isEqualTo(HttpStatus.ACCEPTED);
        assertThat(send(HttpMethod.PATCH, "/interaction/" + interactionId + "/confirm", ownerToken, null)
                .getStatusCode()).isEqualTo(HttpStatus.ACCEPTED);

        // buyer reviews the owner
        ResponseEntity<String> review = send(HttpMethod.POST,
                "/reviews/" + interactionId + "/addReview", buyerToken,
                Map.of("stars", 5, "reviewText", "Smooth handover"));
        assertThat(review.getStatusCode()).isEqualTo(HttpStatus.ACCEPTED);

        // the review shows up on the owner's profile
        ResponseEntity<String> ownerReviews = rest.getForEntity("/reviews/" + ownerId, String.class);
        assertThat(ownerReviews.getStatusCode()).isEqualTo(HttpStatus.ACCEPTED);
        assertThat(ownerReviews.getBody()).contains("Smooth handover");
    }

    @Test
    void sameBuyerCannotQueueTwiceOnOneListing() {
        Long listingId = createSaleListing("duplicate-listing");
        String path = "/listing/" + listingId + "/candidate/createCandidate";

        assertThat(send(HttpMethod.POST, path, buyerToken, null).getStatusCode())
                .isEqualTo(HttpStatus.ACCEPTED);

        ResponseEntity<String> second = send(HttpMethod.POST, path, buyerToken, null);
        assertThat(second.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(candidateDAO.findAll()).hasSize(1);
    }

    @Test
    void ownerCannotQueueOnOwnListing() {
        Long listingId = createSaleListing("own-listing");
        ResponseEntity<String> response = send(HttpMethod.POST,
                "/listing/" + listingId + "/candidate/createCandidate", ownerToken, null);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void dismissedCandidateIsNotAccepted() {
        Long listingId = createSaleListing("dismiss-listing");
        send(HttpMethod.POST, "/listing/" + listingId + "/candidate/createCandidate", buyerToken, null);
        Long candidateId = candidateDAO.findAll().get(0).getCandidateId();

        ResponseEntity<String> dismissed = send(HttpMethod.PATCH,
                "/listing/" + listingId + "/candidate/" + candidateId + "/status/dismiss?candidateId=" + candidateId,
                ownerToken, null);
        assertThat(dismissed.getStatusCode()).isEqualTo(HttpStatus.ACCEPTED);

        Candidate stored = candidateDAO.findByCandidateId(candidateId).orElseThrow();
        assertThat(stored.getStatus().name()).isEqualTo("DISMISSED");
    }

    @Test
    void requestListingCanBeCreatedAndFound() {
        ResponseEntity<String> created = send(HttpMethod.POST, "/listing/newRequestListing", buyerToken, Map.of(
                "name", "wanted-item",
                "price", 50,
                "category", "BOOKS",
                "quantity", 1,
                "description", "looking for this",
                "location", "DUBAI"));
        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.ACCEPTED);

        ResponseEntity<String> found = rest.getForEntity(
                "/listing/name?listingName=wanted&objectType=REQUEST", String.class);
        assertThat(found.getBody()).contains("wanted-item");

        // a REQUEST listing must not show up in the SALE feed
        ResponseEntity<String> saleFeed = rest.getForEntity(
                "/listing/name?listingName=wanted&objectType=SALE", String.class);
        assertThat(saleFeed.getBody()).doesNotContain("wanted-item");
    }

    @Test
    void listingStatusCanBeUpdatedByOwnerOnly() {
        Long listingId = createSaleListing("status-listing");

        ResponseEntity<String> byStranger = send(HttpMethod.PATCH,
                "/listing/updateListing/" + listingId + "?status=USER_INACTIVE", buyerToken, null);
        assertThat(byStranger.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);

        ResponseEntity<String> byOwner = send(HttpMethod.PATCH,
                "/listing/updateListing/" + listingId + "?status=USER_INACTIVE", ownerToken, null);
        assertThat(byOwner.getStatusCode()).isEqualTo(HttpStatus.ACCEPTED);
        assertThat(listingDAO.findByListingId(listingId).orElseThrow().getStatus().name())
                .isEqualTo("USER_INACTIVE");
    }

    @Test
    void userCanOnlyUpdateTheirOwnProfile() {
        Map<String, Object> payload = Map.of("firstName", "Renamed", "lastName", "Person", "location", "SHARJAH");

        assertThat(send(HttpMethod.PATCH, "/user/change/update/" + ownerId, buyerToken, payload).getStatusCode())
                .isEqualTo(HttpStatus.FORBIDDEN);

        assertThat(send(HttpMethod.PATCH, "/user/change/update/" + ownerId, ownerToken, payload).getStatusCode())
                .isEqualTo(HttpStatus.ACCEPTED);
        assertThat(userDAO.findByUserId(ownerId).orElseThrow().getFirstName()).isEqualTo("Renamed");
    }
}
