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

    // Batched so building a feed of thumbnails is one query rather than one per listing.
    @Query("SELECT i FROM ObjectImage i WHERE i.imagesObject.objectId IN :ids ORDER BY i.displayOrder ASC")
    List<ObjectImage> findImagesByObjectIds(@Param("ids") List<Long> objectIds);

}
