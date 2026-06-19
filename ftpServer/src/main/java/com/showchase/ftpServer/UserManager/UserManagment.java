package com.showchase.ftpServer.UserManager;

import org.apache.ftpserver.ftplet.UserManager;
import org.apache.ftpserver.usermanager.PropertiesUserManagerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

import java.io.File;

@Configuration
public class UserManagment {

    private UserManager userManager;

    @Bean
    public UserManager getUserManager(){
        PropertiesUserManagerFactory userManagerFactory = new PropertiesUserManagerFactory();

        File userFile = new File("ftp-users.properties");  //bhai pta ni kaise, but it works

        userManagerFactory.setFile(userFile);


        System.out.println(userFile.getAbsolutePath()); //just to chk

        userManager=userManagerFactory.createUserManager();

        return userManager;

    }



}
