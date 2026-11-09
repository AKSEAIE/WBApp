package com.example.tbd.services;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.tbd.models.Candidate;
import com.example.tbd.models.Listing;
import com.example.tbd.models.Object;
import com.example.tbd.models.ObjectImage;
import com.example.tbd.models.User;
import com.example.tbd.repositories.CandidateDAO;
import com.example.tbd.repositories.InteractionDAO;
import com.example.tbd.repositories.ListingDAO;
import com.example.tbd.repositories.ObjectDAO;
import com.example.tbd.repositories.ObjectImageDAO;
import com.example.tbd.repositories.ReviewDAO;
import com.example.tbd.repositories.UserDAO;

/**
 * Removes an account and everything that points at it.
 *
 * This exists apart from UserService because the order matters and the dependencies would
 * otherwise form a cycle - CandidateService already depends on UserService, so UserService cannot
 * depend back on it. Working against the DAOs directly keeps the graph acyclic and keeps the whole
 * sequence readable in one place.
 *
 * Before this, deleteUserById was a bare row delete. messages.sender_id is NOT NULL with a foreign
 * key to users, so deleting anyone who had ever sent a message raised a constraint violation and
 * the account could not be removed at all.
 *
 * POLICY, and it is a real trade-off rather than an obvious answer: reviews the departing user
 * WROTE are deleted along with the ones written about them. That is the stricter reading of
 * erasure, and it is also forced - a review points at the interaction it came from, and those
 * interactions leave with the candidacies. The cost is that a departing user's feedback
 * disappears from the profiles of people who earned it. The alternative is to keep the user row as
 * a scrubbed tombstone and retain their outgoing reviews; switch to that if reputation history
 * turns out to matter more than a clean delete.
 */
@Transactional
@Service
public class AccountErasureService {

    private UserDAO userDAO;
    private CandidateDAO candidateDAO;
    private InteractionDAO interactionDAO;
    private ReviewDAO reviewDAO;
    private ListingDAO listingDAO;
    private ObjectDAO objectDAO;
    private ObjectImageDAO objectImageDAO;
    private S3Service s3Service;

    @Autowired
    public AccountErasureService(UserDAO userDAO, CandidateDAO candidateDAO, InteractionDAO interactionDAO,
            ReviewDAO reviewDAO, ListingDAO listingDAO, ObjectDAO objectDAO, ObjectImageDAO objectImageDAO,
            S3Service s3Service){
        this.userDAO = userDAO;
        this.candidateDAO = candidateDAO;
        this.interactionDAO = interactionDAO;
        this.reviewDAO = reviewDAO;
        this.listingDAO = listingDAO;
        this.objectDAO = objectDAO;
        this.objectImageDAO = objectImageDAO;
        this.s3Service = s3Service;
    }

    /**
     * Strictly inside out: every row that references the user goes before the user does, because
     * the foreign keys are what made the old one-line version impossible.
     */
    public void erase(Long userId){
        User user = this.userDAO.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Id does not exist"));

        // 1. Reviews first - they point at interactions, which point at candidacies.
        this.reviewDAO.deleteAll(this.reviewDAO.findAllInvolving(userId));
        this.reviewDAO.flush();

        // 2. Interactions, then the candidacies they hang off. Deleting a candidate takes its
        //    conversation and that thread's messages with it, through the mapping on Candidate -
        //    which is also why these go one entity at a time rather than as a bulk JPQL delete:
        //    a bulk delete skips the cascade and would strand the messages.
        List<Candidate> candidacies = this.candidateDAO.findAllByParticipant(userId);
        if(!candidacies.isEmpty()){
            List<Long> candidateIds = new ArrayList<>();
            for(Candidate candidate : candidacies){
                candidateIds.add(candidate.getCandidateId());
            }
            this.interactionDAO.deleteAll(this.interactionDAO.findByCandidateIds(candidateIds));
            this.interactionDAO.flush();
            this.candidateDAO.deleteAll(candidacies);
            this.candidateDAO.flush();
        }

        // 3. Their own listings, the objects behind them, and the photos - including the files in
        //    the bucket, since a row disappearing does not unpublish a public CDN URL.
        List<Listing> listings = this.listingDAO.findAllByUserId(userId);
        List<Object> objects = new ArrayList<>();
        for(Listing listing : listings){
            if(listing.getObject() != null){
                objects.add(listing.getObject());
            }
        }
        this.listingDAO.deleteAll(listings);
        this.listingDAO.flush();

        for(Object object : objects){
            eraseImagesOf(object);
        }
        this.objectDAO.deleteAll(objects);
        this.objectDAO.flush();

        // 4. Nothing points at them any more.
        this.userDAO.delete(user);
    }

    /**
     * A failed bucket delete must not abort the account deletion: the user asked to be removed,
     * and a stranded image is a smaller problem than a half-erased account. Worth a sweep job
     * eventually, which is why the key is printed rather than swallowed silently.
     */
    private void eraseImagesOf(Object object){
        List<ObjectImage> images = this.objectImageDAO.findImageByObjectId(object.getObjectId());
        for(ObjectImage image : images){
            try {
                this.s3Service.deleteObject(image.getImageUrl());
            }
            catch(Exception e){
                System.out.println("Could not remove image from bucket, left behind: " + image.getImageUrl());
            }
        }
        this.objectImageDAO.deleteAll(images);
    }
}
