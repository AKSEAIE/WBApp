package com.example.tbd.ResponseDTOS.Listing;
import com.example.tbd.ResponseDTOS.Object.SimpleObjectNameResponse;
import com.example.tbd.enums.Status;


public class SimpleListingResponse {
    private Long listingId;
    private SimpleObjectNameResponse objectInfo;
    /** "SALE" or "REQUEST" — lets a caller group a user's own listings without a second request. */
    private String objectType;
    private Status status;
    
    

    
    public SimpleListingResponse(Long listingId, SimpleObjectNameResponse objectInfo) {
        this.listingId = listingId;
        this.objectInfo = objectInfo;
    }

    public Long getListingId() {
        return listingId;
    }
    public void setListingId(Long listingId) {
        this.listingId = listingId;
    }
    public String getObjectType() {
        return objectType;
    }

    public void setObjectType(String objectType) {
        this.objectType = objectType;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public SimpleObjectNameResponse getObjectInfo() {
        return objectInfo;
    }
    public void setObjectInfo(SimpleObjectNameResponse objectInfo) {
        this.objectInfo = objectInfo;
    }
    
    
}
