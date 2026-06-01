package com.example.tbd.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.tbd.models.ObjectImage;

public interface ObjectImageDAO extends JpaRepository<ObjectImage, Long>{

    Optional<ObjectImage> findByObjectId(Long objectId);


    void deleteByImageId(Long imageId);

}
