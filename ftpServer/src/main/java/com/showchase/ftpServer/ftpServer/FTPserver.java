package com.showchase.ftpServer.ftpServer;
import com.showchase.ftpServer.UserManager.UserManagment;
import com.showchase.ftpServer.debug.DebugFtplet;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.apache.ftpserver.ConnectionConfigFactory;
import org.apache.ftpserver.DataConnectionConfigurationFactory;
import org.apache.ftpserver.FtpServer;
import org.apache.ftpserver.FtpServerFactory;
import org.apache.ftpserver.ftplet.*;
import org.apache.ftpserver.listener.ListenerFactory;
import org.apache.ftpserver.usermanager.impl.BaseUser;
import org.apache.ftpserver.usermanager.impl.ConcurrentLoginPermission;
import org.apache.ftpserver.usermanager.impl.WritePermission;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class FTPserver {

    FtpServer ftpServer;

    @Autowired
    UserManagment userManagent;

    int port=2009;
    @Value("localhost")  //i have to chngae this in production
    String host;

    @Value("/home/harshal/ftp")
    String homeDirectory;

    @Autowired
    DebugFtplet debugFtplet;


    // that user creation shudnt be in the bean, it shud be only called once , not everythime the server tries tp update things

    @PostConstruct
    public void initUsers() {
        try {
            UserManager um = userManagent.getUserManager();
            um.save(addUser("sana", "sana"));
            um.save(addUser("harshal", "harshal"));
            um.save(addUser("harshal1","harshal1"));
            System.out.println("Users initialized");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Bean
    public FtpServer ftPserver(){

        FtpServerFactory ftpServerFactory= new FtpServerFactory();

        ConnectionConfigFactory connectionConfigFactory= new ConnectionConfigFactory();

        connectionConfigFactory.setMaxThreads(10);
        connectionConfigFactory.setMaxLogins(10);
        connectionConfigFactory.setAnonymousLoginEnabled(true);
        connectionConfigFactory.setLoginFailureDelay(500);
        connectionConfigFactory.setLoginFailureDelay(500);



        ftpServerFactory.setConnectionConfig(connectionConfigFactory.createConnectionConfig());

        ListenerFactory listenerFactory= new ListenerFactory();

        listenerFactory.setPort(port); // heere port is 2111
        listenerFactory.setIdleTimeout(600);              // 10 minutes for control connection
//        listenerFactory.setDataConnectionIdleTimeout(300);
        DataConnectionConfigurationFactory dataConnectionConfigurationFactory= new DataConnectionConfigurationFactory();

        dataConnectionConfigurationFactory.setPassiveExternalAddress(host);
        dataConnectionConfigurationFactory.setPassivePorts("60000-61000");

        listenerFactory.setDataConnectionConfiguration(dataConnectionConfigurationFactory.createDataConnectionConfiguration());

        ftpServerFactory.addListener("default",listenerFactory.createListener());



        UserManager userManager = userManagent.getUserManager();

        createHomeDirectories();


        ftpServerFactory.setUserManager(userManager);

//        try {
//            userManager.save(addUser("harshal","harshal"));
//            System.out.println("firse creat hua user");
//
//            User u = userManager.getUserByName("sana");
//            System.out.println("the hd for sana is ");
//            System.out.println(u.getHomeDirectory());
//
//
//            User u1 = userManager.getUserByName("harshal");
//            System.out.println("the hd for harshal is ");
//            System.out.println(u1.getHomeDirectory());
//
//        }catch(FtpException e){
//            throw new RuntimeException(e);
//        }


        // After creating ftpServerFactory
        Map<String, Ftplet> ftplets = new HashMap<>();
        ftplets.put("debug", debugFtplet);   // inject your bean
        ftpServerFactory.setFtplets(ftplets);




        ftpServer=ftpServerFactory.createServer();
        try {
            ftpServer.start();
        } catch (FtpException e) {
            System.out.println("ftp server failed to start hehe");

            throw new RuntimeException(e);
        }
        return ftpServer;
    }


    private void createHomeDirectories() {
        try {
            File home=new File(homeDirectory);
            if (!home.exists()) {
                boolean created=home.mkdirs();

                if(created){
                    System.out.println("Created home directory: " +home.getAbsolutePath());
                }else{
                    System.out.println("home dir not created");
                }

            } else {
                System.out.println("Home directory already exists: " +home.getAbsolutePath());
            }


            File userHome = new File(homeDirectory + "/user");
            if (!userHome.exists()) {
                userHome.mkdirs();
                System.out.println("user home directory created: " +userHome.getAbsolutePath());
            }
        } catch (Exception e) {
            System.err.println("failed to  creating home directories: " + e.getMessage());
        }
    }

    @PreDestroy
    private void killServer(){
        if(ftpServer!=null){
            try {
                ftpServer.stop();
            } catch (Exception e) {
                System.out.println("failed to stop");
                throw new RuntimeException(e);
            }
        }
    }

    public User addUser(String username,String password){
//        UserManagment userManagment= new UserManagment();
        UserManager userManager=userManagent.getUserManager();

        try {

            if(userManager.getUserByName(username)!=null){
                System.out.println("user with username"+username+"already Exists");
                return userManager.getUserByName(username);
            }
            BaseUser user= new BaseUser();
            user.setName(username);
            user.setPassword(password);

            String homePathNew="/tmp/ftp/"+username;

            File homeDIrNew= new File(homePathNew);
            if(!homeDIrNew.exists()){
                homeDIrNew.mkdirs();
                System.out.println("home dir created uing add user : for user : "+username+" "+homeDIrNew.getAbsolutePath());
            }

            user.setHomeDirectory(homeDIrNew.getAbsolutePath());
            user.setEnabled(true);



            /*
            AAge jo bhi permission add krni yhaa se kr dena

            search for :  BHAI PERMISSION

             */

            List<Authority> authorities= new ArrayList<>();

            authorities.add(new WritePermission());
            authorities.add(new ConcurrentLoginPermission(0, 0));


            user.setAuthorities(authorities);
            System.out.println("user with un : "+username+" and home dir "+user.getHomeDirectory()+" has been created ");
            return user;

        } catch (FtpException e) {
            System.out.println("faild to create an user");

            throw new RuntimeException(e);
        }
    }







}
