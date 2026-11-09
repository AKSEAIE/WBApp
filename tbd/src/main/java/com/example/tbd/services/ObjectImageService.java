package com.example.tbd.services;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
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

    /**
     * JPEG and PNG only, because those are the formats the sanitizer can decode and therefore the
     * only ones whose metadata can be guaranteed stripped. WebP carries EXIF too but ImageIO has
     * no reader for it, and allowing a format that cannot be cleaned is a hole, not a feature.
     */
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of("image/jpeg", "image/png");
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(".jpg", ".jpeg", ".png");
    private static final long MAX_FILE_SIZE_BYTES = 5L * 1024 * 1024;
    private static final int MAX_FILES_PER_UPLOAD = 10;

    private ObjectService objectService;
    private ObjectImageDAO oImageDAO;
    private S3Service s3Service;
    private ImageSanitizer imageSanitizer;

    @Autowired
    public ObjectImageService(ObjectImageDAO oImageDAO, ObjectService objectService, S3Service s3Service,
            ImageSanitizer imageSanitizer){
        this.oImageDAO = oImageDAO;
        this.s3Service = s3Service;
        this.objectService = objectService;
        this.imageSanitizer = imageSanitizer;
    }


    public Optional<ObjectImage> findByObjectId(Long objectId){
        return this.oImageDAO.findByImageId(objectId);
    }


    public String addObject(Long objectId, List<MultipartFile> images, Long userId){
        if(images == null || images.isEmpty()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No images provided");
        }
        if(images.size() > MAX_FILES_PER_UPLOAD){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot upload more than " + MAX_FILES_PER_UPLOAD + " images at once");
        }
        for(MultipartFile file : images){
            validateImage(file);
        }
        List<ObjectImage> objectImages = new ArrayList<>();
        Object linkedObject = this.objectService.findById(objectId);//Object for images to be associated with
        if(!linkedObject.getUser().getUserId().equals(userId)){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not authorized to add images to this listing");
        }
        int displayOrderOffset = this.oImageDAO.findImageByObjectId(objectId).size();
        for(int i = 0; i<images.size(); i++){
            try {//Create object image set it, then add to list, for batch save
                // Re-encoded before it leaves the server, so nothing with EXIF reaches the CDN.
                byte[] cleaned = this.imageSanitizer.sanitize(images.get(i));

                ObjectImage newObjectImage = new ObjectImage();
                newObjectImage.setObject(linkedObject);
                newObjectImage.setDisplayOrder(displayOrderOffset + i + 1);
                newObjectImage.setImageUrl(this.s3Service.addObject(objectId, cleaned));
                objectImages.add(newObjectImage);
            }
             catch (IOException e) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Could not read uploaded image: " + images.get(i).getOriginalFilename());
            }
        }
        this.oImageDAO.saveAll(objectImages);
        return "Images successfully added";
    }

    /**
     * First image of each object, keyed by object id, as a CDN url. One query for the whole
     * feed rather than one per listing.
     */
    public Map<Long, String> getFirstImageUrlByObjectIds(List<Long> objectIds){
        Map<Long, String> firstImages = new HashMap<>();
        if(objectIds.isEmpty()){
            return firstImages;
        }
        for(ObjectImage image : this.oImageDAO.findImagesByObjectIds(objectIds)){
            firstImages.putIfAbsent(image.getObject().getObjectId(), this.s3Service.retrieveObject(image.getImageUrl()));
        }
        return firstImages;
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
        ObjectImage requestedImage = this.oImageDAO.findByImageId(imageId).orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "No image found"));

        this.oImageDAO.deleteByImageId(imageId);
    }

    private void validateImage(MultipartFile file){
        if(file == null || file.isEmpty()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Uploaded file is empty");
        }
        if(file.getSize() > MAX_FILE_SIZE_BYTES){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Image exceeds maximum allowed size of 5MB");
        }
        String contentType = file.getContentType();
        if(contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase(Locale.ROOT))){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported image type: " + contentType);
        }
        String filename = file.getOriginalFilename();
        if(filename == null || filename.isBlank()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Uploaded file is missing a filename");
        }
        String extension = this.s3Service.getExtension(filename).toLowerCase(Locale.ROOT);
        if(!ALLOWED_EXTENSIONS.contains(extension)){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported image file extension: " + extension);
        }
    }

}
