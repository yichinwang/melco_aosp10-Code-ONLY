/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    AapBluetoothConnection.java
/// @brief    AapBluetoothConnection.
/// @details  Use to RfcommConnection .
/// @version 1.0
/// @author  zhangshuo
/// @date    2018-06-27
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-06-27               zhangshuo         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.aap.bluetooth;

import static com.google.android.projection.proto.WifiDiscoveryProtos.WifiMessageType.MESSAGE_WIFI_CONNECT_STATUS_BT_VALUE;
import static com.google.android.projection.proto.WifiDiscoveryProtos.WifiMessageType.MESSAGE_WIFI_REQUEST_INFO_BT_VALUE;
import static com.google.android.projection.proto.WifiDiscoveryProtos.WifiMessageType.MESSAGE_WIFI_REQUEST_START_BT_VALUE;
import static com.google.android.projection.proto.WifiDiscoveryProtos.WifiMessageType.MESSAGE_WIFI_RESPONSE_INFO_BT_VALUE;
import static com.google.android.projection.proto.WifiDiscoveryProtos.WifiMessageType.MESSAGE_WIFI_RESPONSE_START_BT_VALUE;
import static com.google.android.projection.proto.WifiDiscoveryProtos.WifiMessageType.MESSAGE_WIFI_VERSION_REQUEST_BT_VALUE;
import static com.google.android.projection.proto.WifiDiscoveryProtos.WifiMessageType.MESSAGE_WIFI_VERSION_RESPONSE_BT_VALUE;

import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.util.concurrent.atomic.AtomicReference;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.os.RemoteException;
import android.os.SystemClock;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;
import android.os.Looper;
import android.util.Log;
import android.util.Pair;
import com.google.android.projection.protocol.GalReceiver;
import com.google.android.projection.proto.Common;
import com.google.android.projection.proto.Common.HeadUnitInfo;
import com.google.android.projection.proto.WifiDiscoveryProtos;
import com.google.android.projection.proto.WifiDiscoveryProtos.MessageStatus;
import com.google.android.projection.proto.WifiDiscoveryProtos.WifiConnectStatus;
import com.google.android.projection.proto.WifiDiscoveryProtos.WifiConstants;
import com.google.android.projection.proto.WifiDiscoveryProtos.WifiChannelType;
import com.google.android.projection.proto.WifiDiscoveryProtos.WifiInfoResponse;
import com.google.android.projection.proto.WifiDiscoveryProtos.WifiSecurityMode;
import com.google.android.projection.proto.WifiDiscoveryProtos.AccessPointType;
import com.google.android.projection.proto.WifiDiscoveryProtos.WifiStartRequest;
import com.google.android.projection.proto.WifiDiscoveryProtos.WifiStartResponse;
import com.google.android.projection.proto.WifiDiscoveryProtos.WifiVersionRequest;
import com.google.android.projection.proto.WifiDiscoveryProtos.WifiVersionResponse;
import com.google.android.projection.proto.WifiDiscoveryProtos.StartRequestReason;
import com.google.protobuf.InvalidProtocolBufferException;
import com.google.protobuf.ByteString;

import com.mitsubishielectric.ahu.appservice.smartprojection.aap.AapController;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.RfcommConnectInfo;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.WifiConnectInfo;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.common.AapConfig;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.AapController;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;

public class AapRfcommConnection {
    private static final String TAG = AapRfcommConnection.class.getSimpleName();
    private static final int LENGTH_SIZE = 2;
    private static final int TYPE_SIZE = 2;
    private static final int HEADER_SIZE = LENGTH_SIZE + TYPE_SIZE;
    private static final int MESSAGE_RESPONSE_WIFI_REQUEST_TIMEOUT = 1;
    private static final int RESPONSE_WIFI_REQUEST_TIMEOUT = 900;
    private static final String USER_REQUEST = "user_request";
    private static final String AUTO_LAUNCH = "auto_launch";
    private static final String AUTOMATIC_RESTART = "automatic_restart";
    private static final String DEFAULT_REASON = "default_reason";

    private AapController mAapController;
    private InputStream mInputStream = null;
    private OutputStream mOutputStream = null;
    private BluetoothSocket mBluetoothSocket = null;
    private CheckWifiStartThread mCheckWifiStartThread = null;
    private ReceiveDataThread mReceiveDataThread = null;
    private RfcommConnectCallbacks mRfcommConnectCallbacks = null;
    private WifiConnectInfo mWifiConnectInfo = null;
    private boolean mIsRevWifiStartResponse = false;
    private boolean mIsRfcommDisconnect = false;
    private boolean mIsMdRequestWifiStart = false;
    private boolean mIsRfcommReconnect = false;
    private boolean mIsMdWifiReqTimeout = false;
    private DeviceMirrorDevice mMirrorDevice = null;
    private HandlerThread mHandlerThread = null;
    private Handler mHandler = null;

