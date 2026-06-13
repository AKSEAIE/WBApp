package com.example.tbd.controllers;
import java.util.List;
import com.example.tbd.models.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.tbd.RequestDTOS.User.UserCreationRequest;
import com.example.tbd.RequestDTOS.User.UserUpdateRequest;
import com.example.tbd.ResponseDTOS.User.UserNameResponse;
import com.example.tbd.mappers.UserMapper;
import com.example.tbd.services.UserService;

@RestController
@RequestMapping("/user")
public class UserRestController {
    private UserService userService;
    private UserMapper userMapper;

    @Autowired
    public UserRestController(UserService userService, UserMapper userMapper){
        this.userService = userService;
        this.userMapper = userMapper;
    }

    @GetMapping("/search/name/{name}")
    public ResponseEntity<List<UserNameResponse>> getUserByName(@PathVariable String name){
        HttpHeaders header = new HttpHeaders();
        header.add("User Name", name);
        return new ResponseEntity<List<UserNameResponse>>(this.userMapper.UserEntitiesToUserNameResponse(this.userService.findUserByName(name)), header, HttpStatus.ACCEPTED);
    }

    @PostMapping("/add")
    public ResponseEntity<String> createNewUser(@RequestBody UserCreationRequest newUserInfo){
        HttpHeaders header = new HttpHeaders();
        header.add("New User", newUserInfo.getFirstName() + " " + newUserInfo.getLastName());
        User newUser = this.userService.saveNewUser(this.userMapper.UserCreationRequestToUserEntity(newUserInfo));
        return new ResponseEntity<String>(newUser.getFirstName() + " " + newUser.getLastName(), header, HttpStatus.ACCEPTED);
    }

    @PatchMapping("/change/update/{userId}")
    public ResponseEntity<String> updateExistingUser(@PathVariable Long userId, @RequestBody UserUpdateRequest newUserInfo){
        HttpHeaders header = new HttpHeaders();
        header.add("Updated User", newUserInfo.getFirstName() + " " + newUserInfo.getLastName());
        this.userService.updateUserInfo(userId ,this.userMapper.UserUpdateRequestToUserEntity(newUserInfo));
        return new ResponseEntity<String>(newUserInfo.getFirstName() + " " + newUserInfo.getLastName(), header, HttpStatus.ACCEPTED);
    }

    @DeleteMapping("/change/delete/{userId}")
    public ResponseEntity<String> deleteExistingUser(@PathVariable Long userId){
        HttpHeaders header = new HttpHeaders();
        header.add("User Deleted", "Deleted");
        this.userService.deleteUserById(userId);
        return new ResponseEntity<String>("Successfully deleted user", header, HttpStatus.ACCEPTED);
    }
}
