package com.example.tbd.services;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.tbd.ResponseDTOS.ObjectImage.ObjectImageResponse;
import com.example.tbd.models.Object;
import com.example.tbd.models.ObjectImage;
import com.example.tbd.repositories.ObjectImageDAO;

import jakarta.transaction.Transactional;


@Transactional
@Service
public class ObjectImageService {
    private ObjectService objectService;
    private ObjectImageDAO oImageDAO;
    private S3Service s3Service;

    @Autowired
    public ObjectImageService(ObjectImageDAO oImageDAO, ObjectService objectDAO, S3Service s3Service){
        this.oImageDAO = oImageDAO;
        this.s3Service = s3Service;
        this.objectService = objectService;
    }


    public Optional<ObjectImage> findByObjectId(Long objectId){
        return this.oImageDAO.findByImageId(objectId);
    }


    public String addObject(Long objectId, List<MultipartFile> images){
        List<ObjectImage> objectImages = new ArrayList<>();
        Object linkedObject = this.objectService.findById(objectId);//Object for images to be associated with
        for(int i = 0; i<images.size(); i++){
            try {//Create object image set it, then add to list, for batch save
                ObjectImage newObjectImage = new ObjectImage();
                newObjectImage.setObject(linkedObject);
                newObjectImage.setDisplayOrder(i+1);
                newObjectImage.setImageUrl(this.s3Service.addObject(objectId, images.get(i)));
                objectImages.add(newObjectImage);
            } 
             catch (IOException e) {
                e.printStackTrace();
            }
        }
        this.oImageDAO.saveAll(objectImages);
        return "Images successfully added";
    }

    public List<ObjectImageResponse> getImagesByObjectId(Long objectId){
        List<ObjectImageResponse> cdnKeys = new ArrayList<>();//May replace later with a mapper
        List<ObjectImage> keys =  this.oImageDAO.findImageByObjectId(objectId);
        for(int i = 0; i<keys.size(); i++){
            cdnKeys.add(new ObjectImageResponse(keys.get(i).getImageId(), this.s3Service.retrieveObject(keys.get(i).getImageUrl())));//Takes the image id from the current iterated obejctimage entity as well as the image url for prepending by the s3 service
        }
        return cdnKeys;
    }

    public void deleteByImageId(Long imageId){
        ObjectImage requestedImage = this.oImageDAO.findByImageId(imageId).orElseThrow(()-> new RuntimeException("No image found"));

        this.oImageDAO.deleteByImageId(imageId);
    }

}
