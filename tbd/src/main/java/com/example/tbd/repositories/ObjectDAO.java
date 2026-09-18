package com.example.tbd.repositories;
import com.example.tbd.models.Object;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ObjectDAO extends JpaRepository<Object, Long>{

    @Query("SELECT o FROM Object o WHERE TYPE(o) = :objectType")
    List<Object> findAll(@Param("objectType") Class<? extends Object> objectType);
    
    Optional<Object> findByObjectId(Long objectId);


    @Query("SELECT o FROM Object o WHERE o.user.userId = :userId AND LOWER(o.name) = LOWER(:name)")
    Optional<Object> findByObjectAndUser(@Param("name") String name, Long userId);

    void deleteByObjectId(Long objectId);

    boolean existsByObjectId(Long objectId);
}
