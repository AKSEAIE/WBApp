package com.example.tbd.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.tbd.enums.Category;
import com.example.tbd.models.RequestObject;
import com.example.tbd.repositories.RequestObjectDAO;

import jakarta.transaction.Transactional;

@Transactional
@Service
public class RequestObjectService {
    private RequestObjectDAO rObjectDAO;

    @Autowired
    public RequestObjectService(RequestObjectDAO rObjectDAO){
        this.rObjectDAO = rObjectDAO;
    }

     public List<RequestObject> getAllRequestObjects(){
        return this.rObjectDAO.findAll();
    }

    public List<RequestObject> findRequestObjectByName(String name){
        return this.rObjectDAO.findByName(name);
    }

    public List<RequestObject> findRequestObjectPriceBetween(int min, int max){
        if(min < 0){
            throw new RuntimeException("Minimum value cannot be below 0");
        }
        if(max < 0){
            throw new RuntimeException("Maximum value cannot be below 0");
        }
        if(min > max){
            throw new RuntimeException("Minimum value cannot be larger than maximum value");
        }

        if(min > 100000000 || max > 100000000){
            throw new RuntimeException("Neither value can be higher than 100,000,000");
        }

        return this.rObjectDAO.findByPriceBetween(min, max);
    }

    public List<RequestObject> findByCategory(Category chosenCategory){
        return this.rObjectDAO.findByCategory(chosenCategory);
    }



    public void updateRequestObject(Long objectId, String name, Double price, Category category, String description){
        RequestObject requestedRequestObject = this.rObjectDAO.findByObjectId(objectId).orElseThrow(()->new RuntimeException("Object doesn't exist"));
        if(name.isEmpty() || name == null){
            requestedRequestObject.setName(requestedRequestObject.getName());
        }
        else{requestedRequestObject.setName(name);}
        if(price == 0 || price == null){
            requestedRequestObject.setPrice((requestedRequestObject.getPrice()));
        }
        else{requestedRequestObject.setPrice(price);}

        if(description.isEmpty() || description == null){
            requestedRequestObject.setName(requestedRequestObject.getDescription());
        }
        else{requestedRequestObject.setDescription(description);}

        requestedRequestObject.setCategory(category);
        
        this.rObjectDAO.save(requestedRequestObject);
    

    }

    public void deleteByObjectId(Long objectId){
        RequestObject requestedRequestObject = this.rObjectDAO.findByObjectId(objectId).orElseThrow(()->new RuntimeException("Object doesn't exist"));
        this.rObjectDAO.deleteByObjectId(objectId);
    }


}
