package com.example.tbd.services;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.tbd.models.ObjectImage;
import com.example.tbd.repositories.ObjectImageDAO;

import jakarta.transaction.Transactional;

@Transactional
@Service
public class ObjectImageService {
    private ObjectImageDAO oImageDAO;

    @Autowired
    public ObjectImageService(ObjectImageDAO oImageDAO){
        this.oImageDAO = oImageDAO;
    }


    public Optional<ObjectImage> findByObjectId(Long objectId){
        return this.oImageDAO.findByObjectId(objectId);
    }


    public ObjectImage createObjectImage(Long objectId, ObjectImage objImage){
        return null;
    }

    public void deleteByImageId(Long imageId){
        ObjectImage requestedImage = this.oImageDAO.findByObjectId(imageId).orElseThrow(()-> new RuntimeException("No image found"));

        this.oImageDAO.deleteByImageId(imageId);
    }

}
