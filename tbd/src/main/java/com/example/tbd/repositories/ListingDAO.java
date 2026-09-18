package com.example.tbd.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.tbd.enums.Category;
import com.example.tbd.models.Listing;
import com.example.tbd.models.Object;



public interface ListingDAO extends JpaRepository<Listing, Long>{
    Optional<Listing> findByListingId(Long listingId);
    List<Listing> findAll();


    @Query("SELECT l FROM Listing l WHERE TYPE(l.object) = :objectType AND LOWER(l.object.name) LIKE CONCAT('%', :name, '%')")
    List<Listing> findByName(@Param("name") String name, @Param("objectType") Class<? extends Object> objectType);

    @Query("SELECT l FROM Listing l WHERE TYPE(l.object) = :objectType AND l.object.category = :category")
    List<Listing> findByCategory(@Param("category") Category category, @Param("objectType") Class<? extends Object> objectType);

    @Query("SELECT l FROM Listing l WHERE TYPE(l.object) = :objectType AND l.object.price BETWEEN :min AND :max")
    List<Listing> findByPriceRange(@Param("min") Double minPrice, @Param("max") Double maxPrice, @Param("objectType") Class<? extends Object> objectType);

    @Query("SELECT l FROM Listing l WHERE l.listingsUser.userId = :userId ORDER BY l.dateCreated DESC")
    List<Listing> findByUserId(@Param("userId") Long userId);

    void deleteByListingId(Long listingId);

    boolean existsByListingId(Long listingId);
}
