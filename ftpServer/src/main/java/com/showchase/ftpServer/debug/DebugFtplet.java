package com.showchase.ftpServer.debug;

import org.apache.ftpserver.ftplet.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class DebugFtplet extends DefaultFtplet {

    private static final Logger log = LoggerFactory.getLogger(DebugFtplet.class);

    @Override
    public FtpletResult onMkdirStart(FtpSession session, FtpRequest request) throws FtpException, IOException {
        log.info("=== MKD START === User: {} | Path: {}",
                session.getUser() != null ? session.getUser().getName() : "null",
                request.getArgument());
        return FtpletResult.DEFAULT;
    }

    @Override
    public FtpletResult onMkdirEnd(FtpSession session, FtpRequest request) throws FtpException, IOException {
        log.info("=== MKD END === Path: {} | User: {}",
                request.getArgument(),
                session.getUser() != null ? session.getUser().getName() : "null");
        return FtpletResult.DEFAULT;
    }

    @Override
    public FtpletResult afterCommand(FtpSession session, FtpRequest request, FtpReply reply)
            throws FtpException, IOException {

        log.info("=== AFTER COMMAND === {} {} | Reply: {} {}",
                request.getCommand(),
                request.getArgument() != null ? request.getArgument() : "",
                reply.getCode(), reply.getMessage());

        if ("MKD".equals(request.getCommand())) {
            log.info("MKD completed successfully - Session still logged in: {}", session.isLoggedIn());
        }
        return FtpletResult.DEFAULT;
    }

    @Override
    public FtpletResult onDisconnect(FtpSession session) throws FtpException, IOException {
        log.info("=== SESSION DISCONNECTED === User was: {}",
                session.getUser() != null ? session.getUser().getName() : "null");
        return FtpletResult.DEFAULT;
    }
}