package com.example.tbd.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.tbd.models.ObjectImage;

public interface ObjectImageDAO extends JpaRepository<ObjectImage, Long>{

    Optional<ObjectImage> findByImageId(Long imageId);


    void deleteByImageId(Long imageId);


    @Query("SELECT i FROM ObjectImage i WHERE i.imagesObject.objectId = :id")
    List<ObjectImage> findImageByObjectId(@Param("id") Long objectId);

}
