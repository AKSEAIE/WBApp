package com.example.tbd.services;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import com.example.tbd.RequestDTOS.Object.ObjectCreationRequest;
import com.example.tbd.RequestDTOS.Object.PostObjectCreationRequest;
import com.example.tbd.RequestDTOS.Object.RequestObjectCreationRequest;
import com.example.tbd.models.Object;
import com.example.tbd.models.PostObject;
import com.example.tbd.models.RequestObject;
import com.example.tbd.models.User;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.example.tbd.repositories.ObjectDAO;
import com.example.tbd.utilities.Validation;

import jakarta.transaction.Transactional;

@Transactional
@Service
public class ObjectService {

    private UserService userService;
    private ObjectDAO objectDAO;
    private PostObjectService pObjectService;

    @Autowired
    public ObjectService(ObjectDAO objectDAO, UserService userService, PostObjectService pObjectService){
        this.objectDAO = objectDAO;
        this.userService = userService;
        this.pObjectService = pObjectService;
    }

    public Object findById(Long objectId){
        Object requestedObject = this.objectDAO.findByObjectId(objectId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND, "Object not found"));
        return requestedObject;
    }
    
    private void setter(Object toBeSaved, ObjectCreationRequest setterObject){
            toBeSaved.setName(setterObject.getName());
            toBeSaved.setCategory(setterObject.getCategory());
            toBeSaved.setPrice(setterObject.getPrice());
            toBeSaved.setDescription(setterObject.getDescription());
            toBeSaved.setLocation(setterObject.getLocation());
            toBeSaved.setQuantity(setterObject.getQuantity());
    }



    public List<Object> findAllObjectsOfSpecificType(String objectType){
       return this.objectDAO.findAll(Validation.objectTypeToClass(objectType));
    }

    public void decrementQuantity(Object obj){
        obj.setQuantity(obj.getQuantity() - 1);
    }


    public PostObject createPostObject(PostObjectCreationRequest saveObjectInfo, Long userId){
        User requestedUser = this.userService.findByUserId(userId);
        Object requestedObject = this.objectDAO.findByObjectAndUser(saveObjectInfo.getName(), requestedUser.getUserId()).orElse(null);
        if(requestedObject instanceof PostObject existingObject){
            existingObject.setQuantity(existingObject.getQuantity()+1);//Increase quantity by one
            return this.pObjectService.saveObject(existingObject);
        }

        PostObject reqObject = new PostObject();
        setter(reqObject, saveObjectInfo);
        reqObject.setUser(requestedUser);
        if(saveObjectInfo.getCondition() != null) reqObject.setCondition(saveObjectInfo.getCondition());
        reqObject.setMessagingAllowed(Boolean.TRUE.equals(saveObjectInfo.isMessagingAllowed()));
        return this.pObjectService.saveObject(reqObject);

        }

    public Object createRequestObject(RequestObjectCreationRequest saveObjectInfo, Long userId){
        User requestedUser = this.userService.findByUserId(userId);
        Object requestedObject = this.objectDAO.findByObjectAndUser(saveObjectInfo.getName(), requestedUser.getUserId()).orElse(null);
        if(requestedObject instanceof RequestObject existingObject){
            existingObject.setQuantity(existingObject.getQuantity()+1);//Increase quantity by one
            return this.objectDAO.save(existingObject);
        }
        RequestObject newRequestObject = new RequestObject();
        setter(newRequestObject, saveObjectInfo);
        newRequestObject.setUser(requestedUser);
        return this.objectDAO.save(newRequestObject);

    }

    public Object updateObject(Long updateObjectId, ObjectCreationRequest newObjectInfo){
        Object updateObject = this.objectDAO.findByObjectId(updateObjectId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND, "Object does not exist"));
        setter(updateObject, newObjectInfo);

        if(updateObject instanceof PostObject){
            PostObject updObject = (PostObject)updateObject;
            PostObjectCreationRequest nObject = (PostObjectCreationRequest)newObjectInfo;
            if (nObject.getCondition() != null) updObject.setCondition(nObject.getCondition());
            updObject.setMessagingAllowed(nObject.isMessagingAllowed());

            return this.pObjectService.saveObject(updObject);
        }
        return this.objectDAO.save(updateObject);
    
        
    }

    public void deleteObjectById(Long objectId){
        if(this.objectDAO.existsByObjectId(objectId)){
        this.objectDAO.deleteByObjectId(objectId);
    }
    else{
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Object doesn't exist");
    }

}
}
