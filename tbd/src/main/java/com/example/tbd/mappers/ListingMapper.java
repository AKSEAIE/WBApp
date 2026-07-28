package com.example.tbd.mappers;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.example.tbd.ResponseDTOS.Listing.DetailedListingResponse;
import com.example.tbd.ResponseDTOS.Listing.SimpleListingResponse;
import com.example.tbd.models.Listing;

@Mapper(componentModel = "spring")
public interface ListingMapper {

    @Mapping(target="objectInfo.name", source="object.name")
    @Mapping(target="objectInfo.price", source="object.price")
    @Mapping(target="objectInfo.category", source="object.category")
    SimpleListingResponse EntityToDTO(Listing listing);


    List<SimpleListingResponse> ListEntityToListDTO(List<Listing> listings);

    @Mapping(target="objectInfo", source="object")
    @Mapping(target="images", ignore = true)
    DetailedListingResponse EntityToDetailedListDTO(Listing listing);

}
