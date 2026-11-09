package com.example.tbd.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
    Page<Listing> findByName(@Param("name") String name, @Param("objectType") Class<? extends Object> objectType, Pageable pageable);

    @Query("SELECT l FROM Listing l WHERE TYPE(l.object) = :objectType AND l.object.category = :category")
    Page<Listing> findByCategory(@Param("category") Category category, @Param("objectType") Class<? extends Object> objectType, Pageable pageable);

    @Query("SELECT l FROM Listing l WHERE TYPE(l.object) = :objectType AND l.object.price BETWEEN :min AND :max")
    Page<Listing> findByPriceRange(@Param("min") Double minPrice, @Param("max") Double maxPrice, @Param("objectType") Class<? extends Object> objectType, Pageable pageable);

    @Query("SELECT l FROM Listing l WHERE l.listingsUser.userId = :userId ORDER BY l.dateCreated DESC")
    Page<Listing> findByUserId(@Param("userId") Long userId, Pageable pageable);

    /** Unpaged, and only for deletion of a user's own data - never reached from a request path. */
    @Query("SELECT l FROM Listing l WHERE l.listingsUser.userId = :userId")
    List<Listing> findAllByUserId(@Param("userId") Long userId);

    void deleteByListingId(Long listingId);

    boolean existsByListingId(Long listingId);
}
