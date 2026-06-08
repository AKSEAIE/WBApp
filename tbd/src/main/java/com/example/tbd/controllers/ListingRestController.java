package com.example.tbd.controllers;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
import com.example.tbd.enums.Category;
import com.example.tbd.enums.Status;
import com.example.tbd.mappers.ListingMapper;
import com.example.tbd.models.Listing;
import com.example.tbd.services.ListingService;

@RestController
@RequestMapping("/listing")
public class ListingRestController {

    private ListingMapper listingMapper;
    private ListingService listingService;

    @Autowired
    public ListingRestController(ListingService listingService, ListingMapper listingMapper){
        this.listingService = listingService;
        this.listingMapper = listingMapper;
    }

    @GetMapping("/name")
    public ResponseEntity<List<SimpleListingResponse>> getListingByName(@RequestParam String listingName, @RequestParam String objectType){
        HttpHeaders header = new HttpHeaders();
        header.add("Listing Item: ", listingName);
        return new ResponseEntity<List<SimpleListingResponse>>(this.listingMapper.ListEntityToListDTO(this.listingService.findListingByName(listingName, objectType)), header, HttpStatus.ACCEPTED);
    }

    @GetMapping("/category")
    public ResponseEntity<List<SimpleListingResponse>> getListingByCategory(@RequestParam Category category, @RequestParam String objectType){
        HttpHeaders header = new HttpHeaders();
        header.add("Listing Item: ", category.name());
        return new ResponseEntity<List<SimpleListingResponse>>(this.listingMapper.ListEntityToListDTO(this.listingService.findListingByCategory(category, objectType)), header, HttpStatus.ACCEPTED);
    }

    @GetMapping("/price")
    public ResponseEntity<List<SimpleListingResponse>> getListingByPriceRange(@RequestParam Double minPrice, @RequestParam Double maxPrice, @RequestParam String objectType){
        HttpHeaders header = new HttpHeaders();
        header.add("Minimum Price: ", minPrice.toString());
        header.add("Maximum Price: ", maxPrice.toString());
        return new ResponseEntity<List<SimpleListingResponse>>(this.listingMapper.ListEntityToListDTO(this.listingService.findListingByPriceRange(minPrice, maxPrice,objectType)), header, HttpStatus.ACCEPTED);
    }

    @GetMapping("/detailedListing/{listingId}")
    public ResponseEntity<DetailedListingResponse> getSelectedListing(@PathVariable Long listingId){
        HttpHeaders header = new HttpHeaders();
        header.add("Detailed Info: ", listingId.toString());
        return new ResponseEntity<DetailedListingResponse>(this.listingMapper.ListEntityToDetailedListDTO(this.listingService.findListingById(listingId)), header, HttpStatus.ACCEPTED);

    }

    @PostMapping("/newPostListing")
    public ResponseEntity<String> createNewPostListing(@RequestBody PostObjectCreationRequest newObjectInfo,@RequestParam Long userId){
        HttpHeaders header = new HttpHeaders();
        header.add("New Listing", newObjectInfo.getName());
        Listing newListing = this.listingService.createPostListing(newObjectInfo, userId);
        return new ResponseEntity<String>("Successfully added: " + newListing.getObject().getName(), header, HttpStatus.ACCEPTED);
        
    }

    @PostMapping("/newRequestListing")
    public ResponseEntity<String> createNewRequestListing(@RequestBody RequestObjectCreationRequest newObjectInfo, @RequestParam Long userId){
        HttpHeaders header = new HttpHeaders();
        header.add("New Listing", newObjectInfo.getName());
        Listing newListing = this.listingService.createRequestListing(newObjectInfo, userId);
        return new ResponseEntity<String>("Successfully added: " + newListing.getObject().getName(), header, HttpStatus.ACCEPTED);
        
    }

    @PatchMapping("/updateListing/{listingId}")
    public ResponseEntity<String> updateListingStatus(@PathVariable Long listingId, @RequestParam Status status){
        HttpHeaders header = new HttpHeaders();
        header.add("Updated Status: ", status.name());
        this.listingService.updateStatus(listingId, status);
        return new ResponseEntity<String>("Sucessfully updated status to " + status.name(), header, HttpStatus.ACCEPTED);

    }

    @DeleteMapping("/deleteListing/{listingId}")
    public ResponseEntity<String> deleteListing(@PathVariable Long listingId){
    HttpHeaders header = new HttpHeaders();
    header.add("Deleted Listing: ", listingId.toString());
    this.listingService.deleteByListingId(listingId);
    return new ResponseEntity<String>("Successfully deleted", header, HttpStatus.ACCEPTED);
    }
}
