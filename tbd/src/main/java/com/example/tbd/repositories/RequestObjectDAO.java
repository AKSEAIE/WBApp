package com.example.tbd.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.example.tbd.extra.Category;
import com.example.tbd.models.RequestObject;

public interface RequestObjectDAO extends JpaRepository<RequestObject, Long>{

 Optional<RequestObject> findByObjectId(Long objectId);
    
    List<RequestObject> findByName(String name);
    
    List<RequestObject> findByPriceBetween(int min, int max);

    List<RequestObject> findByCategory(Category selectedCategory);


    @Modifying
    @Query("UPDATE RequestObject ro set ro.name = :name, ro.price = :price, ro.category, ro.description = :description WHERE ro.objectId = :objectId")
    int updateObject(@Param("objectId") Long objectId ,@Param("name") String name, @Param("price") Double price, @Param("category") Category category,  @Param("description") String description);


    void deleteById(Long objectId);

}
