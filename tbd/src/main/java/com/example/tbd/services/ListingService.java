package com.example.tbd.services;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.example.tbd.ResponseDTOS.PageResponse;
import com.example.tbd.RequestDTOS.Object.PostObjectCreationRequest;
import com.example.tbd.RequestDTOS.Object.RequestObjectCreationRequest;
import com.example.tbd.ResponseDTOS.Listing.DetailedListingResponse;
import com.example.tbd.ResponseDTOS.Listing.SimpleListingResponse;
import com.example.tbd.enums.Category;
import com.example.tbd.enums.Status;
import com.example.tbd.mappers.ListingMapper;
import com.example.tbd.models.Listing;
import com.example.tbd.repositories.ListingDAO;
import com.example.tbd.utilities.Validation;
import com.example.tbd.models.Object;
import com.example.tbd.models.PostListing;
import com.example.tbd.models.RequestListing;

import jakarta.transaction.Transactional;


@Transactional
@Service
public class ListingService {
    private ObjectService objectService;
    private ListingDAO listingDAO;
    private ListingMapper listingMapper;
    private ObjectImageService objectImageService;

    @Autowired
    public ListingService(ListingDAO listingDAO, ObjectService objectService, ListingMapper listingMapper, ObjectImageService objectImageService){
        this.listingDAO = listingDAO;
        this.objectService = objectService;
        this.listingMapper = listingMapper;
        this.objectImageService = objectImageService;
    }

    public DetailedListingResponse findListingById(Long listingId){
        Listing requestedListing = this.listingDAO.findByListingId(listingId).orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Listing doesn't exist"));
        DetailedListingResponse response =  this.listingMapper.EntityToDetailedListDTO(requestedListing);        
        response.setImages(this.objectImageService.getImagesByObjectId(requestedListing.getObject().getObjectId()));
        return response;


    }

    public Listing findByListingId(Long listingId){
        Listing requestedListing = this.listingDAO.findByListingId(listingId).orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Listing doesn't exist"));
        return requestedListing;
    }

      public PageResponse<SimpleListingResponse> findListingByName(String name, String objectType, Pageable pageable){
        return PageResponse.of(this.listingDAO.findByName(name, Validation.objectTypeToClass(objectType), pageable), this::decorate);
    }

    public PageResponse<SimpleListingResponse> findListingByCategory(Category category, String objectType, Pageable pageable){
        return PageResponse.of(this.listingDAO.findByCategory(category, Validation.objectTypeToClass(objectType), pageable), this::decorate);
    }

    public PageResponse<SimpleListingResponse> findListingByPriceRange(Double min, Double max, String objectType, Pageable pageable){
        if(!Validation.priceValidation(min, max)){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid price range");
        }
        return PageResponse.of(this.listingDAO.findByPriceRange(min, max, Validation.objectTypeToClass(objectType), pageable), this::decorate);
    }

    public PageResponse<SimpleListingResponse> findListingsByUser(Long userId, Pageable pageable){
        return PageResponse.of(this.listingDAO.findByUserId(userId, pageable), this::decorate);
    }

    /** Every listing a user owns. Deletion only - no request path reaches this unpaged. */
    public List<Listing> findAllListingsOwnedBy(Long userId){
        return this.listingDAO.findAllByUserId(userId);
    }

    /**
     * Adds what the mapper cannot reach on its own: a thumbnail, which needs the CDN prefix,
     * plus the listing's type and status so a caller can group and label without a second call.
     */
    private List<SimpleListingResponse> decorate(List<Listing> listings){
        List<SimpleListingResponse> responses = this.listingMapper.ListEntityToListDTO(listings);

        List<Long> objectIds = listings.stream().map(listing -> listing.getObject().getObjectId()).toList();
        Map<Long, String> thumbnails = this.objectImageService.getFirstImageUrlByObjectIds(objectIds);

        for(int i = 0; i < listings.size(); i++){
            Listing listing = listings.get(i);
            SimpleListingResponse response = responses.get(i);
            response.setStatus(listing.getStatus());
            response.setObjectType(listing instanceof PostListing ? "SALE" : "REQUEST");
            if(response.getObjectInfo() != null){
                response.getObjectInfo().setImageUrl(thumbnails.get(listing.getObject().getObjectId()));
            }
        }
        return responses;
    }

    private void setter(Object assignedObject, Listing assignedListing){
        assignedListing.setStatus(Status.LIVE);
        assignedListing.setDateCreated(LocalDateTime.now());
        assignedListing.setListingsUser(assignedObject.getUser());
        assignedListing.setObject(assignedObject);
    }

    public Listing createPostListing(PostObjectCreationRequest objectMade, Long userId){
        Object createdObject = this.objectService.createPostObject(objectMade, userId);
        Listing createdListing = new PostListing();
        setter(createdObject, createdListing);
        return this.listingDAO.save(createdListing);
    }

    public Listing createRequestListing(RequestObjectCreationRequest objectMade, Long userId){
        Object createdObject = this.objectService.createRequestObject(objectMade, userId);
            Listing createdListing = new RequestListing();
            setter(createdObject, createdListing);
            return this.listingDAO.save(createdListing);
        
    }


    public void updateStatus(Long listingId, Status status, Long userId){
        Listing requestedListing = this.listingDAO.findByListingId(listingId).orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Listing doesn't exist"));
        if(!requestedListing.getListingsUser().getUserId().equals(userId)){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not authorized to update this listing");
        }
        if(requestedListing.getStatus() == Status.INTERACTION_INACTIVE){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cannot change status of interaction inactive listing");
        }
        requestedListing.setStatus(status);
        this.listingDAO.save(requestedListing);
    }


     public void deleteByListingId(Long listingId, Long userId){
        Listing requestedListing = this.listingDAO.findByListingId(listingId).orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Listing doesn't exist"));
        if(!requestedListing.getListingsUser().getUserId().equals(userId)){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not authorized to delete this listing");
        }
        this.listingDAO.deleteByListingId(listingId);
    }
}
