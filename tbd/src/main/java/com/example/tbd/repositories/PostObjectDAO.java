package com.example.tbd.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.tbd.extra.Category;
import com.example.tbd.extra.Condition;
import com.example.tbd.models.PostObject;

public interface PostObjectDAO extends JpaRepository<PostObject, Long> {

    Optional<PostObject> findByObjectId(Long objectId);
    
    List<PostObject> findByName(String name);
    
    List<PostObject> findByPriceBetween(int min, int max);

    List<PostObject> findByCategory(Category selectedCategory);

    List<PostObject> findByCondition(Condition selectedCondition);

    List<PostObject> findByMessagingAllowed(boolean allowed);


    @Modifying
    @Query("UPDATE PostObject po set po.name = :name, po.price = :price, po.category = :category, po.condition = :condition, po.description = :description WHERE po.objectId = :objectId")
    int updateObject(@Param("objectId") Long objectId ,@Param("name") String name, @Param("price") Double price, @Param("category") Category category, @Param("condition") Condition condition, @Param("description") String description);


    void deleteById(Long objectId);
}
