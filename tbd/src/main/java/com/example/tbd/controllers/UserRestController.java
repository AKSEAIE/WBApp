package com.example.tbd.controllers;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.example.tbd.RequestDTOS.User.UserUpdateRequest;
import com.example.tbd.ResponseDTOS.User.UserNameResponse;
import com.example.tbd.ResponseDTOS.User.UserProfileResponse;
import com.example.tbd.mappers.UserMapper;
import com.example.tbd.services.AccountErasureService;
import com.example.tbd.services.UserService;

@RestController
@RequestMapping("/user")
public class UserRestController {
    private UserService userService;

    private AccountErasureService accountErasureService;

    @Autowired
    public UserRestController(UserService userService, UserMapper userMapper, AccountErasureService accountErasureService){
        this.userService = userService;
        this.accountErasureService = accountErasureService;
    }

    @GetMapping("/me")
    public ResponseEntity<UserProfileResponse> getCurrentUser(@AuthenticationPrincipal Long authenticatedUserId){
        HttpHeaders header = new HttpHeaders();
        header.add("User", authenticatedUserId.toString());
        return new ResponseEntity<UserProfileResponse>(this.userService.findProfileByUserId(authenticatedUserId), header, HttpStatus.ACCEPTED);
    }

    @GetMapping("/search/name/{name}")
    public ResponseEntity<List<UserNameResponse>> getUserByName(@PathVariable String name){
        HttpHeaders header = new HttpHeaders();
        header.add("User Name", name);
        return new ResponseEntity<List<UserNameResponse>>(this.userService.findUserByName(name), header, HttpStatus.ACCEPTED);
    }

    @PatchMapping("/change/update/{userId}")
    public ResponseEntity<String> updateExistingUser(@PathVariable Long userId, @RequestBody UserUpdateRequest newUserInfo, @AuthenticationPrincipal Long authenticatedUserId){
        if(!userId.equals(authenticatedUserId)){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not authorized to update this user");
        }
        HttpHeaders header = new HttpHeaders();
        header.add("Updated User", newUserInfo.getFirstName() + " " + newUserInfo.getLastName());
        this.userService.updateUserInfo(userId, newUserInfo);
        return new ResponseEntity<String>(newUserInfo.getFirstName() + " " + newUserInfo.getLastName(), header, HttpStatus.ACCEPTED);
    }

    @DeleteMapping("/change/delete/{userId}")
    public ResponseEntity<String> deleteExistingUser(@PathVariable Long userId, @AuthenticationPrincipal Long authenticatedUserId){
        if(!userId.equals(authenticatedUserId)){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not authorized to delete this user");
        }
        HttpHeaders header = new HttpHeaders();
        header.add("User Deleted", "Deleted");
        this.accountErasureService.erase(userId);
        return new ResponseEntity<String>("Successfully deleted user", header, HttpStatus.ACCEPTED);
    }
}
