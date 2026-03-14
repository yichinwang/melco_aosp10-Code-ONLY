/*******************************************************************
 *  Copyright(c) 2017-2020 Thundersoft Company
 *  All rights reserved.
 *
 *  File name:ConnectServerManager.cpp
 *
 *  Author:
 *      SunQi
 *  Date:
 *      2019/04/27
 *
 ******************************************************************/
#include "ConnectServerManager.h"
#include "CarlifeLog.h"
#include "CVirtualShell.h"

ConnectServerManager* ConnectServerManager::pInstance = NULL;
CCarLifeLibH::CMutex ConnectServerManager::mlock;
CmdRet ConnectServerManager::cmdRet;

ConnectServerManager::ConnectServerManager() {
    cmdSocket   = NULL;
    videoSocket = NULL;
    mediaSocket = NULL;
    ttsSocket   = NULL;
    vrSocket    = NULL;
    ctrlSocket  = NULL;
}

ConnectServerManager::~ConnectServerManager() {
    delete cmdSocket;
    cmdSocket = NULL;

    delete videoSocket;
    videoSocket = NULL;

    delete mediaSocket;
    mediaSocket = NULL;

    delete ttsSocket;
    ttsSocket = NULL;

    delete vrSocket;
    vrSocket = NULL;

    delete ctrlSocket;
    ctrlSocket = NULL;

    pInstance = NULL;
}

void ConnectServerManager::disconnect() {
    CarlifeLog::d("eanserver::ConnectServerManager::disconnect start");
    if (cmdSocket != NULL) {
        cmdSocket->disconnect();
    }

    if (videoSocket != NULL) {
        videoSocket->disconnect();
    }

    if (mediaSocket != NULL) {
        mediaSocket->disconnect();
    }

    if (ttsSocket != NULL) {
        ttsSocket->disconnect();
    }

    if (vrSocket != NULL) {
        vrSocket->disconnect();
    }

    if (ctrlSocket != NULL) {
        ctrlSocket->disconnect();
    }
    CarlifeLog::d("eanserver::ConnectServerManager::disconnect end");
}

ConnectServerManager* ConnectServerManager::getInstance() {
    CCarLifeLibH::CMutex::CAutoLock lock(mlock);
    if (NULL == pInstance) {
        pInstance = new ConnectServerManager();
    }

    return pInstance;
}

bool ConnectServerManager::createSocketServer(int type) {
    bool ret = true;
    switch (type) {
        case MSG_CHANNEL_ID_CMD:
            ret = createCmdSocketServer();
            break;
        case MSG_CHANNEL_ID_VIDEO:
            ret = createVideoSocketServer();
            break;
        case MSG_CHANNEL_ID_AUDIO:
            ret = createMediaSocketServer();
            break;
        case MSG_CHANNEL_ID_TTS:
            ret = createTTSSocketServer();
            break;
        case MSG_CHANNEL_ID_VR:
            ret = createVRSocketServer();
            break;
        case MSG_CHANNEL_ID_TOUCH:
            ret = createTouchSocketServer();
            break;
        default:
            ret = false;
            break;
    }
    return ret;
}

// cmd
bool ConnectServerManager::createCmdSocketServer() {
    if (cmdSocket != NULL) {
        delete cmdSocket;
    }

    cmdSocket = new CSocketConnector(LOCAL_IP_ADDR, CMD_SOCKET_PORT_HU_EAP, "");

    if ((NULL == cmdSocket) || (NULL == cmdSocket->iSocketClient)) {
        CarlifeLog::d("eanserver::[ConnectServerManager] createCmdSocketServer fail!");
        return false;
    }

    if (cmdSocket->creatServerAndAccept()) {
        return true;
    } else {
        delete cmdSocket;
        cmdSocket = NULL;
        CarlifeLog::d("eanserver::[ConnectServerManager] createCmdSocketServer accept fail!");
        return false;
    }
}

// video
bool ConnectServerManager::createVideoSocketServer() {
    if (videoSocket != NULL) {
        delete videoSocket;
    }

    videoSocket = new CSocketConnector(LOCAL_IP_ADDR, VIDEO_SOCKET_PORT_HU_EAP, "");

    if ((NULL == videoSocket) || (NULL == videoSocket->iSocketClient)) {
        CarlifeLog::d("eanserver::[ConnectServerManager] createVideoSocketServer fail!");
        return false;
    }

    if (videoSocket->creatServerAndAccept()) {
if ((NULL == videoSocket) || (NULL == videoSocket->iSocketClient)) {
    CarlifeLog::d("eanserver::[ConnectServerManager] creatServerAndAccept become null!");
}
        return true;
    } else {
        delete videoSocket;
        videoSocket = NULL;
        CarlifeLog::d("eanserver::[ConnectServerManager] createVideoSocketServer accept fail!");
        return false;
    }
}

