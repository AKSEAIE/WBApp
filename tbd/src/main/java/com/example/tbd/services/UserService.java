package com.example.tbd.services;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.tbd.RequestDTOS.User.UserCreationRequest;
import com.example.tbd.RequestDTOS.User.UserUpdateRequest;
import com.example.tbd.ResponseDTOS.User.UserNameResponse;
import com.example.tbd.ResponseDTOS.User.UserProfileResponse;
import com.example.tbd.mappers.UserMapper;
import com.example.tbd.models.User;
import com.example.tbd.repositories.UserDAO;
import com.example.tbd.utilities.Validation;

@Transactional
@Service
public class UserService {
    
    private UserDAO userDAO;
    private UserMapper userMapper;


    @Autowired
    public UserService(UserDAO userDAO, UserMapper userMapper){
        this.userDAO = userDAO;
        this.userMapper = userMapper;

    }



    public List<User> getAllUsers(){
        return this.userDAO.findAll();
    }

    public List<UserNameResponse> findUserByName(String name){
        return this.userMapper.UserEntitiesToUserNameResponse(this.userDAO.findByName(name));
    }

    public User findByUserId(Long id){
        User requestedUser = this.userDAO.findByUserId(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND, "Id does not exist"));
        return requestedUser;
    }

    public UserProfileResponse findProfileByUserId(Long id){
        return this.userMapper.UserEntityToProfileResponse(findByUserId(id));
    }

    public User saveNewUserOrGetExistingUser(UserCreationRequest newUserInfo){
        System.out.println(newUserInfo.getGoogleSubjectIdentifier());
        return this.userDAO.findByGoogleSubjectIdentifier(newUserInfo.getGoogleSubjectIdentifier()).orElseGet(()->saveNewUser(newUserInfo));
    }

    public User saveNewUser(UserCreationRequest newUserInfo){
        User toBeSaved = new User();

        if(this.userDAO.existsByEmail(newUserInfo.getEmail())){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email Already in Use");
        }

        if(!Validation.nameValidation(newUserInfo.getFirstName())){//Will check that name is only letters no spaces, or numbers or anything else
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "First Name is invalid format: Only letters");
        }

        if(!Validation.nameValidation((newUserInfo.getLastName()))){//Will check 
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Last Name is invalid format: Only letters");
        }

        toBeSaved.setFirstName(newUserInfo.getFirstName());
        toBeSaved.setLastName(newUserInfo.getLastName());
        toBeSaved.setEmail(newUserInfo.getEmail());
        toBeSaved.setGoogleSubjectIdentifier(newUserInfo.getGoogleSubjectIdentifier());

        return this.userDAO.save(toBeSaved);

    }


    public void updateUserInfo(Long id, UserUpdateRequest updUser){
        User requestedUser = this.userDAO.findByUserId(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND, "Id does not exist"));
        requestedUser.setFirstName(updUser.getFirstName());
        requestedUser.setLastName(updUser.getLastName());
        requestedUser.setLocation(updUser.getLocation());

        this.userDAO.save(requestedUser);
    }

    /**
     * Deletion lives in AccountErasureService: a bare row delete here could never work, because
     * messages, reviews and candidacies all hold foreign keys to the user. Kept as a pointer so
     * the next person looking for it in the obvious place finds where it went.
     */
    public void deleteUserById(Long id){
        throw new UnsupportedOperationException("Use AccountErasureService.erase(userId)");
    }




}