    /**
     * AapBluetoothConnection.
     * @param bluetoothSocket Rfcomm connection bluetooth socket.
     * @throws IOException trrows ioexception.
     */
    public AapRfcommConnection(DeviceMirrorDevice device, BluetoothSocket bluetoothSocket) {
        mAapController = AapController.getInstance();
        mIsRevWifiStartResponse = false;
        mMirrorDevice = device;
        mBluetoothSocket = bluetoothSocket;
        mIsRfcommDisconnect = false;
        try {
            if (mBluetoothSocket != null) {
                mInputStream = mBluetoothSocket.getInputStream();
                mOutputStream = mBluetoothSocket.getOutputStream();
            }
        } catch (IOException ioException) {
            LogUtil.warning(TAG,"AapRfcommConnection ioException:"
                + ioException.toString());
        }
    }

    /**
     * update Wireless Socket.
     * @param bluetoothSocket,
     */
    public void updateWirelessSocket(BluetoothSocket bluetoothSocket) {
        LogUtil.verbose(TAG, "update new Socket:" + bluetoothSocket);
        LogUtil.verbose(TAG, "update old Socket:" + mBluetoothSocket);
        LogUtil.verbose(TAG, "update mIsRfcommDisconnect:" + mIsRfcommDisconnect);

        mBluetoothSocket = bluetoothSocket;
        stopRevDataThread();
        mIsRfcommReconnect = true;
        try {
            if (mBluetoothSocket != null) {
                mInputStream = mBluetoothSocket.getInputStream();
                mOutputStream = mBluetoothSocket.getOutputStream();
            }
        } catch (IOException ioException) {
            LogUtil.warning(TAG,"AapRfcommConnection ioException:"
                + ioException.toString());
        }
        /*
        if (mIsRfcommDisconnect) {
            sendVersionRequestMessage();
        } else {
            startRevDataThread();
        }
        */
    }

    public void registerRfcommConnectCallbacks(
        RfcommConnectCallbacks rfcommConnectCallbacks) {
        mRfcommConnectCallbacks = rfcommConnectCallbacks;
        mHandlerThread = new HandlerThread(TAG);
        mHandlerThread.start();
        mHandler = new AapRfcommHandler(mHandlerThread.getLooper());
    }

    public void unRegisterRfcommConnectCallbacks() {
        if (mHandlerThread != null
                && mHandlerThread.getLooper() != null) {
            LogUtil.info(TAG,"unRegisterRfcommConnectCallbacks release handler looper");
            mHandlerThread.getLooper().quit();
            mHandlerThread = null;
            mHandler = null;
        }
        mRfcommConnectCallbacks = null;
    }

    /**
     * Start reading  from Rfcomm socket.
     */
    public void startReadingMessages() {
        LogUtil.verbose(TAG, "startReadingMessages is invoke!");
        try {
            ByteBuffer header = readHeader();
            ByteBuffer payload = readPayload(header);
            handleMessage(header, payload);
        } catch (IOException exception) {
            LogUtil.warning(TAG," startReadingMessages exception:" + exception.toString());
            mIsRfcommDisconnect = true;
            LogUtil.verbose(TAG, "notifyRfcommDisconnect mMirrorDevice: " + mMirrorDevice);
            mWifiConnectInfo = null;
            if (mRfcommConnectCallbacks != null) {
                mRfcommConnectCallbacks.notifyRfcommDisconnect(mMirrorDevice);
            }
            if (mReceiveDataThread != null) {
                mReceiveDataThread.finishReceive();
            }
        }
    }

    /**
     * Start rev data thread.
     */
    private void startRevDataThread() {
        LogUtil.verbose(TAG, "startRevDataThread is invoke!");
        if (mReceiveDataThread != null) {
            stopRevDataThread();
        }
        mReceiveDataThread = new ReceiveDataThread();
        mReceiveDataThread.start();
    }

