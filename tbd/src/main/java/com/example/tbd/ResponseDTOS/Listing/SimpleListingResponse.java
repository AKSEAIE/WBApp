package com.example.tbd.ResponseDTOS.Listing;
import com.example.tbd.ResponseDTOS.Object.SimpleObjectNameResponse;


public class SimpleListingResponse {
    private Long listingId;
    private SimpleObjectNameResponse objectInfo;
    
    

    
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
    public SimpleObjectNameResponse getObjectInfo() {
        return objectInfo;
    }
    public void setObjectInfo(SimpleObjectNameResponse objectInfo) {
        this.objectInfo = objectInfo;
    }
    
    
}
