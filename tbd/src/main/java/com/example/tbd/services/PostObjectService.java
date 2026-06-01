package com.example.tbd.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.tbd.enums.Category;
import com.example.tbd.enums.Condition;
import com.example.tbd.models.PostObject;
import com.example.tbd.repositories.PostObjectDAO;

import jakarta.transaction.Transactional;

@Transactional
@Service
public class PostObjectService {

    private PostObjectDAO pObjectDAO;

    @Autowired
    public PostObjectService(PostObjectDAO pObjectDAO){
        this.pObjectDAO = pObjectDAO;
    }

    public List<PostObject> getAllPostObjects(){
        return this.pObjectDAO.findAll();
    }

    public List<PostObject> findPostObjectByName(String name){
        return this.pObjectDAO.findByName(name);
    }

    public List<PostObject> findPostObjectPriceBetween(int min, int max){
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

        return this.pObjectDAO.findByPriceBetween(min, max);
    }

    public List<PostObject> findByCategory(Category chosenCategory){
        return this.pObjectDAO.findByCategory(chosenCategory);
    }

    public List<PostObject> findByCondition(Condition chosenCondition){
        return this.pObjectDAO.findByCondition(chosenCondition);
    }

    public List<PostObject> isMessagingAllowed(boolean allowed){
        return this.pObjectDAO.findByMessagingAllowed(allowed);
    }

    public void updatePostObject(Long objectId, String name, Double price, Category category, Condition condition, String description){
        PostObject requestedPostObject = this.pObjectDAO.findByObjectId(objectId).orElseThrow(()->new RuntimeException("Object doesn't exist"));
        if(name.isEmpty() || name == null){
            requestedPostObject.setName(requestedPostObject.getName());
        }
        else{requestedPostObject.setName(name);}
        if(price == 0 || price == null){
            requestedPostObject.setPrice((requestedPostObject.getPrice()));
        }
        else{requestedPostObject.setPrice(price);}

        if(description.isEmpty() || description == null){
            requestedPostObject.setName(requestedPostObject.getDescription());
        }
        else{requestedPostObject.setDescription(description);}

        requestedPostObject.setCategory(category);
        requestedPostObject.setCondition(condition);
        
        this.pObjectDAO.save(requestedPostObject);
    

    }

    public void deleteByObjectId(Long objectId){
        PostObject requestedPostObject = this.pObjectDAO.findByObjectId(objectId).orElseThrow(()->new RuntimeException("Object doesn't exist"));
        this.pObjectDAO.deleteByObjectId(objectId);
    }
}
