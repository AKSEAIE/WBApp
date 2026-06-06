package com.example.tbd.services;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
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


   
}
