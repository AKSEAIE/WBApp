package com.example.tbd.controllers;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.example.tbd.RequestDTOS.Object.PostObjectCreationRequest;
import com.example.tbd.RequestDTOS.Object.RequestObjectCreationRequest;
import com.example.tbd.ResponseDTOS.Listing.DetailedListingResponse;
import com.example.tbd.ResponseDTOS.Listing.SimpleListingResponse;
import com.example.tbd.ResponseDTOS.Object.ObjectCreationResponse;
import com.example.tbd.ResponseDTOS.PageResponse;
import com.example.tbd.utilities.PageRequests;
import com.example.tbd.enums.Category;
import com.example.tbd.enums.Status;
import com.example.tbd.models.Listing;
import com.example.tbd.services.ListingService;

@RestController
@RequestMapping("/listing")
public class ListingRestController {

    private ListingService listingService;

    @Autowired
    public ListingRestController(ListingService listingService){
        this.listingService = listingService;
    }

    @GetMapping("/name")
    public ResponseEntity<PageResponse<SimpleListingResponse>> getListingByName(@RequestParam String listingName,
            @RequestParam String objectType, @RequestParam(required=false) Integer page, @RequestParam(required=false) Integer size){
        HttpHeaders header = new HttpHeaders();
        header.add("Listing Item: ", listingName);
        return new ResponseEntity<PageResponse<SimpleListingResponse>>(
                this.listingService.findListingByName(listingName, objectType, PageRequests.of(page, size)), header, HttpStatus.ACCEPTED);
    }

    @GetMapping("/category")
    public ResponseEntity<PageResponse<SimpleListingResponse>> getListingByCategory(@RequestParam Category category,
            @RequestParam String objectType, @RequestParam(required=false) Integer page, @RequestParam(required=false) Integer size){
        HttpHeaders header = new HttpHeaders();
        header.add("Listing Item: ", category.name());
        return new ResponseEntity<PageResponse<SimpleListingResponse>>(
                this.listingService.findListingByCategory(category, objectType, PageRequests.of(page, size)), header, HttpStatus.ACCEPTED);
    }

    @GetMapping("/price")
    public ResponseEntity<PageResponse<SimpleListingResponse>> getListingByPriceRange(@RequestParam Double minPrice,
            @RequestParam Double maxPrice, @RequestParam String objectType,
            @RequestParam(required=false) Integer page, @RequestParam(required=false) Integer size){
        HttpHeaders header = new HttpHeaders();
        header.add("Minimum Price: ", minPrice.toString());
        header.add("Maximum Price: ", maxPrice.toString());
        return new ResponseEntity<PageResponse<SimpleListingResponse>>(
                this.listingService.findListingByPriceRange(minPrice, maxPrice, objectType, PageRequests.of(page, size)), header, HttpStatus.ACCEPTED);
    }

    @GetMapping("/mine")
    public ResponseEntity<PageResponse<SimpleListingResponse>> getMyListings(@AuthenticationPrincipal Long userId,
            @RequestParam(required=false) Integer page, @RequestParam(required=false) Integer size){
        HttpHeaders header = new HttpHeaders();
        header.add("Listings For: ", userId.toString());
        return new ResponseEntity<PageResponse<SimpleListingResponse>>(
                this.listingService.findListingsByUser(userId, PageRequests.of(page, size)), header, HttpStatus.ACCEPTED);
    }

    @GetMapping("/detailedListing/{listingId}")
    public ResponseEntity<DetailedListingResponse> getSelectedListing(@PathVariable Long listingId){
        HttpHeaders header = new HttpHeaders();
        header.add("Detailed Info: ", listingId.toString());
        return new ResponseEntity<DetailedListingResponse>(this.listingService.findListingById(listingId), header, HttpStatus.ACCEPTED);

    }

    @PostMapping("/newPostListing")
    public ResponseEntity<ObjectCreationResponse> createNewPostListing(@RequestBody PostObjectCreationRequest newObjectInfo, @AuthenticationPrincipal Long userId){
        HttpHeaders header = new HttpHeaders();
        header.add("New Listing", newObjectInfo.getName());
        Listing newListing = this.listingService.createPostListing(newObjectInfo, userId);
        ObjectCreationResponse rep = new ObjectCreationResponse(newListing.getObject().getObjectId(), newListing.getObject().getName(), "Successfully added!");
        return new ResponseEntity<ObjectCreationResponse>(rep, header, HttpStatus.ACCEPTED);
        
    }

    @PostMapping("/newRequestListing")
    public ResponseEntity<ObjectCreationResponse> createNewRequestListing(@RequestBody RequestObjectCreationRequest newObjectInfo, @AuthenticationPrincipal Long userId){
        HttpHeaders header = new HttpHeaders();
        header.add("New Listing", newObjectInfo.getName());
        Listing newListing = this.listingService.createRequestListing(newObjectInfo, userId);
        ObjectCreationResponse rep = new ObjectCreationResponse(newListing.getObject().getObjectId(), newListing.getObject().getName(), "Successfully added!");
        return new ResponseEntity<ObjectCreationResponse>(rep, header, HttpStatus.ACCEPTED);
    }

    @PatchMapping("/updateListing/{listingId}")
    public ResponseEntity<String> updateListingStatus(@PathVariable Long listingId, @RequestParam Status status, @AuthenticationPrincipal Long userId){
        HttpHeaders header = new HttpHeaders();
        header.add("Updated Status: ", status.name());
        this.listingService.updateStatus(listingId, status, userId);
        return new ResponseEntity<String>("Sucessfully updated status to " + status.name(), header, HttpStatus.ACCEPTED);

    }

    @DeleteMapping("/deleteListing/{listingId}")
    public ResponseEntity<String> deleteListing(@PathVariable Long listingId, @AuthenticationPrincipal Long userId){
    HttpHeaders header = new HttpHeaders();
    header.add("Deleted Listing: ", listingId.toString());
    this.listingService.deleteByListingId(listingId, userId);
    return new ResponseEntity<String>("Successfully deleted", header, HttpStatus.ACCEPTED);
    }
}
