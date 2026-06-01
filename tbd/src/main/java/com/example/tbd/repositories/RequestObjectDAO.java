package com.example.tbd.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.tbd.enums.Category;
import com.example.tbd.models.RequestObject;

public interface RequestObjectDAO extends JpaRepository<RequestObject, Long>{

 Optional<RequestObject> findByObjectId(Long objectId);
    
    List<RequestObject> findAll();

    List<RequestObject> findByName(String name);
    
    List<RequestObject> findByPriceBetween(int min, int max);

    List<RequestObject> findByCategory(Category selectedCategory);


    void deleteByObjectId(Long objectId);

}
