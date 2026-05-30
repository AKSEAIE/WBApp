package com.example.tbd.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.tbd.models.User;

public interface UserDAO extends JpaRepository<User, Long> {


    List<User> findAll();


    @Query("SELECT u FROM User u WHERE u.first_name =:first_name AND u.last_name =: last_name")
    List<User> findByName(@Param("first_name") String firstName, @Param("last_name") String lastName);

    Optional<User> findById(Long userId);

    int updateByEmail(String email);

    int updateByLocation(String location);

    int updateByFirstName(String firstName);

    int updateByLastName(String lastName);

    void deleteById(Long userId);
    


}
