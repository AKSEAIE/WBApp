package com.example.tbd.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.tbd.services.ObjectImageService;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;


@RestController
@RequestMapping("/images")
public class ObjectImageController {

    private ObjectImageService objectImageService;

    @Autowired
    public ObjectImageController(ObjectImageService objectImageService){
        this.objectImageService = objectImageService;
    }

    @PostMapping("/{objectId}/addImages")
    public ResponseEntity<String> postMethodName(@PathVariable Long objectId, @RequestParam List<MultipartFile> files, @AuthenticationPrincipal Long userId) {
        HttpHeaders header = new HttpHeaders();
        header.add("Number of images: ", String.valueOf(files.size()));
        return new ResponseEntity<String>(this.objectImageService.addObject(objectId, files, userId), header, HttpStatus.ACCEPTED);
    }
    

}