    /**
     * Stop rev data thread.
     */
    private void stopRevDataThread() {
        LogUtil.verbose(TAG, "stopRevDataThread is invoke!");
        try {
            if (mOutputStream != null) {
                LogUtil.verbose(TAG, "stopRevDataThread mOutputStream close!");
                mOutputStream.close();
            }
            if (mInputStream != null) {
                LogUtil.verbose(TAG, "stopRevDataThread mInputStream close!");
                mInputStream.close();
            }
        } catch (IOException ioException) {
            LogUtil.warning(TAG,"stopRevDataThread ioException:"
                + ioException.toString());
        }
        if (mReceiveDataThread != null) {
            try {
                mReceiveDataThread.finishReceive();
                mReceiveDataThread.join();
            } catch (InterruptedException exception) {
                exception.printStackTrace();
                LogUtil.info(TAG, "stopRevDataThread InterruptedException");
                Thread.currentThread().interrupt();
            }
            mReceiveDataThread = null;
        }
        mOutputStream = null;
        mInputStream = null;
    }

    public class ReceiveDataThread extends Thread {
        private boolean revDataThreadFlag = true;

        public void finishReceive() {
            revDataThreadFlag = false;
        }

        @Override
        public void run() {
            LogUtil.verbose(TAG, "ReceiveDataThread run");
            while (revDataThreadFlag) {
                startReadingMessages();
                SystemClock.sleep(AapConfig.SLEEP_10);
            }
        }
    }

    /**
     * Read buffer header from Rfcomm socket.
     * @return buffer header.
     * @throws IOException io exception.
     */
    private ByteBuffer readHeader() throws IOException {
        return readBytes(HEADER_SIZE);
    }

    /**
     * Read payload from  Rfcomm socket.
     * @param header  buffer header.
     * @return buffer payload.
     * @throws IOException io exception.
     */
    private ByteBuffer readPayload(ByteBuffer header) throws IOException {
        return readBytes(header.getShort(0));
    }

    /**
     * Read Bytes form bluetooth socket.
     * @param size read byte size.
     * @return bytebuffer.
     * @throws IOException io exception.
     */
    private ByteBuffer readBytes(int size) throws IOException {
        ByteBuffer buffer = ByteBuffer.allocate(size);
        while (buffer.hasRemaining()) {
            int bytesRead = mInputStream.read(buffer.array(),
                buffer.position(), buffer.remaining());
            if (bytesRead == -1) {
                LogUtil.verbose(TAG, "Read EOF for RFCOMM to ");
                throw new EOFException();
            }
            buffer.position(buffer.position() + bytesRead);
        }
        buffer.position(0);
        return buffer;
    }

    /**
     * Write bytes to MD.
     * @param bytes.
     * @throws IOException io exception.
     */
    private  void write(byte[] bytes) throws IOException {
        try {
            mOutputStream.write(bytes);
        } catch (IOException exception) {
            throw exception;
        }
    }

    /**
     * Handle Message from MD.
     * @param header.
     * @param payload.
     */
    private void handleMessage(ByteBuffer header, ByteBuffer payload) {
        LogUtil.verbose(TAG, "handleMessage header:" + header.toString());
        if (payload != null) {
            LogUtil.verbose(TAG, "handleMessage payload:" + payload.toString());
        }
        short messageType = header.getShort(LENGTH_SIZE);
        LogUtil.verbose(TAG, "handleMessage messageType:" + messageType);
        switch (messageType) {
            case MESSAGE_WIFI_REQUEST_INFO_BT_VALUE:
                handleRequestInfo();
                break;
            case MESSAGE_WIFI_VERSION_RESPONSE_BT_VALUE:
                handleVersionResponse(payload);
                break;
            case MESSAGE_WIFI_CONNECT_STATUS_BT_VALUE:
                handleConnectStatus(payload);
                break;
            case MESSAGE_WIFI_REQUEST_START_BT_VALUE:
                handleStartRequest();
                break;
            case MESSAGE_WIFI_RESPONSE_START_BT_VALUE:
                handleStartResponse(payload);
                break;
            default:
                LogUtil.warning(TAG, "Received unknown message type="
                    + messageType);
        }
    }