// media
bool ConnectServerManager::createMediaSocketServer() {
    if (mediaSocket != NULL) {
        delete mediaSocket;
    }

    mediaSocket = new CSocketConnector(LOCAL_IP_ADDR, MEDIA_SOCKET_PORT_HU_EAP, "");

    if ((NULL == mediaSocket) || (NULL == mediaSocket->iSocketClient)) {
        CarlifeLog::d("eanserver::[ConnectServerManager] createMediaSocketServer fail!");
        return false;
    }

    if (mediaSocket->creatServerAndAccept()) {
        return true;
    } else {
        delete mediaSocket;
        mediaSocket = NULL;
        CarlifeLog::d("eanserver::[ConnectServerManager] createMediaSocketServer accept fail!");
        return false;
    }
}

// navi tts
bool ConnectServerManager::createTTSSocketServer() {
    if (ttsSocket != NULL) {
        delete ttsSocket;
    }

    ttsSocket = new CSocketConnector(LOCAL_IP_ADDR, TTS_SOCKET_PORT_HU_EAP, "");

    if ((NULL == ttsSocket) || (NULL == ttsSocket->iSocketClient)) {
        CarlifeLog::d("eanserver::[ConnectServerManager] createTTSSocketServer fail!");
        return false;
    }

    if (ttsSocket->creatServerAndAccept()) {
        return true;
    } else {
        delete ttsSocket;
        ttsSocket = NULL;
        CarlifeLog::d("eanserver::[ConnectServerManager] createTTSSocketServer accept fail!");
        return false;
    }
}

// vr
bool ConnectServerManager::createVRSocketServer() {
    if (vrSocket != NULL) {
        delete vrSocket;
    }

    vrSocket = new CSocketConnector(LOCAL_IP_ADDR, VR_SOCKET_PORT_HU_EAP, "");

    if ((NULL == vrSocket) || (NULL == vrSocket->iSocketClient)) {
        CarlifeLog::d("eanserver::[ConnectServerManager] createVRSocketServer fail!");
        return false;
    }

    if (vrSocket->creatServerAndAccept()) {
        return true;
    } else {
        delete vrSocket;
        vrSocket = NULL;
        CarlifeLog::d("eanserver::[ConnectServerManager] createVRSocketServer accept fail!");
        return false;
    }
}

// toutch
bool ConnectServerManager::createTouchSocketServer() {
    if (ctrlSocket != NULL) {
        delete ctrlSocket;
    }

    ctrlSocket = new CSocketConnector(LOCAL_IP_ADDR, TOUCH_SOCKET_PORT_HU_EAP, "");

    if ((NULL == ctrlSocket) || (NULL == ctrlSocket->iSocketClient)) {
        CarlifeLog::d("eanserver::[ConnectServerManager] createTouchSocketServer fail!");
        return false;
    }

    if (ctrlSocket->creatServerAndAccept()) {
        return true;
    } else {
        delete ctrlSocket;
        ctrlSocket = NULL;
        CarlifeLog::d("eanserver::[ConnectServerManager] createTouchSocketServer accept fail!");
        return false;
    }
}

bool ConnectServerManager::readData(int type, u8* data, u32 len) {
    if (NULL == data) {
        CarlifeLog::d("eanserver::[ConnectServerManager] readData:%d data is null!", type);
        return false;
    }

    bool ret = true;

    switch (type) {
        case MSG_CHANNEL_ID_CMD:
            ret = readCmdData(data, len);
            break;
        case MSG_CHANNEL_ID_VR:
            ret = readVRData(data, len);
            break;
        case MSG_CHANNEL_ID_TOUCH:
            ret = readCtrlData(data, len);
            break;
        case MSG_CHANNEL_ID_VIDEO:
            ret = readVideoHeartBeatData(data, len);
            break;
        case MSG_CHANNEL_ID_AUDIO:
        case MSG_CHANNEL_ID_TTS:
        default:
            ret = true;
            break;
    }
    return ret;
}

bool ConnectServerManager::writeData(int type, u8* data, u32 len) {
    bool ret = true;
    switch (type) {
        case MSG_CHANNEL_ID_CMD:
            ret = writeCmdData(data, len);
            break;
        case MSG_CHANNEL_ID_VIDEO:
            ret = writeVideoData(data, len);
            break;
        case MSG_CHANNEL_ID_AUDIO:
            ret = writeMediaData(data, len);
            break;
        case MSG_CHANNEL_ID_TTS:
            ret = writeTTSData(data, len);
            break;
        case MSG_CHANNEL_ID_VR:
            ret = writeVRData(data, len);
            break;
        case MSG_CHANNEL_ID_TOUCH:
        default:
            ret = false;
            break;
    }
    return ret;
}

