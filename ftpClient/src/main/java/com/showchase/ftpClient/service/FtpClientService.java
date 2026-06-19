package com.showchase.ftpClient.service;

import org.apache.commons.net.ProtocolCommandEvent;
import org.apache.commons.net.ProtocolCommandListener;
import org.apache.commons.net.ftp.FTPClient;
import org.apache.commons.net.ftp.FTPFile;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class FtpClientService {

    private final Map<String, FTPClient> clientMap = new ConcurrentHashMap<>();

    @Value("localhost")
    String host;

    int port=2009;

    public FTPClient getFTPClient(String username, String password) throws IOException {

        FTPClient existing=clientMap.get(username);
        if(existing!=null && existing.isConnected()){
            try {
                if(existing.sendNoOp()) return existing;
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

        }

        FTPClient ftpClient = new FTPClient();

        ProtocolCommandListener protocolCommandListener = new ProtocolCommandListener() {
            @Override
            public void protocolCommandSent(ProtocolCommandEvent protocolCommandEvent) {
                String toPrint = protocolCommandEvent.getCommand() + protocolCommandEvent.getMessage();
                System.out.print(toPrint);
            }

            @Override
            public void protocolReplyReceived(ProtocolCommandEvent protocolCommandEvent) {
                String toPrint = protocolCommandEvent.getCommand() + protocolCommandEvent.getMessage();
                System.out.print(toPrint);
            }
        };

        ftpClient.addProtocolCommandListener(protocolCommandListener);

        ftpClient.connect(host, port);
        ftpClient.login(username, password);
        ftpClient.enterLocalPassiveMode();

        clientMap.put(username, ftpClient);

        return ftpClient;
    }


    public void printTree(String path, FTPClient ftpClient) throws Exception {
        for (FTPFile ftpFile : ftpClient.listFiles(path)) {
            System.out.println();
            System.out.printf("[printTree][%d]\n", System.currentTimeMillis());
            System.out.printf("[printTree][%d] Get name : %s \n", System.currentTimeMillis(), ftpFile.getName());
            System.out.printf("[printTree][%d] Get timestamp : %s \n", System.currentTimeMillis(), ftpFile.getTimestamp().getTimeInMillis());
            System.out.printf("[printTree][%d] Get group : %s \n", System.currentTimeMillis(), ftpFile.getGroup());
            System.out.printf("[printTree][%d] Get link : %s \n", System.currentTimeMillis(), ftpFile.getLink());
            System.out.printf("[printTree][%d] Get user : %s \n", System.currentTimeMillis(), ftpFile.getUser());
            System.out.printf("[printTree][%d] Get type : %s \n", System.currentTimeMillis(), ftpFile.getType());
            System.out.printf("[printTree][%d] Is file : %s \n", System.currentTimeMillis(), ftpFile.isFile());
            System.out.printf("[printTree][%d] Is directory : %s \n", System.currentTimeMillis(), ftpFile.isDirectory());
            System.out.printf("[printTree][%d] Formatted string : %s \n", System.currentTimeMillis(), ftpFile.toFormattedString());
            System.out.println();

            if (ftpFile.isDirectory()) {
                printTree(path + File.separator + ftpFile.getName(), ftpClient);
            }
        }


    }


    public void createDirectory(FTPClient ftpClient, String path) throws Exception {
        boolean iscreated = ftpClient.makeDirectory(path);
        System.out.println("directroy creation status " + iscreated);

    }

    public  void uplaodFile(FTPClient ftpClient,String path,String remotepath) throws IOException {
        FileInputStream fileInputStream= new FileInputStream(path);

        boolean status=ftpClient.storeFile(remotepath,fileInputStream);
        fileInputStream.close();
        System.out.println("file uplaod status is "+status);

    }
    public void renameFile(FTPClient ftpClient,String opath,String npath) throws IOException {


        boolean status=ftpClient.rename(opath,npath);

        System.out.println("the file rename success staus "+ status);
    }

    public byte[] downlaodFile(String path,FTPClient ftpClient) throws IOException {
        ByteArrayOutputStream byteArrayOutputStream= new ByteArrayOutputStream();
        boolean status =ftpClient.retrieveFile(path,byteArrayOutputStream);
        System.out.println("the file is downaloed succses " + status);
        return byteArrayOutputStream.toByteArray();
    }
    public void deleteFile(String path ,FTPClient ftpClient) throws IOException {
        boolean status=ftpClient.deleteFile(path);
        System.out.println("file deleted status "+status);

    }public void deleteDirectory (FTPClient ftpClient,String path) throws IOException {
        boolean status=ftpClient.removeDirectory(path);
        System.out.println("the directory has been deleted succus status "+status);
    }


    public void disconnect(String username) throws IOException {
        FTPClient client = clientMap.remove(username);
        if (client != null && client.isConnected()) {
            client.logout();
            client.disconnect();
        }
    }

}
