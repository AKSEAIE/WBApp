package com.example.tbd.services;

import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.tbd.RequestDTOS.User.UserUpdateRequest;
import com.example.tbd.enums.UserLocation;
import com.example.tbd.models.User;
import com.example.tbd.repositories.UserDAO;
import com.example.tbd.utilities.Validation;

@Transactional
@Service
public class UserService {

    private UserDAO userDAO;

    @Autowired
    public UserService(UserDAO userDAO){
        this.userDAO = userDAO;
    }



    public List<User> getAllUsers(){
        return this.userDAO.findAll();
    }

    public List<User> findUserByName(String name){
        return this.userDAO.findByName(name);
    }

    public User findByUserId(Long id){
        User requestedUser = this.userDAO.findByUserId(id).orElseThrow(()->new RuntimeException("Id does not exist"));
        return requestedUser;
    }


    public User saveNewUser(User newUser){
        User toBeSaved = new User();
        
        

        if(this.userDAO.existsByEmail(newUser.getEmail())){
            throw new RuntimeException("Email Already in Use");
        }

        if(!Validation.nameValidation(newUser.getFirstName())){//Will check that name is only letters no spaces, or numbers or anything else
            throw new RuntimeException("First Name is invalid format: Only letters");
        }

        if(!Validation.nameValidation((newUser.getLastName()))){//Will check 
            throw new RuntimeException("Last Name is invalid format: Only letters");
        }

        toBeSaved.setFirstName(newUser.getFirstName());
        toBeSaved.setLastName(newUser.getLastName());
        toBeSaved.setEmail(newUser.getEmail());
        toBeSaved.setLocation(newUser.getLocation());

        return this.userDAO.save(toBeSaved);

    }


    public void updateUserInfo(Long id, UserUpdateRequest updUser){
        User requestedUser = this.userDAO.findByUserId(id).orElseThrow(()->new RuntimeException("Id does not exist"));
        requestedUser.setFirstName(updUser.getFirstName());
        requestedUser.setLastName(updUser.getLastName());
        requestedUser.setLocation(updUser.getLocation());

        this.userDAO.save(requestedUser);
    }

    public void deleteUserById(Long id){
        User requestedUser = this.userDAO.findByUserId(id).orElseThrow(()->new RuntimeException("Id does not exist"));

        this.userDAO.deleteByUserId(id);

    }




}
