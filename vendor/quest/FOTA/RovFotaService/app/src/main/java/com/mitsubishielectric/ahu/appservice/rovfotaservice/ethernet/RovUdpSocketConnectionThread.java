/**
 * @file RovUdpSocketConnectionThread.java
 * @brief RovUdpSocketConnectionThread responsible for creating socket connection
 * via TCP protocol.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Nidheesh
 */

package com.mitsubishielectric.ahu.appservice.rovfotaservice.ethernet;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.RovFotaServiceConstants;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.RovFotaServiceLogId;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.soad.RovDisplayStatus;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.soad.SoAdMessage;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.soad.SoAdParser;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;

/**
 * @brief RovUdpSocketConnectionThread.java:
 *        RovUdpSocketConnectionThread responsible for creating socket connection via TCP protocol.
 */
public class RovUdpSocketConnectionThread extends ConnectionThread {

    /**
     * Background thread which create UDP connection to Server Socket
     */
    private Thread mThread;

    /**
     * Instance of UDP Socket
     */
    private DatagramSocket mUdpDatagramSocket = null;

    /**
     * Interface for communicating to {@link RovEthernetManager}
     */
    private IRovEthernet mIRovEthernet;

    /**
     * Constructor of RovUdpSocketConnectionThread.
     *
     * @param iRovEthernet -> instance of {@link IRovEthernet}
     */
    public RovUdpSocketConnectionThread(IRovEthernet iRovEthernet) {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                " RovUdpSocketConnectionThread ");
        MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_UDP_CONNECTION_THREAD_CONSTRUCTOR_CALLED,
                "RovUdpSocketConnectionThread Constructor Called");
        this.mIRovEthernet = iRovEthernet;
        TraceLog.exitLog();
    }

    /**
     * Method for opening socket connection, called from {@link RovEthernetManager}
     */
    @Override
    public void openSocket() {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                " open UDP Socket  ");
        MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_OPEN_UDP_SOCKET,
                "open UDP Socket");
        mThread = new Thread(this);
        mThread.start();
        TraceLog.exitLog();
    }

    /**
     * Closing the UDP socket thread
     */
    @Override
    void closeSocket() {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE, " closeSocket");
        if (mUdpDatagramSocket != null && !mUdpDatagramSocket.isClosed()) {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    " mUdpDatagramSocket is not null  ");
            MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_UDP_SOCKET_IS_NOT_NULL,
                    "mUdpDatagramSocket is not null");
            mUdpDatagramSocket.close();
            mUdpDatagramSocket = null;
        } else {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    " mUdpDatagramSocket is null  ");
            MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_UDP_SOCKET_IS_NULL,
                    "mUdpDatagramSocket is null ");
        }
        mThread = null;
    }

    /**
     * Implement method of thread, executed when START is invoked.
     */
    @Override
    public void run() {
        TraceLog.entryLog();
        MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_UDP_CONNECTION_THREAD_STARTED,
                "RovUdpSocketConnectionThread Started ");

        try {
            mUdpDatagramSocket = new DatagramSocket(PORT);

            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    " Port " + PORT);
            MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_UDP_IP_AND_PORT,
                    " port " + PORT);
            while (!mUdpDatagramSocket.isClosed()) {
                try {
                    byte[] message = new byte[11];
                    DatagramPacket packet = new DatagramPacket(message, message.length);
                    TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                            "mUdpDatagramSocket is not null,so Waiting to receive data from UDP socket ");
                    MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_UDP_PACKET_WAITING,
                            "Waiting to receive data from UDP socket ");
                    mUdpDatagramSocket.receive(packet);

                    TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                            "Data received from UDP socket " + message.length);
                    MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_UDP_PACKET_RECEIVED,
                            "Data received from UDP socket " + message.length);

                    int messagePduId = SoAdParser.getMessagePduId(message);
                    if (messagePduId == SoAdParser.SOAD_MSG_FOTA_DISPLAY_STATUS) {
                        SoAdMessage soAdMessage = SoAdParser.parseUdpMessage(message);
                        if (soAdMessage.getDataPacketLength() >= SoAdParser.SOAD_MSG_REQUIRED_LENGTH) {
                            RovDisplayStatus displayStatus = (RovDisplayStatus) soAdMessage;
                            int percentage = displayStatus.getProgress();
                            int remainingTime = displayStatus.getTimeRemaining();
                            int estimatedTime = displayStatus.getEstimatedCompletionTime();

                            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                                    "per " + percentage + " timeRe " + remainingTime
                                            + " est " + estimatedTime);
                            MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_UDP_PACKET_AFTER_CONVERTION,
                                    "per " + percentage + " timeRe " + remainingTime
                                            + " est " + estimatedTime);

                            if (mIRovEthernet != null) {
                                TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                                        "mIRovEthernet is not null ");
                                mIRovEthernet.onUdpPacketReceived(percentage, remainingTime, estimatedTime);
                            }
                        } else {
                            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                                    "UDP data not of required size " + soAdMessage.getDataPacketLength());
                            MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_UDP_MSG_NOT_OF_REQ_SIZE,
                                    "UDP data not of required size " + soAdMessage.getDataPacketLength());
                        }
                    } else {
                        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                                "UDP data not from required PDU " + messagePduId);
                        MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_UDP_MSG_NOT_FROM_REQUIRED_PDU,
                                "UDP data not from required PDU " + messagePduId);
                    }
                } catch (IOException e) {
                    TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE, "IOException  " + e);
                    return;
                }
            }
        } catch (IOException e) {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    " IOException occurred while creating DataGram Socket " + e);
            MY_LOGGER_INSTANCE.info(RovFotaServiceLogId.ROVFOTA_SERVICE_EXCEPTION_WHILE_DATAGRAM_SOCKET_INITIALIZATION,
                    "IOException occurred while creating DataGram Socket ");
        }
        TraceLog.exitLog();
    }
}