    /**
     * Handle Wifi info request.
     */
    private void handleRequestInfo() {
        WifiConnectInfo wifiInfo = null;
        if (mAapController != null) {
            wifiInfo = mAapController.getWifiApInfo();
        }
        LogUtil.verbose(TAG, "handle MD requested WiFi info:" + wifiInfo);
        if (wifiInfo != null) {
            LogUtil.verbose(TAG, "Send WiFi info ssid:" + wifiInfo.getWifiSsid()
                + " Bssid:" + wifiInfo.getHostBssid());
            if (wifiInfo.getHostBssid() == null) {
                LogUtil.verbose(TAG, "handle MD requested HostBssid is null, connect failed");
                if (mRfcommConnectCallbacks != null) {
                    mRfcommConnectCallbacks.notifyConnetTimeout(mMirrorDevice);
                }
                return;
            }

            try {
                WifiInfoResponse wifiResponse = WifiInfoResponse.newBuilder()
                    .setWifiSsid(wifiInfo.getWifiSsid())
                    .setWifiBssid(wifiInfo.getHostBssid())
                    .setWifiPassword(wifiInfo.getWifiPassword())
                    .setWifiSecurityMode(WifiSecurityMode.WPA2_PERSONAL)
                    .setAccessPointType(AccessPointType.STATIC)
                    .build();
                sendMessage(wifiResponse.toByteArray(), MESSAGE_WIFI_RESPONSE_INFO_BT_VALUE);
            } catch (IOException exception) {
                LogUtil.warning(TAG,"handleRequestInfo exception:" + exception.toString());
            }
        }
    }

    /**
     * Hanle version response.
     * @param message.
     */
    private void handleVersionResponse(ByteBuffer message) {
        if (message == null) {
            LogUtil.info(TAG, "MD sent version response message is null");
            return;
        }
        LogUtil.verbose(TAG, "MD sent version response message:" + message);
        try {
            WifiDiscoveryProtos.WifiVersionResponse response
                = WifiDiscoveryProtos.WifiVersionResponse.parseFrom(ByteString.copyFrom(message));

            LogUtil.verbose(TAG, "device status: " + response.getVersionStatus());
            boolean wirelessSupported = response.getVersionStatus()
                == MessageStatus.STATUS_SUCCESS;
            if (!wirelessSupported) {
                String error = mBluetoothSocket.getRemoteDevice()
                    + " rejected our protocol version: "
                    + response.getVersionStatus();
                if (mRfcommConnectCallbacks != null) {
                    mRfcommConnectCallbacks.notifyWifiSupportState(mMirrorDevice, false, null);
                }
            } else {
                if (response.hasDeviceSerial()) {
                    if (mRfcommConnectCallbacks != null) {
                        mRfcommConnectCallbacks.notifyWifiSupportState(mMirrorDevice, true,
                            response.getDeviceSerial());
                    }
                    LogUtil.verbose(TAG, "device serial: " + response.getDeviceSerial());
                } else {
                    if (mRfcommConnectCallbacks != null) {
                        mRfcommConnectCallbacks.notifyWifiSupportState(mMirrorDevice, true, null);
                    }
                    LogUtil.warning(TAG, "Version response is missing device serial");
                }
                if (mAapController != null) {
                    LogUtil.warning(TAG, "Version response mIsRfcommReconnect:" + mIsRfcommReconnect
                        + " AapController.getLinkStatus():" + mAapController.getLinkStatus()
                        + " mWifiConnectInfo:" + mWifiConnectInfo);
                    if (mIsRfcommReconnect
                        && mAapController.getLinkStatus() == DeviceMirrorConst
                            .DeviceMirrorStatus.LINK_STATUS_ACTIVATING
                        && mWifiConnectInfo != null) {
                        LogUtil.warning(TAG, "Rfcomm reconnect then send wifi start to MD");
                        sendStartRequestMessage(mWifiConnectInfo);
                        mIsRfcommReconnect = false;
                        mWifiConnectInfo = null;
                    }
                }
            }
        } catch (InvalidProtocolBufferException exception) {
            LogUtil.warning(TAG, "handleVersionResponse InvalidProtocolBufferException:"
                + exception.toString());
        }
    }