bool ConnectServerManager::readCmdData(u8* data, u32 len) {
    if ((NULL == cmdSocket) || (NULL == cmdSocket->iSocketClient)) {
        CarlifeLog::d("eanserver::[ConnectServerManager] cmdSocket is null!");
        return false;
    }

    if (!cmdSocket->iSocketClient->recv(data, len)) {
        cmdSocket->setConnectStatus(false);

        CarlifeLog::d("eanserver::[ConnectServerManager] cmdSocket.recv is failed!");
        return false;
    }

    return true;
}

bool ConnectServerManager::writeCmdData(u8* data, u32 len) {
    if ((NULL == cmdSocket) || (NULL == cmdSocket->iSocketClient)) {
        CarlifeLog::d("eanserver::[ConnectServerManager] cmdSocket is null!");
        return false;
    }

    if (!cmdSocket->iSocketClient->send(data, len)) {
        cmdSocket->setConnectStatus(false);

        CarlifeLog::d("eanserver::[ConnectServerManager] cmdSocket.send is failed!");
        return false;
    }

    return true;
}

bool ConnectServerManager::writeVideoData(u8*data, u32 len) {
    if ((NULL == videoSocket) || (NULL == videoSocket->iSocketClient)) {
        CarlifeLog::d("eanserver::[ConnectServerManager] videoSocket is null!");
        return false;
    }

    if (!videoSocket->iSocketClient->send(data, len)) {
        videoSocket->setConnectStatus(false);

        CarlifeLog::d("eanserver::[ConnectServerManager] videoSocket.send is failed!");
        return false;
    }

    return true;
}

bool ConnectServerManager::readVideoHeartBeatData(u8*data, u32 len) {
    if ((NULL == videoSocket) || (NULL == videoSocket->iSocketClient)) {
        CarlifeLog::d("eanserver::[ConnectServerManager] videoSocket is null!");
        return false;
    }

    if (!videoSocket->iSocketClient->recv(data, len)) {
        videoSocket->setConnectStatus(false);

        CarlifeLog::d("eanserver::[ConnectServerManager] videoSocket.recv is failed!");
        return false;
    }

    return true;
}

bool ConnectServerManager::writeMediaData(u8*data, u32 len) {
    if ((NULL == mediaSocket) || (NULL == mediaSocket->iSocketClient)) {
        CarlifeLog::d("eanserver::[ConnectServerManager] mediaSocket is null!");
        return false;
    }

    if (!mediaSocket->iSocketClient->send(data, len)) {
        mediaSocket->setConnectStatus(false);

        CarlifeLog::d("eanserver::[ConnectServerManager] mediaSocket.send is failed!");
        return false;
    }

    return true;
}

bool ConnectServerManager::writeTTSData(u8*data, u32 len) {
    if ((NULL == ttsSocket) || (NULL == ttsSocket->iSocketClient)) {
        CarlifeLog::d("eanserver::[ConnectServerManager] ttsSocket is null!");
        return false;
    }

    if (!ttsSocket->iSocketClient->send(data, len)) {
        ttsSocket->setConnectStatus(false);

        CarlifeLog::d("eanserver::[ConnectServerManager] ttsSocket.send is failed!");
        return false;
    }

    return true;
}

bool ConnectServerManager::readVRData(u8*data, u32 len) {
    if ((NULL == vrSocket) || (NULL == vrSocket->iSocketClient)) {
        CarlifeLog::d("eanserver::[ConnectServerManager] vrSocket is null!");
        return false;
    }

    if (!vrSocket->iSocketClient->recv(data, len)) {
        vrSocket->setConnectStatus(false);

        CarlifeLog::d("eanserver::[ConnectServerManager] vrSocket.recv is failed!");
        return false;
    }

    return true;
}

bool ConnectServerManager::writeVRData(u8*data, u32 len) {
    if ((NULL == vrSocket) || (NULL == vrSocket->iSocketClient)) {
        CarlifeLog::d("eanserver::[ConnectServerManager] vrSocket is null!");
        return false;
    }

    if (!vrSocket->iSocketClient->send(data, len)) {
        vrSocket->setConnectStatus(false);

        CarlifeLog::d("eanserver::[ConnectServerManager] vrSocket.send is failed!");
        return false;
    }

    return true;
}

bool ConnectServerManager::readCtrlData(u8*data, u32 len) {
    if ((NULL == ctrlSocket) || (NULL == ctrlSocket->iSocketClient)) {
        CarlifeLog::d("eanserver::[ConnectServerManager] ctrlSocket is null!");
        return false;
    }

    if (!ctrlSocket->iSocketClient->recv(data, len)) {
        ctrlSocket->setConnectStatus(false);

        CarlifeLog::d("eanserver::[ConnectServerManager] ctrlSocket.recv is failed!");
        return false;
    }

    return true;
}
