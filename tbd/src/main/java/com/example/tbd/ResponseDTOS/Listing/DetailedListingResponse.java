package com.example.tbd.ResponseDTOS.Listing;

import com.example.tbd.ResponseDTOS.Object.DetailedObjectInfoResponse;

public class DetailedListingResponse {

    private Long listingId;
    private DetailedObjectInfoResponse objectInfo;



    
    public DetailedListingResponse(Long listingId, DetailedObjectInfoResponse objectInfo) {
        this.listingId = listingId;
        this.objectInfo = objectInfo;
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

    

}
