package com.app.ecom.controller;

import com.app.ecom.dto.UserRequest;
import com.app.ecom.dto.UserResponse;
import com.app.ecom.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/api/users")
    public ResponseEntity<List<UserResponse>> fetchUsers(){
        return ResponseEntity.status(200).body(userService.fetchUsers());
    }

    @PostMapping("/api/users")
    public ResponseEntity<UserResponse> createUser(@RequestBody UserRequest user){
        return ResponseEntity.status(200).body(userService.createUser(user));
    }

    @GetMapping("api/users/{id}")
    public ResponseEntity<Optional<UserResponse>> fetchUserByID(@PathVariable Long id){
        return ResponseEntity.status(200).body(userService.fetchUserByID(id));
    }

    @PutMapping("api/users/{id}")
    public ResponseEntity<String> updateUserByID(@PathVariable Long id, @RequestBody UserRequest user){
        boolean flag = userService.updateUserById(id,user);
        if(flag){
            return new ResponseEntity<>("Update Successful", HttpStatusCode.valueOf(200));
        }else{
            return new ResponseEntity<>("USER NOT FOUND", HttpStatusCode.valueOf(404));
        }
    }

}
