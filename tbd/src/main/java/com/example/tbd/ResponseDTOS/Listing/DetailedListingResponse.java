package com.example.tbd.ResponseDTOS.Listing;

import java.util.List;

import com.example.tbd.ResponseDTOS.Object.DetailedObjectInfoResponse;
import com.example.tbd.ResponseDTOS.ObjectImage.ObjectImageResponse;

public class DetailedListingResponse {

    private Long listingId;
    private DetailedObjectInfoResponse objectInfo;
    private List<ObjectImageResponse> images;



    
    public DetailedListingResponse(Long listingId, DetailedObjectInfoResponse objectInfo, List<ObjectImageResponse> images) {
        this.listingId = listingId;
        this.objectInfo = objectInfo;
        this.images = images;
    }
    public Long getListingId() {
        return listingId;
    }
    public void setListingId(Long listingId) {
        this.listingId = listingId;
    }
    public DetailedObjectInfoResponse getObjectInfo() {
        return objectInfo;
    }
    public void setObjectInfo(DetailedObjectInfoResponse objectInfo) {
        this.objectInfo = objectInfo;
    }
    public List<ObjectImageResponse> getImages() {
        return images;
    }
    public void setImages(List<ObjectImageResponse> images) {
        this.images = images;
    }

    

}