    /**
     * Handle connect status from Md.
     * @param message.
     */
    private void handleConnectStatus(ByteBuffer message) {
        if (message == null) {
            LogUtil.info(TAG, "Handle Connect Status message is null");
            return;
        }
        LogUtil.verbose(TAG, "Handle Connect Status message!");
        mIsMdRequestWifiStart = false;
        try {
            WifiDiscoveryProtos.WifiConnectStatus status
                = WifiDiscoveryProtos.WifiConnectStatus.parseFrom(ByteString.copyFrom(message));
            LogUtil.info(TAG, "MD sent connection status " + status.getConnectStatus());
            if (status.getConnectStatus() != MessageStatus.STATUS_UNSOLICITED_MESSAGE
                && status.getConnectStatus() != MessageStatus.STATUS_SUCCESS
                && status.getConnectStatus() != MessageStatus.STATUS_NO_COMPATIBLE_VERSION
                && status.getConnectStatus() != MessageStatus.STATUS_WIFI_INACCESSIBLE_CHANNEL
                && status.getConnectStatus() != MessageStatus.STATUS_WIFI_INCORRECT_CREDENTIALS
                && status.getConnectStatus() != MessageStatus.STATUS_PROJECTION_ALREADY_STARTED
                && status.getConnectStatus() != MessageStatus.STATUS_WIFI_DISABLED
                && status.getConnectStatus() != MessageStatus.STATUS_WIFI_NOT_YET_STARTED
                && status.getConnectStatus() != MessageStatus.STATUS_INVALID_HOST
                && status.getConnectStatus() != MessageStatus.STATUS_NO_SUPPORTED_WIFI_CHANNELS
                && status.getConnectStatus() != MessageStatus.STATUS_INSTRUCT_USER_TO_CHECK_THE_PHONE
                && status.getConnectStatus() != MessageStatus.STATUS_PHONE_WIFI_DISABLED
                && status.getConnectStatus() != MessageStatus.STATUS_WIFI_NETWORK_UNAVAILABLE) {
                String errorMessageHint = status.getErrorMessageHint();
                LogUtil.info(TAG, "MD sent connection status errorMessageHint:" + errorMessageHint);
                if ((errorMessageHint == null
                    || (errorMessageHint != null && errorMessageHint.equals("")))) {
                    // R05-249  silently ignore the error
                    return;
                } else {
                    if (!mIsMdRequestWifiStart) {
                        // TODO:  R05-245 display the string in error_message_hint
                    }
                }
            }
            if (status.getConnectStatus() == MessageStatus.STATUS_WIFI_INCORRECT_CREDENTIALS) {
                LogUtil.verbose(TAG, "credentials fail send wifi into to Md");
                handleRequestInfo();
            }
            if (status.getConnectStatus() == MessageStatus.STATUS_SUCCESS) {
                LogUtil.verbose(TAG, "wifi connect STATUS_SUCCESS!");
                // if (mRfcommConnectCallbacks != null) {
                //     mRfcommConnectCallbacks.notifySetupTcpConnect(mMirrorDevice, false);
                // }
            }
        } catch (InvalidProtocolBufferException exception) {
            LogUtil.warning(TAG, "Unable to parse connection status: "
                + exception.toString());
        }
    }

    /**
     * Handle wifi start requset from Md.
     * @param connectState.
     */
    private void handleStartRequest() {
        LogUtil.verbose(TAG, "MD sent start request:" + mIsMdRequestWifiStart);
        if (mIsMdRequestWifiStart) {
            LogUtil.warning(TAG, "Already in the process of start request");
            return;
        }
        // add for CACAQ-15745,DMM respose failed if HU is busy,else start timer and
        // notify CMS MD start wifi request.
        if (mAapController != null && mAapController.isHuBusy()) {
            LogUtil.info(TAG, "Don't start AAP while AAP is busy");
            sendStartResponse(true);
        } else {
            if (mHandler != null) {
                mHandler.removeMessages(MESSAGE_RESPONSE_WIFI_REQUEST_TIMEOUT);
                LogUtil.info(TAG,"handleStartRequest send MESSAGE_RESPONSE_WIFI_REQUEST_TIMEOUT!");
                mIsMdWifiReqTimeout = false;
                mHandler.sendEmptyMessageDelayed(MESSAGE_RESPONSE_WIFI_REQUEST_TIMEOUT,
                        RESPONSE_WIFI_REQUEST_TIMEOUT);
            }
            mIsMdRequestWifiStart = true;
            if (mRfcommConnectCallbacks != null) {
                mRfcommConnectCallbacks.notifyMdRequestWifiStart(mMirrorDevice, false);
            }
        }
    }

    /**
     * Handle wifi start response.
     * @param message.
     */
    private void handleStartResponse(ByteBuffer message) {
        if (message == null) {
            LogUtil.info(TAG, "Handle start response message is null");
            return;
        }
        LogUtil.verbose(TAG, "Handle start response message!");
        mIsRevWifiStartResponse = true;
        stopCheckWifiStartThread();
        try {
            WifiDiscoveryProtos.WifiStartResponse response
                = WifiDiscoveryProtos.WifiStartResponse.parseFrom(ByteString.copyFrom(message));
            MessageStatus status;
            if (!response.hasStatus()) {
                LogUtil.info(TAG, "Received start response wait for wifi connect status");
                status = null;
            } else {
                status = response.getStatus();
            }

            LogUtil.verbose(TAG, "Handle start response status:" + status);
            // if (mRfcommConnectCallbacks != null) {
            //      mRfcommConnectCallbacks.notifySetupTcpConnect(mMirrorDevice, false);
            // }
        } catch (InvalidProtocolBufferException exception) {
            LogUtil.warning(TAG, "Unable to parse start response: "
                + exception.toString());
        }
    }

