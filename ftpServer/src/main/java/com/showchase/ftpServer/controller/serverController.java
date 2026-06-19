package com.showchase.ftpServer.controller;

import com.showchase.ftpServer.ftpServer.FTPserver;
import org.apache.ftpserver.ftplet.User;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class serverController {

    FTPserver ftPserver;


    @PostMapping("/api/users")
    public ResponseEntity<String> createUser(
            @RequestParam String username,
            @RequestParam String password
    ){

        try{
            User user = ftPserver.addUser(username,password);
            return ResponseEntity.ok("User with username "+username+" has been created");
        }catch (Exception e){
            return ResponseEntity.badRequest().body("failed "+e.getMessage());
        }

    }

}
