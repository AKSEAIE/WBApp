package com.example.tbd.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.tbd.models.PostObject;

public interface PostObjectDAO extends JpaRepository<PostObject, Long>{

    @Override
    PostObject save(PostObject savedObject);

}