    /**
     * Hu send wifi start requse message.
     * @throws IOException io exception.
     */
    public void sendStartRequestMessage(WifiConnectInfo wifiConnectInfo) {
        LogUtil.verbose(TAG, "Sent StartRequestMessage to MD:" + wifiConnectInfo);
        if (wifiConnectInfo != null) {
            LogUtil.verbose(TAG, "Sent start request ip :" + wifiConnectInfo.getHostIp());
            int tcpPort = 0;
            if (mAapController != null) {
                tcpPort = mAapController.getCurrWifiPort();
            }
            LogUtil.verbose(TAG, "Sent start request port :" + tcpPort);
            try {
                String startRequestReasonStr = null;
                if (mAapController != null) {
                    startRequestReasonStr = mAapController.getStartRequestReason();
                }
                if (startRequestReasonStr != null
                    && !startRequestReasonStr.equals(DEFAULT_REASON)) {
                    StartRequestReason startRequestReason = convertStartRequestReason(startRequestReasonStr);
                    WifiStartRequest request = WifiStartRequest.newBuilder()
                        .setIpAddress(wifiConnectInfo.getHostIp())
                        .setPort(tcpPort)
                        .setStartRequestReason(startRequestReason)
                        .build();
                    sendMessage(request.toByteArray(), MESSAGE_WIFI_REQUEST_START_BT_VALUE);
                } else {
                    WifiStartRequest request = WifiStartRequest.newBuilder()
                        .setIpAddress(wifiConnectInfo.getHostIp())
                        .setPort(tcpPort)
                        .build();
                    sendMessage(request.toByteArray(), MESSAGE_WIFI_REQUEST_START_BT_VALUE);
                }
            } catch (IOException exception) {
                LogUtil.warning(TAG, "Unable to send start requset: "
                    + exception.toString());
            }
        }
    }

    /**
     * Get the reason for sending WifiStartRequest.
     */
    public StartRequestReason convertStartRequestReason(String startRequestReasonStr) {
        LogUtil.info(TAG, "convertStartRequestReason startRequestReasonStr: " + startRequestReasonStr);
        StartRequestReason retStartRequestReason = StartRequestReason.USER_REQUEST;
        switch (startRequestReasonStr) {
            case USER_REQUEST:
                retStartRequestReason = StartRequestReason.USER_REQUEST;
                break;
            case AUTO_LAUNCH:
                retStartRequestReason = StartRequestReason.AUTO_LAUNCH;
                break;
            case AUTOMATIC_RESTART:
                retStartRequestReason = StartRequestReason.AUTOMATIC_RESTART;
                break;
            default:
                break;
        }
        return retStartRequestReason;
    }

    /**
     * Hu send wifi version requset message.
     */
    public void sendVersionRequestMessage() {
        WifiConnectInfo wifiInfo = null;
        GalReceiver.CarInfo carInfo = null;
        mIsMdRequestWifiStart = false;
        if (mAapController != null) {
            wifiInfo = mAapController.getWifiApInfo();
            carInfo = mAapController.getCarInfo();
        }
        LogUtil.verbose(TAG, "Sent version request to MD, wifiInfo: " + wifiInfo);
        mIsRfcommDisconnect = false;
        startRevDataThread();
        // startCheckRfcommConnectionThread();
        try {
            WifiVersionRequest.Builder builder = WifiVersionRequest.newBuilder();
            builder.setMajorVersion(WifiConstants.PROTOCOL_MAJOR_VERSION_VALUE);
            builder.setMinorVersion(WifiConstants.PROTOCOL_MINOR_VERSION_VALUE);
            builder.setSupportedWifiChannelType(WifiChannelType.CHANNELS_5GHZ_ONLY);
            if (carInfo != null) {
                HeadUnitInfo.Builder headUnitInfoBuilder =  HeadUnitInfo.newBuilder();
                headUnitInfoBuilder.setMake(carInfo.manufacturer);
                headUnitInfoBuilder.setModel(carInfo.model);
                headUnitInfoBuilder.setYear(carInfo.modelYear);
                headUnitInfoBuilder.setVehicleId(carInfo.vehicleId);
                headUnitInfoBuilder.setHeadUnitMake(carInfo.headUnitMake);
                headUnitInfoBuilder.setHeadUnitModel(carInfo.headUnitModel);
                headUnitInfoBuilder.setHeadUnitSoftwareBuild(carInfo.headUnitSoftwareBuild);
                headUnitInfoBuilder.setHeadUnitSoftwareVersion(carInfo.headUnitSoftwareVersion);
                HeadUnitInfo headInfo = headUnitInfoBuilder.build();
                builder.setHeadunitInfo(headInfo);
            }

            int[] supportedChannels = null;
            if (mRfcommConnectCallbacks != null) {
                supportedChannels = mRfcommConnectCallbacks.getWifiChannels();
            }
            if (supportedChannels != null && supportedChannels.length > 0) {
                for (int channel : supportedChannels) {
                    builder.addSupportedWifiChannels(channel);
                }
            } else {
                for (int channel : AapController.DEFAULT_WIFI_5G_CHANNELS) {
                    builder.addSupportedWifiChannels(channel);
                }
            }

            WifiVersionRequest request = builder.build();
            sendMessage(request.toByteArray(), MESSAGE_WIFI_VERSION_REQUEST_BT_VALUE);
        } catch (IOException exception) {
            LogUtil.warning(TAG, "Unable to send version requset: "
                + exception.toString());
        }
    }

