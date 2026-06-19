package com.showchase.ftpClient.controller;

import com.showchase.ftpClient.service.FtpClientService;
import org.apache.catalina.User;
import org.apache.commons.net.ftp.FTPClient;
import org.apache.commons.net.ftp.FTPFile;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class FtpController {

    private final FtpClientService ftpClientService;


    String loggedInUsername;
    private boolean isLoggedIn = false;
    private FTPClient ftpClientMOD;


    @ModelAttribute
    public void addGlobalAttributes(Model model) {
        model.addAttribute("isLoggedIn", isLoggedIn);
    }


    @Autowired
    public FtpController(FtpClientService ftpClientService) {
        this.ftpClientService = ftpClientService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("isLoggedIn", isLoggedIn);
        return "ftp";
    }

    @PostMapping("/connect")
    public String connect(@RequestParam String username,@RequestParam String password, Model model) {
        try {
            ftpClientMOD = ftpClientService.getFTPClient(username, password);
            isLoggedIn = ftpClientMOD.login(username,password);
            System.out.println("the logged in status is "+isLoggedIn+ " #222 at connect");

            loggedInUsername = username;

            model.addAttribute("username",username);
            model.addAttribute("message", "Connected Successfully to FTP Server");
            model.addAttribute("isLoggedIn", true);
        } catch (Exception e) {
            System.out.println(username+password);
            model.addAttribute("message", "Connection Failed: " + e.getMessage());
            model.addAttribute("isLoggedIn", false);
        }
        return "ftp";
    }

    @PostMapping("/disconnect")
    public String disconnect(Model model) {
        try {
            if (ftpClientMOD!=null && ftpClientMOD.isConnected()) {
                ftpClientService.disconnect(loggedInUsername);
                System.out.println("the client with un "+(String) model.getAttribute("username")+" has been discnnected and removes form hashmap");
            }
            isLoggedIn=false;
            System.out.println("the logged in status is "+isLoggedIn+ " #223 at disconnect");
            model.addAttribute("message", "Disconnected Successfully");
        } catch (IOException e) {
            model.addAttribute("message", "Error while disconnecting: " + e.getMessage());
        }
        model.addAttribute("isLoggedIn", false);


        return "ftp";
    }




    @GetMapping("/list")
    public String listFiles(@RequestParam(required=false, defaultValue="/") String path,
                            Model model) {
        if (!isLoggedIn || ftpClientMOD==null) {
            model.addAttribute("message", "connect first");
            System.out.println("the logged in status is "+isLoggedIn+ " #224 at list");

            return "ftp";
        }

        try {
            List<Map<String, Object>> fileList = new ArrayList<>();
            FTPFile[] files = ftpClientMOD.listFiles(path);

            for (FTPFile file : files) {
                Map<String, Object> fileMap = new HashMap<>();
                fileMap.put("name",file.getName());
                fileMap.put("type",file.isDirectory() ? "DIR" : "FILE");
                fileMap.put("size",file.getSize());
                fileMap.put("path",path + (path.endsWith("/") ? "" : "/") + file.getName());
                fileList.add(fileMap);
            }

            model.addAttribute("files", fileList);
            model.addAttribute("currentPath", path);
            model.addAttribute("isLoggedIn", true);


        } catch (Exception e) {
            model.addAttribute("message", "list file error occured" + e.getMessage());
        }
        return "ftp";
    }




    @PostMapping("/createdirectory")
    public String createDirectory(@RequestParam String dirPath,Model model) {
        if (!isLoggedIn) {
            model.addAttribute("message", "connect first");
            System.out.println("the logged in status is "+isLoggedIn+ " #225 at create dir");
            return "ftp";
        }
        try {


            ftpClientService.createDirectory(ftpClientMOD, dirPath);
            model.addAttribute("message", "Directory created: " + dirPath);

            System.out.println("login status "+isLoggedIn);

        } catch (Exception e) {
            model.addAttribute("message", "Failed to create directory: " + e.getMessage());
        }
        return "ftp";
    }



    @PostMapping("/upload")
    public String uploadFile(@RequestParam("file") MultipartFile file,@RequestParam(required=false,defaultValue="/") String remotePath,Model model) {

        if (!isLoggedIn) {
            model.addAttribute("message", "connect first");
            System.out.println("the logged in status is "+isLoggedIn+ " #227 at uplaod");
            return "ftp";
        }


        try {

            File tempFile=File.createTempFile("upload-",file.getOriginalFilename());
            file.transferTo(tempFile);

            String pp="";
            if(remotePath.endsWith("/")){
                pp=remotePath+file.getOriginalFilename();
            }else{
                pp=remotePath+"/"+file.getOriginalFilename();
            }


            ftpClientService.uplaodFile(ftpClientMOD, tempFile.getAbsolutePath(), pp);



            tempFile.delete();

            model.addAttribute("message", "File uploaded successfully: " + file.getOriginalFilename());
        } catch (Exception e) {
            model.addAttribute("message", "Upload failed: " + e.getMessage());
        }
        return "ftp";
    }



    @PostMapping("/rename")
    public String renameFile(@RequestParam String oldPath,@RequestParam String newPath,Model model) {

        if (!isLoggedIn) {
            model.addAttribute("message","connect first");
            return "ftp";
        }

        try {
            ftpClientService.renameFile(ftpClientMOD,oldPath,newPath);
            model.addAttribute("message","Renamed successfully");
        } catch (Exception e) {

            model.addAttribute("message","Rename failed: " + e.getMessage());
        }
        return "ftp";
    }



    //no idea bhai
    //theOG
    // downloaded files r stored as in a byte array format



    @GetMapping("/download")
    public ResponseEntity<byte[]> downloadFile(@RequestParam String filePath) {

        if (!isLoggedIn||ftpClientMOD == null) {
            return ResponseEntity.badRequest().build();
        }


        try {

            byte[] data=ftpClientService.downlaodFile(filePath, ftpClientMOD); // downloaded files byte arr me sotred he


            String fileName=filePath.substring(filePath.lastIndexOf('/') + 1);



            // theOG

            return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"").contentType(MediaType.APPLICATION_OCTET_STREAM).body(data);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }



    @PostMapping("/delete-file")
    public String deleteFile(@RequestParam String filePath, Model model) {

        if (!isLoggedIn) {
            model.addAttribute("message","connect first");
            return "ftp";
        }


        try {

            ftpClientService.deleteFile(filePath, ftpClientMOD);
            model.addAttribute("message", "File deleted: " + filePath);

        } catch (Exception e) {
            model.addAttribute("message", "Delete failed: " + e.getMessage());
        }
        return "ftp";
    }




    @PostMapping("/delete-directory")
    public String deleteDirectory(@RequestParam String dirPath, Model model) {
        if (!isLoggedIn) {
            model.addAttribute("message", "connect first");
            return "ftp";
        }

        try {


            ftpClientService.deleteDirectory(ftpClientMOD, dirPath);
            model.addAttribute("message", "Directory deleted: " + dirPath);


        } catch (Exception e) {
            model.addAttribute("message", "Directory delete failed: " + e.getMessage());
        }
        return "ftp";
    }
}