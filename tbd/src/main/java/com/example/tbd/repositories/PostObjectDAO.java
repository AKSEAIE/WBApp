package com.example.tbd.repositories;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.example.tbd.enums.Category;
import com.example.tbd.enums.Condition;
import com.example.tbd.models.PostObject;

public interface PostObjectDAO extends JpaRepository<PostObject, Long> {

    Optional<PostObject> findByObjectId(Long objectId);

    List<PostObject> findAll();
    

    @Query("SELECT po FROM PostObject po WHERE LOWER(po.name) LIKE LOWER(:name)")
    List<PostObject> findByName(@Param("name") String name);
    
    List<PostObject> findByPriceBetween(int min, int max);

    List<PostObject> findByCategory(Category selectedCategory);

    List<PostObject> findByCondition(Condition selectedCondition);

    List<PostObject> findByMessagingAllowed(boolean allowed);



    void deleteByObjectId(Long objectId);
}
