package com.example.tbd.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.tbd.enums.UserLocation;
import com.example.tbd.models.User;

public interface UserDAO extends JpaRepository<User, Long> {


    List<User> findAll();


    @Query("SELECT u FROM User u WHERE LOWER(CONCAT(u.firstName, ' ', u.lastName)) LIKE LOWER(CONCAT('%', :name , '%'))")
    List<User> findByName(@Param("name") String name);

    Optional<User> findByUserId(Long userId);

    int updateByEmail(Long userId, String email);

    int updateByLocation(Long userId, UserLocation location);

    int updateByFirstName(Long userId,String firstName);

    int updateByLastName(Long userId,String lastName);

    void deleteByUserId(Long userId);

    boolean existsByEmail(String email);
    


}
