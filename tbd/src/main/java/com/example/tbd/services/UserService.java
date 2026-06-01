package com.example.tbd.services;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.tbd.enums.UserLocation;
import com.example.tbd.models.User;
import com.example.tbd.repositories.UserDAO;

@Transactional
@Service
public class UserService {

    private UserDAO userDAO;

    @Autowired
    public UserService(UserDAO userDAO){
        this.userDAO = userDAO;
    }


    private boolean nameValidation(String value){
        Pattern namePattern = Pattern.compile("^[a-zA-Z]+$");
        return namePattern.matcher(value).find();
    }

    public List<User> getAllUsers(){
        return this.userDAO.findAll();
    }

    public List<User> findUserByName(String name){
        return this.userDAO.findByName(name);
    }

    public Optional<User> findByUserId(Long id){
        Optional<User> requestedUser = Optional.of(this.userDAO.findByUserId(id).orElseThrow(()->new RuntimeException("Id does not exist")));
        return requestedUser;
    }


    public User saveNewUser(User newUser){
        User toBeSaved = new User();
        
        

        if(this.userDAO.existsByEmail(newUser.getEmail())){
            throw new RuntimeException("Email Already in Use");
        }

        if(!nameValidation(newUser.getFirstName())){//Will check that name is only letters no spaces, or numbers or anything else
            throw new RuntimeException("First Name is invalid format: Only letters");
        }

        if(!nameValidation((newUser.getLastName()))){//Will check 
            throw new RuntimeException("Last Name is invalid format: Only letters");
        }

        toBeSaved.setFirstName(newUser.getFirstName());
        toBeSaved.setLastName(newUser.getLastName());
        toBeSaved.setEmail(newUser.getEmail());
        toBeSaved.setLocation(newUser.getLocation());

        return this.userDAO.save(toBeSaved);

    }


    public int updateEmail(Long id, String email){
        User requestedUser = this.userDAO.findByUserId(id).orElseThrow(()->new RuntimeException("Id does not exist"));

        if(this.userDAO.existsByEmail(email)){//Check whether the requested email change is already in database
            throw new RuntimeException("Email already in use");
        }

        return this.userDAO.updateByEmail(id, email);
    }
     public int updateLocation(Long id, UserLocation location){
        User requestedUser = this.userDAO.findByUserId(id).orElseThrow(()->new RuntimeException("Id does not exist"));


        return this.userDAO.updateByLocation(id, location);
    }
     public int updateFirstName(Long id, String firstName){
        User requestedUser = this.userDAO.findByUserId(id).orElseThrow(()->new RuntimeException("Id does not exist"));

        if(!nameValidation(firstName)){
            throw new RuntimeException("First Name is invalid format: Only letters");
        }

        return this.userDAO.updateByFirstName(id, firstName);
    }
     public int updateLastName(Long id, String lastName){
        User requestedUser = this.userDAO.findByUserId(id).orElseThrow(()->new RuntimeException("Id does not exist"));

       if(!nameValidation(lastName)){
            throw new RuntimeException("Lasr Name is invalid format: Only letters");
        }

        return this.userDAO.updateByEmail(id, lastName);
    }

    public void deleteUserById(Long id){
        User requestedUser = this.userDAO.findByUserId(id).orElseThrow(()->new RuntimeException("Id does not exist"));

        this.userDAO.deleteByUserId(id);

    }




}
