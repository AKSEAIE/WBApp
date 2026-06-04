package com.example.tbd.services;

import java.util.List;

import com.example.tbd.RequestDTOS.Object.ObjectCreationRequest;
import com.example.tbd.RequestDTOS.Object.PostObjectCreationRequest;
import com.example.tbd.RequestDTOS.Object.RequestObjectCreationRequest;
import com.example.tbd.enums.Category;
import com.example.tbd.models.Object;
import com.example.tbd.models.PostObject;
import com.example.tbd.models.RequestObject;
import com.example.tbd.models.User;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.example.tbd.repositories.ObjectDAO;
import com.example.tbd.repositories.PostObjectDAO;
import com.example.tbd.repositories.UserDAO;
import com.example.tbd.utilities.Validation;

import jakarta.transaction.Transactional;

@Transactional
@Service
public class ObjectService {

    private UserDAO userDAO;
    private ObjectDAO objectDAO;
    private PostObjectDAO pObjectDAO;

    @Autowired
    public ObjectService(ObjectDAO objectDAO, UserDAO userDAO, PostObjectDAO pObjectDAO){
        this.objectDAO = objectDAO;
        this.userDAO = userDAO;
        this.pObjectDAO = pObjectDAO;
    }

    public Object findById(Long objectId){
        Object requestedObject = this.objectDAO.findByObjectId(objectId).orElseThrow(()->new RuntimeException("Object not found"));
        return requestedObject;
    }
    
    private void setter(Object toBeSaved, ObjectCreationRequest setterObject){
            toBeSaved.setName(setterObject.getName());
            toBeSaved.setCategory(setterObject.getCategory());
            toBeSaved.setPrice(setterObject.getPrice());
            toBeSaved.setDescription(setterObject.getDescription());
            toBeSaved.setImage(setterObject.getImage());//may need to be changed
            toBeSaved.setLocation(setterObject.getLocation());
            toBeSaved.setQuantity(setterObject.getQuantity());
    }



    public List<Object> findAllObjectsOfSpecificType(String objectType){
       return this.objectDAO.findAll(Validation.objectTypeValidation(objectType));
    }

    public List<Object> findObjectsByName(String name, String objectType){
        return this.objectDAO.findByName(name, Validation.objectTypeValidation(objectType));
    }

    public List<Object> findObjectsByCategory(Category category, String objectType){
        return this.objectDAO.findByCategory(category, Validation.objectTypeValidation(objectType));
    }

    public List<Object> findObjectsByPriceRange(Double min, Double max){
        if(!Validation.priceValidation(min, max)){
            throw new RuntimeException("Invalid price range");
        }
        return this.objectDAO.findByPriceRange(min, max);
    }


    public Object createPostObject(PostObjectCreationRequest saveObjectInfo, Long userId){
        User requestedUser = this.userDAO.findByUserId(userId).orElseThrow(()-> new RuntimeException("User does not exist"));
        Object requestedObject = this.objectDAO.findByObjectAndUser(saveObjectInfo.getName(), requestedUser.getUserId()).orElse(null);
        if(!(requestedObject == null)){
            requestedObject.setQuantity(requestedObject.getQuantity()+1);//Increase quantity by one
            return null;
        }

        PostObject reqObject = new PostObject();
        setter(reqObject, saveObjectInfo);
        reqObject.setUser(requestedUser);
        return this.pObjectDAO.save(reqObject);

        }

    public Object createRequestObject(RequestObjectCreationRequest saveObjectInfo, Long userId){
        User requestedUser = this.userDAO.findByUserId(userId).orElseThrow(()-> new RuntimeException("User does not exist"));
        Object requestedObject = this.objectDAO.findByObjectAndUser(saveObjectInfo.getName(), requestedUser.getUserId()).orElse(null);
        if(!(requestedObject == null)){
            requestedObject.setQuantity(requestedObject.getQuantity()+1);//Increase quantity by one
            return null;
        }
        RequestObject newRequestObject = new RequestObject();
        setter(newRequestObject, saveObjectInfo);
        newRequestObject.setUser(requestedUser);
        return this.objectDAO.save(newRequestObject);

    }

    public Object updateObject(Long updateObjectId, ObjectCreationRequest newObjectInfo){
        Object updateObject = this.objectDAO.findByObjectId(updateObjectId).orElseThrow(()->new RuntimeException("Object does not exist"));
        setter(updateObject, newObjectInfo);

        if(updateObject instanceof PostObject){
            PostObject updObject = (PostObject)updateObject;
            PostObjectCreationRequest nObject = (PostObjectCreationRequest)newObjectInfo;
            if (nObject.getCondition() != null) updObject.setCondition(nObject.getCondition());
            updObject.setMessagingAllowed(nObject.isMessagingAllowed());

            return this.pObjectDAO.save(updObject);
        }
        return this.objectDAO.save(updateObject);
    
        
    }

    public void deleteObjectById(Long objectId){
        Object requestedObject = this.objectDAO.findByObjectId(objectId).orElseThrow(()->new RuntimeException("Object does not exist"));
        this.objectDAO.deleteByObjectId(objectId);
    }

}
