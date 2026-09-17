package com.example.tbd.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.example.tbd.RequestDTOS.Object.PostObjectCreationRequest;
import com.example.tbd.RequestDTOS.Object.RequestObjectCreationRequest;
import com.example.tbd.ResponseDTOS.Object.DetailedPostObjectInfoResponse;
import com.example.tbd.ResponseDTOS.Object.DetailedRequestObjectInfoResponse;
import com.example.tbd.ResponseDTOS.Object.ObjectCreationResponse;
import com.example.tbd.ResponseDTOS.Object.SimpleObjectNameResponse;
import com.example.tbd.models.PostObject;
import com.example.tbd.models.RequestObject;
import com.example.tbd.models.Object;

@Mapper(componentModel = "spring")
public interface ObjectMapper {

    @Mapping(target="user", ignore = true)
    @Mapping(target="images", ignore = true)
    @Mapping(target="image", ignore=true)
    PostObject PostObjectCreationToObjectEntity(PostObjectCreationRequest newObjectRequest);


    @Mapping(target="user", ignore = true)
    @Mapping(target="images", ignore = true)
    @Mapping(target="image", ignore = true)
    RequestObject RequestObjectCreationToObjectEntity(RequestObjectCreationRequest newObjectRequest);


    SimpleObjectNameResponse ObjectEntityToSimpleObject(Object requestedObject);

    DetailedPostObjectInfoResponse ObjectEntityToPostDetailed(PostObject requestedObject);

    DetailedRequestObjectInfoResponse ObjectEntityToRequestDetailed(RequestObject requestObject);

    @Mapping(target="message", ignore=true)
    ObjectCreationResponse ObjectEntityToCreationResponse(Object createdObject);

}
