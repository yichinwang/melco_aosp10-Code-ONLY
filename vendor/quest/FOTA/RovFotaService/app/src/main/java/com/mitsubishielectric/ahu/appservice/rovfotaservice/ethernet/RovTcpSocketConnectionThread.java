/**
 * @file RovTcpSocketConnectionThread.java
 * @brief RovTcpSocketConnectionThread responsible for creating socket connection
 * via TCP protocol.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Nidheesh
 */

package com.mitsubishielectric.ahu.appservice.rovfotaservice.ethernet;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.RovFotaServiceConstants;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.RovFotaServiceLogId;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.soad.RovWhatsNew;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.soad.SoAdMessage;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.soad.SoAdParser;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/**
 * @brief RovTcpSocketConnectionThread.java:
         RovTcpSocketConnectionThread responsible for creating socket connection via TCP protocol.
 */
public class RovTcpSocketConnectionThread extends ConnectionThread {

    /**
     * Interface for communicating to {@link RovEthernetManager}
     */
    private final IRovEthernet mIRovEthernet;
    /**
     * Background thread which create TCP connection to Server Socket
     */
    private Thread mThread;

    /**
     * Background thread which reads TCP message
     */
    private Thread mReaderThread;
    /**
     * Socket instance acting as TCP Server Socket.
     */
    private ServerSocket mServerSocket;
    /**
     * Socket instance communicating to Socket.
     */
    private Socket mSocket;