    /**
     * Hu send wifi start response.
     * @param successful,
     */
    private void sendStartResponse(boolean successful) {
        WifiConnectInfo wifiInfo = null;
        if (mAapController != null) {
            wifiInfo = mAapController.getWifiApInfo();
        }
        LogUtil.verbose(TAG, "Sent start response to MD:" + successful);
        LogUtil.verbose(TAG, "Sent start response wifiInfo:" + wifiInfo);
        if (successful) {
            try {
                WifiStartResponse.Builder message = WifiStartResponse.newBuilder();
                message.setStatus(MessageStatus.STATUS_PROJECTION_ALREADY_STARTED);
                sendMessage(message.build().toByteArray(), MESSAGE_WIFI_RESPONSE_START_BT_VALUE);
            } catch (IOException exception) {
                LogUtil.warning(TAG, "Unable to send start response: "
                        + exception.toString());
            }
        } else {
            if (wifiInfo != null && wifiInfo.getHostIp() != null) {
                try {
                    LogUtil.verbose(TAG, "Sent start response hostIp:" + wifiInfo.getHostIp());
                    int tcpPort = 0;
                    if (mAapController != null) {
                        tcpPort = mAapController.getCurrWifiPort();
                    }
                    LogUtil.verbose(TAG, "Sent start response port:" + tcpPort);
                    WifiStartResponse.Builder message = WifiStartResponse.newBuilder();
                    message.setStatus(MessageStatus.STATUS_SUCCESS);
                    message.setIpAddress(wifiInfo.getHostIp()).setPort(tcpPort);
                    sendMessage(message.build().toByteArray(), MESSAGE_WIFI_RESPONSE_START_BT_VALUE);
                } catch (IOException exception) {
                    LogUtil.warning(TAG, "Unable to send start response: "
                            + exception.toString());
                }
            } else {
                LogUtil.info(TAG, "wifiInfo is null or HostIp is null");
                sendMdStartFailedResponse();
            }
        }
    }

    /**
     * Hu send wifi start failed response.
     * @param successful,
     */
    public void sendMdStartFailedResponse() {
        LogUtil.verbose(TAG, "Sent start failed response to MD");
        mIsMdRequestWifiStart = false;
        try {
            WifiStartResponse.Builder message = WifiStartResponse.newBuilder();
            message.setStatus(MessageStatus.STATUS_WIFI_NOT_YET_STARTED);
            sendMessage(message.build().toByteArray(), MESSAGE_WIFI_RESPONSE_START_BT_VALUE);
        } catch (IOException exception) {
            LogUtil.warning(TAG, "Unable to send failed start response: "
                + exception.toString());
        }
    }

    /**
     * Send message through bluetooth socket.
     * @param bytes.
     * @param type.
     * @throws IOException io exception.
     */
    private void sendMessage(byte[] bytes, int type) throws IOException {
        ByteBuffer message = ByteBuffer.allocate(HEADER_SIZE + bytes.length);
        message.putShort((short) bytes.length);
        message.putShort((short) type);
        message.put(bytes);
        write(message.array());
    }

    /**
     * Wifi Ap Setup finish.
     * @param wifiConnectInfo.
     */
    public void wifiApSetUpFinish(WifiConnectInfo wifiConnectInfo) {
        LogUtil.verbose(TAG, "wifiApSetUp is ok mIsMdRequestWifiStart:" + mIsMdRequestWifiStart
                + " mIsMdWifiReqTimeout: " + mIsMdWifiReqTimeout);
        mWifiConnectInfo = wifiConnectInfo;
        mIsRevWifiStartResponse = false;
        if (!mIsMdRequestWifiStart) {
            //if (mRfcommConnectCallbacks != null) {
            //    mRfcommConnectCallbacks.notifySetupTcpConnect(mMirrorDevice, false);
            //}
            sendStartRequestMessage(wifiConnectInfo);
            startCheckWifiStartThread();
        }
    }

    /**
     * Wifi Ap Setup finish.
     * @param wifiConnectInfo.
     */
    public void notifyMdWirelessAaStart(DeviceMirrorDevice device) {
        LogUtil.verbose(TAG, "notifyMdWirelessAaStart mIsMdWifiReqTimeout:" + mIsMdWifiReqTimeout);
        WifiConnectInfo wifiInfo = null;
        if (mAapController != null) {
            wifiInfo = mAapController.getWifiApInfo();
        }
        LogUtil.verbose(TAG, "notifyMdWirelessAaStart wifiInfo:" + wifiInfo);
        if (!mIsMdWifiReqTimeout) {
            if (wifiInfo != null) {
                mHandler.removeMessages(MESSAGE_RESPONSE_WIFI_REQUEST_TIMEOUT);
                sendStartResponse(false);
            } else {
                LogUtil.verbose(TAG, "notifyMdWirelessAaStart wifiInfo is null");
            }
        }
    }

    /**
     * Start check wifi start thread.
     */
    private void startCheckWifiStartThread() {
        LogUtil.verbose(TAG, "startCheckWifiStartThread is invoke!");
        if (mCheckWifiStartThread != null) {
            stopCheckWifiStartThread();
        }
        mCheckWifiStartThread = new CheckWifiStartThread();
        mCheckWifiStartThread.start();
    }

    /**
     * Stop check wifi start thread.
     */
    private void stopCheckWifiStartThread() {
        LogUtil.verbose(TAG, "stopCheckWifiStartThread is invoke!");
        if (mCheckWifiStartThread != null) {
            try {
                mCheckWifiStartThread.finishCheck();
                mCheckWifiStartThread.join();
            } catch (InterruptedException exception) {
                exception.printStackTrace();
                LogUtil.info(TAG, "stopCheckWifiStartThread InterruptedException");
                Thread.currentThread().interrupt();
            }
            mCheckWifiStartThread = null;
        }
    }

    public class CheckWifiStartThread extends Thread {
        private boolean checkWifiStartFlag = true;
        private int cnt = 0;

        public void finishCheck() {
            checkWifiStartFlag = false;
            cnt = 0;
        }

        @Override
        public void run() {
            LogUtil.verbose(TAG, "CheckWifiStartThread run");
            while (checkWifiStartFlag) {
                if (cnt < AapConfig.WIFI_START_CHECK_COUNT) {
                    if (mIsRevWifiStartResponse) {
                        LogUtil.verbose(TAG, "Rev WifiStart Response break;");
                        finishCheck();
                        break;
                    }
                    cnt ++;
                    SystemClock.sleep(AapConfig.SLEEP_50);
                } else {
                    if (mRfcommConnectCallbacks != null) {
                        mRfcommConnectCallbacks.notifyConnetTimeout(mMirrorDevice);
                    }
                    finishCheck();
                    break;
                }
            }
        }
    }

    class AapRfcommHandler extends Handler {

        public AapRfcommHandler(Looper looper) {
            super(looper);
        }

        @Override
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            LogUtil.info(TAG, "AapRfcommHandler action:" + msg.what);
            switch (msg.what) {
                case MESSAGE_RESPONSE_WIFI_REQUEST_TIMEOUT:
                    mIsMdWifiReqTimeout = true;
                    sendMdStartFailedResponse();
                    if (mRfcommConnectCallbacks != null) {
                        mRfcommConnectCallbacks.notifyMdRequestWifiStart(mMirrorDevice, true);
                    }
                    break;
                default:
                    break;
            }
        }
    }

    /**
     * RfcommConnectCallbacks.
     */
    public interface RfcommConnectCallbacks {
        public void notifyConnetTimeout(DeviceMirrorDevice device);

        public void notifyWifiSupportState(DeviceMirrorDevice device,
            boolean support, String seriNum);

        public void notifySetupTcpConnect(DeviceMirrorDevice device, boolean isMdRequest);

        public void notifyRfcommDisconnect(DeviceMirrorDevice device);

        public void notifyMdRequestWifiStart(DeviceMirrorDevice device, boolean isTimeout);

        public int[] getWifiChannels();

    }
}