    /**
     * Constructor of RovTcpSocketConnectionThread.
     *
     * @param iRovEthernet -> instance of {@link IRovEthernet}
     */
    public RovTcpSocketConnectionThread(IRovEthernet iRovEthernet) {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                " RovTcpSocketConnectionThread ");
        MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_TCP_CONNECTION_THREAD_CONSTRUCTOR_CALLED,
                "RovTcpSocketConnectionThread Constructor Called");
        this.mIRovEthernet = iRovEthernet;
        TraceLog.exitLog();
    }

    /**
     * Method for opening socket connection, called from {@link RovEthernetManager}
     */
    @Override
    public void openSocket() {
        TraceLog.entryLog();
        mThread = new Thread(this);
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                "open TCP Socket thread: " + mThread);
        MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_OPEN_TCP_SOCKET,
                "open TCP Socket thread: " + mThread);
        mThread.start();
        TraceLog.exitLog();
    }

    /**
     * Implement method of thread, executed when START is invoked.
     */
    @Override
    public void run() {
        TraceLog.entryLog();
        MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_TCP_CONNECTION_THREAD_STARTED,
                "RovTcpSocketConnectionThread Started ");
        try {
            mServerSocket = new ServerSocket(PORT);
            mSocket = mServerSocket.accept();

            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    "Socket created Port " + mServerSocket);
            MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_TCP_IP_AND_PORT,
                    "Socket created : port " + mServerSocket);

            mReaderThread = new Thread(new SocketReadingThread());
            mReaderThread.start();
        } catch (IOException e) {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    " IOException occurred while creating TCP Socket " + e.getMessage());
            MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_EXCEPTION_WHILE_TCP_SOCKET_INITIALIZATION,
                    "IOException occurred while creating TCP Socket ");
        }

        TraceLog.exitLog();
    }

    /**
     * Method for closing TCP socket
     */
    public void closeSocket() {
        TraceLog.entryLog();
        try {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    " closeSocket " + mSocket);
            MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_TCP_SOCKET_CLOSED,
                    " closeSocket  " + mSocket);
            if (mSocket != null && !mSocket.isClosed()) {
                mSocket.close();
                mSocket = null;
            }
        } catch (IOException e) {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    " IOException occurred while closing TCP Socket " + e.getMessage());
            MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_TCP_EXCEPTION_WHILE_SOCKET_CLOSED,
                    "IOException occurred while closing TCP Socket ");
        }

        try {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    " close ServerSocket " + mServerSocket);
            MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_TCP_SERVER_SOCKET_CLOSE,
                    " close ServerSocket  " + mServerSocket);
            if (mServerSocket != null && !mServerSocket.isClosed()) {
                mServerSocket.close();
                mServerSocket = null;
            }
        } catch (IOException e) {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    " IOException occurred while closing TCP ServerSocket " + e.getMessage());
            MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_TCP_EXCEPTION_WHILE_SERVER_SOCKET_CLOSE,
                    "IOException occurred while closing TCP ServerSocket ");
        }
        mReaderThread = null;
        mThread = null;
        TraceLog.exitLog();
    }

    /**
     * Thread which is responsible for reading data from input stream of socket.
     */
    class SocketReadingThread implements Runnable {

        /**
         * Constructor of SocketReadingThread.
         */
        public SocketReadingThread() {
            TraceLog.entryLog();
            MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_TCP_SOCKET_READING_THREAD_CONSTRUCTOR);
            TraceLog.exitLog();
        }

        /**
         * Implement method of thread, executed when START is invoked.
         */
        @Override
        public void run() {
            TraceLog.entryLog();
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    " Inside run method of Socket Reading Thread ");
            MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_TCP_INSIDE_RUN);
            int endOfStream = -1;
            byte[] buffer = new byte[2048];
            boolean hasMoreBytesToRead = false;
            int messageTotalLength = 0;
            int receivedMessageLength = 0;
            Charset charset = StandardCharsets.UTF_8;
            try {
                while (mSocket != null && !mSocket.isClosed()) {
                    while (mSocket != null && mSocket.getInputStream().read(buffer) > endOfStream) {
                        if (hasMoreBytesToRead) {
                            RovWhatsNew whatsNew = (RovWhatsNew) SoAdParser.parseTcpMessageWithoutHeader(buffer,
                                    charset);
                            String message = whatsNew.getWhatsNewString();
                            saveWhatsNewMessage(message, true);

                            receivedMessageLength = message.length() + receivedMessageLength;
                            hasMoreBytesToRead = receivedMessageLength < messageTotalLength;

                            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                                    "Sequential receivedMessageLength " + receivedMessageLength
                                            + " messageTotalLength " + messageTotalLength
                                            + " hasMoreBytesToRead " + hasMoreBytesToRead);
                            MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_TCP_SEQUENCE_MSG_SIZE,
                                    "Sequential receivedMessageLength " + receivedMessageLength
                                            + " messageTotalLength " + messageTotalLength
                                            + " hasMoreBytesToRead " + hasMoreBytesToRead);
                            Arrays.fill(buffer, (byte) 0);
                        } else if (SoAdParser.getMessagePduId(buffer) == SoAdParser.SOAD_MSG_FOTA_WHATS_NEW) {
                            SoAdMessage soAdMessage = SoAdParser.parseTcpMessage(buffer);
                            if (soAdMessage.getDataPacketLength() > SoAdParser.SOAD_MSG_REQUIRED_LENGTH) {
                                RovWhatsNew whatsNew = (RovWhatsNew) soAdMessage;
                                String message = whatsNew.getWhatsNewString();
                                saveWhatsNewMessage(message, false);

                                charset = whatsNew.getCharacterSet();
                                messageTotalLength = whatsNew.getWhatsNewStringLength();
                                receivedMessageLength = message.length();
                                hasMoreBytesToRead = receivedMessageLength < messageTotalLength;

                                TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                                        "receivedMessageLength " + receivedMessageLength
                                                + " messageTotalLength " + messageTotalLength
                                                + " hasMoreBytesToRead " + hasMoreBytesToRead);
                                MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_TCP_MSG_SIZE,
                                        "receivedMessageLength " + receivedMessageLength
                                                + " messageTotalLength " + messageTotalLength
                                                + " hasMoreBytesToRead " + hasMoreBytesToRead);
                            } else {
                                TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                                        "TCP data not of required size " + soAdMessage.getDataPacketLength());
                                MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_TCP_MSG_NOT_OF_REQ_SIZE,
                                        "TCP data not of required size " + soAdMessage.getDataPacketLength());
                            }
                            Arrays.fill(buffer, (byte) 0);
                        } else {
                            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                                    "TCP data not from required PDU/ not sequential data");
                            MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_TCP_MSG_NOT_FROM_REQUIRED_PDU,
                                    "TCP data not from required PDU/ not sequential data");
                        }
                        Thread.sleep(500);
                    }
                    if (messageTotalLength > 0 && messageTotalLength == receivedMessageLength) {
                        break;
                    }
                }
            } catch (InterruptedException | IOException e) {
                TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                        " Exception occurred while reading input stream " + e.getMessage());
                MY_LOGGER_INSTANCE.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_TCP_EXCEPTION_WHILE_READING_FROM_SOCKET,
                        e.getMessage());
                Thread.currentThread().interrupt();
            }
            TraceLog.exitLog();
        }

        /**
         * Method used to save whats new message
         *
         * @param message :              contains value of message
         * @param shouldCombineMessage : should add whats new message with the previous received message.
         */
        private void saveWhatsNewMessage(String message, boolean shouldCombineMessage) {
            TraceLog.entryLog();
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    " Message Received from client Socket and send it to HMI "
                            + message);
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    " shouldCombineMessage " + shouldCombineMessage);
            MY_LOGGER_INSTANCE.info(RovFotaServiceLogId
                            .ROVFOTA_SERVICE_TCP_MESSAGE_RECEIVED_FROM_SOCKET,
                    " shouldCombineMessage " + shouldCombineMessage + " message " + message);
            if (mIRovEthernet != null) {
                TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                        " mIRovEthernet instance is not null ");
                mIRovEthernet.onTcpPacketReceived(message, shouldCombineMessage);
            } else {
                TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                        " mIRovEthernet instance is null ");
                MY_LOGGER_INSTANCE.warn(RovFotaServiceLogId
                                .ROVFOTA_SERVICE_TCP_MESSAGE_ROV_ETHERNET_NULL,
                        " WhatsNew text is empty or null");
            }
            TraceLog.exitLog();
        }
    }
}
