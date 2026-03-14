/*******************************************************
	Author: 
		Liu Caiquan
	Date: 
		@8th-December-2016@

	CarLife Protocol version:
		@V1.2.4@
							Copyright (C) Under BaiDu, Inc.
*******************************************************/
#include"CConnectManager.h"
#include"CVirtualShell.h"
#include"CCarLifeLog.h"
#include <utils/Log.h>

using namespace std;

CConnectManager* CConnectManager::pInstance=NULL;
CmdRet CConnectManager::cmdRet;

CConnectManager::CConnectManager(){
	cmdSocket=NULL;
	videoSocket=NULL;
	mediaSocket=NULL;
	ttsSocket=NULL;
	vrSocket=NULL;
	ctrlSocket=NULL;
}

CConnectManager::~CConnectManager(){

	delete cmdSocket;
	cmdSocket=NULL;

	delete videoSocket;
	videoSocket=NULL;

	delete mediaSocket;
	mediaSocket=NULL;

	delete ttsSocket;
	ttsSocket=NULL;

	delete vrSocket;
	vrSocket=NULL;

	delete ctrlSocket;
	ctrlSocket=NULL;

	pInstance=NULL;
}

void CConnectManager::disconnect()
{
    cout<<"CConnectManager::disconnect"<<endl;
    if(cmdSocket != NULL) {
        cmdSocket->disconnect();
    }

    if(videoSocket != NULL) {
        videoSocket->disconnect();
    }

    if(mediaSocket != NULL) {
        mediaSocket->disconnect();
    }

    if(ttsSocket != NULL) {
        ttsSocket->disconnect();
    }

    if(vrSocket != NULL) {
        vrSocket->disconnect();
    }

    if(ctrlSocket != NULL) {
        ctrlSocket->disconnect();
    }
}

CConnectManager* CConnectManager::getInstance(){
	if(NULL==pInstance){
		pInstance=new CConnectManager();
		}

	return pInstance;
}

bool CConnectManager::startBdclServerAsRoot(){

	return true;
}

bool CConnectManager::execGetDeviceCmd(){
	return true;
}

bool CConnectManager::execSocketForward(){
	CVirtualShell::getInstance()->doCmdWithResult(ADB_FORWARD_CMD, &cmdRet);
	CVirtualShell::getInstance()->doCmdWithResult(ADB_FORWARD_VIDEO, &cmdRet);
	CVirtualShell::getInstance()->doCmdWithResult(ADB_FORWARD_MEDIA, &cmdRet);
	CVirtualShell::getInstance()->doCmdWithResult(ADB_FORWARD_TTS, &cmdRet);
	CVirtualShell::getInstance()->doCmdWithResult(ADB_FORWARD_VR, &cmdRet);
	CVirtualShell::getInstance()->doCmdWithResult(ADB_FORWARD_TOUCH, &cmdRet);

	//for testing
	/*
	CVirtualShell::getInstance()->doCmdWithResult("ps", &cmdRet);
	cout<<"ps return result: "<<endl;
	for(int i=0; i<cmdRet.len;i++){
		cout<<cmdRet.data[i]<<" ";
	}
	cout<<endl;
	*/
	
	return true;
}

bool CConnectManager::execGetPropCmd(){
	return true;
}

bool CConnectManager::execStartCarlife(){
	return true;
}

bool CConnectManager::execKillBdsc(){
	return true;
}

bool CConnectManager::execStartBdsc(){
	return true;
}

//cmd
bool CConnectManager::createCmdSocket(){
	if (cmdSocket != NULL) {
		delete cmdSocket;
	}
	cmdSocket=new CSocketConnector(LOCAL_IP_ADDR, CMD_SOCKET_PORT_HU, "");

	if(cmdSocket->connectToServer()){
		return true;
	}else{
		delete cmdSocket;
		cmdSocket=NULL;
		return false;
	}
}

bool CConnectManager::createCmdSocket(string mdIPAddress){
	if (cmdSocket != NULL) {
		delete cmdSocket;
	}
	cmdSocket=new CSocketConnector(mdIPAddress, CMD_SOCKET_PORT_MD, "");

	if(cmdSocket->connectToServer()){
		return true;
	}else{
		delete cmdSocket;
		cmdSocket=NULL;
		return false;
	}
}

bool CConnectManager::createCmdSocket(string mdIPAddress, string interfaceName){
	if (cmdSocket != NULL) {
		delete cmdSocket;
	}
	cmdSocket=new CSocketConnector(mdIPAddress, CMD_SOCKET_PORT_MD, interfaceName);

	if(cmdSocket->connectToServer()){
		return true;
	}else{
		delete cmdSocket;
		cmdSocket=NULL;
		return false;
	}
}

bool CConnectManager::createCmdSocket(int type) {
    if (type == CONNECT_TYPE_EAP) {
        cmdSocket = new CSocketConnector(LOCAL_IP_ADDR,
            CMD_SOCKET_PORT_HU_EAP, "");
    } else if (type == CONNECT_TYPE_AOA) {
        cmdSocket = new CSocketConnector(LOCAL_IP_ADDR,
            CMD_SOCKET_PORT_HU_AOA, "");
    }

    if (cmdSocket->connectToServer()) {
        return true;
    } else {
        delete cmdSocket;
        cmdSocket = NULL;
        return false;
    }
}

//video
bool CConnectManager::createVideoSocket(){
	if (videoSocket != NULL) {
		delete videoSocket;
	}
	videoSocket=new CSocketConnector(LOCAL_IP_ADDR, VIDEO_SOCKET_PORT_HU, "");

	if(videoSocket->connectToServer()){
		return true;
	}else{
		delete videoSocket;
		videoSocket=NULL;
		return false;
	}
}
bool CConnectManager::createVideoSocket(string mdIPAddress){
	if (videoSocket != NULL) {
		delete videoSocket;
	}
	videoSocket=new CSocketConnector(mdIPAddress, VIDEO_SOCKET_PORT_MD, "");

	if(videoSocket->connectToServer()){
		return true;
	}else{
		delete videoSocket;
		videoSocket=NULL;
		return false;
	}
}

bool CConnectManager::createVideoSocket(string mdIPAddress, string interfaceName){
	if (videoSocket != NULL) {
		delete videoSocket;
	}
	videoSocket=new CSocketConnector(mdIPAddress, VIDEO_SOCKET_PORT_MD, interfaceName);

	if(videoSocket->connectToServer()){
		return true;
	}else{
		delete videoSocket;
		videoSocket=NULL;
		return false;
	}
}

bool CConnectManager::createVideoSocket(int type) {
    if (type == CONNECT_TYPE_EAP) {
       videoSocket = new CSocketConnector(LOCAL_IP_ADDR,
            VIDEO_SOCKET_PORT_HU_EAP, "");
    } else if (type == CONNECT_TYPE_AOA) {
       videoSocket = new CSocketConnector(LOCAL_IP_ADDR,
            VIDEO_SOCKET_PORT_HU_AOA, "");
    }

    if (videoSocket->connectToServer()) {
        return true;
    } else {
        delete videoSocket;
        videoSocket = NULL;
        return false;
    }
}

//media
bool CConnectManager::createMediaSocket(){
	if (mediaSocket != NULL) {
		delete mediaSocket;
	}
	mediaSocket=new CSocketConnector(LOCAL_IP_ADDR, MEDIA_SOCKET_PORT_HU, "");

	if(mediaSocket->connectToServer()){
		return true;
	}else{
		delete mediaSocket;
		mediaSocket=NULL;
		return false;
	}
}
bool CConnectManager::createMediaSocket(string mdIPAddress){
	if (mediaSocket != NULL) {
		delete mediaSocket;
	}
	mediaSocket=new CSocketConnector(mdIPAddress, MEDIA_SOCKET_PORT_MD, "");

	if(mediaSocket->connectToServer()){
		return true;
	}else{
		delete mediaSocket;
		mediaSocket=NULL;
		return false;
	}
}

bool CConnectManager::createMediaSocket(string mdIPAddress, string interfaceName){
	if (mediaSocket != NULL) {
		delete mediaSocket;
	}
	mediaSocket=new CSocketConnector(mdIPAddress, MEDIA_SOCKET_PORT_MD, interfaceName);

	if(mediaSocket->connectToServer()){
		return true;
	}else{
		delete mediaSocket;
		mediaSocket=NULL;
		return false;
	}
}

bool CConnectManager::createMediaSocket(int type) {
    if (type == CONNECT_TYPE_EAP) {
       mediaSocket = new CSocketConnector(LOCAL_IP_ADDR,
              MEDIA_SOCKET_PORT_HU_EAP, "");
    } else if (type == CONNECT_TYPE_AOA) {
       mediaSocket = new CSocketConnector(LOCAL_IP_ADDR,
              MEDIA_SOCKET_PORT_HU_AOA, "");
    }

    if (mediaSocket->connectToServer()) {
        return true;
    } else {
        delete mediaSocket;
        mediaSocket = NULL;
        return false;
    }
}


//navi tts
bool CConnectManager::createTTSSocket(){
	if (ttsSocket != NULL) {
		delete ttsSocket;
	}
	ttsSocket=new CSocketConnector(LOCAL_IP_ADDR, TTS_SOCKET_PORT_HU, "");

	if(ttsSocket->connectToServer()){
		return true;
	}else{
		delete ttsSocket;
		ttsSocket=NULL;
		return false;
	}
}
bool CConnectManager::createTTSSocket(string mdIPAddress){
	if (ttsSocket != NULL) {
		delete ttsSocket;
	}
	ttsSocket=new CSocketConnector(mdIPAddress, TTS_SOCKET_PORT_MD, "");

	if(ttsSocket->connectToServer()){
		return true;
	}else{
		delete ttsSocket;
		ttsSocket=NULL;
		return false;
	}
}

bool CConnectManager::createTTSSocket(string mdIPAddress, string interfaceName){
	if (ttsSocket != NULL) {
		delete ttsSocket;
	}
	ttsSocket=new CSocketConnector(mdIPAddress, TTS_SOCKET_PORT_MD, interfaceName);

	if(ttsSocket->connectToServer()){
		return true;
	}else{
		delete ttsSocket;
		ttsSocket=NULL;
		return false;
	}
}

bool CConnectManager::createTTSSocket(int type) {
    if (type == CONNECT_TYPE_EAP) {
       ttsSocket = new CSocketConnector(LOCAL_IP_ADDR,
          TTS_SOCKET_PORT_HU_EAP, "");
    } else if (type ==  CONNECT_TYPE_AOA) {
       ttsSocket = new CSocketConnector(LOCAL_IP_ADDR,
          TTS_SOCKET_PORT_HU_AOA, "");
    }

    if (ttsSocket->connectToServer()) {
        return true;
    } else {
        delete ttsSocket;
        ttsSocket = NULL;
        return false;
    }
}


//vr
bool CConnectManager::createVRSocket(){
	if (vrSocket != NULL) {
		delete vrSocket;
	}
	vrSocket=new CSocketConnector(LOCAL_IP_ADDR, VR_SOCKET_PORT_HU, "");

	if(vrSocket->connectToServer()){
		return true;
	}else{
		delete vrSocket;
		vrSocket=NULL;
		return false;
	}
}
bool CConnectManager::createVRSocket(string mdIPAddress){
	if (vrSocket != NULL) {
		delete vrSocket;
	}
	vrSocket=new CSocketConnector(mdIPAddress, VR_SOCKET_PORT_MD, "");

	if(vrSocket->connectToServer()){
		return true;
	}else{
		delete vrSocket;
		vrSocket=NULL;
		return false;
	}
}

bool CConnectManager::createVRSocket(string mdIPAddress, string interfaceName){
	if (vrSocket != NULL) {
		delete vrSocket;
	}
	vrSocket=new CSocketConnector(mdIPAddress, VR_SOCKET_PORT_MD, interfaceName);

	if(vrSocket->connectToServer()){
		return true;
	}else{
		delete vrSocket;
		vrSocket=NULL;
		return false;
	}
}

bool CConnectManager::createVRSocket(int type) {
    if (type == CONNECT_TYPE_EAP) {
       vrSocket = new CSocketConnector(LOCAL_IP_ADDR,
               VR_SOCKET_PORT_HU_EAP, "");
    } else if (type == CONNECT_TYPE_AOA) {
       vrSocket = new CSocketConnector(LOCAL_IP_ADDR,
               VR_SOCKET_PORT_HU_AOA, "");
    }

    if (vrSocket->connectToServer()) {
        return true;
    } else {
        delete vrSocket;
        vrSocket = NULL;
        return false;
    }
}

//toutch
bool CConnectManager::createTouchSocket(){
	if (ctrlSocket != NULL) {
		delete ctrlSocket;
	}
	ctrlSocket=new CSocketConnector(LOCAL_IP_ADDR, TOUCH_SOCKET_PORT_HU, "");

	if(ctrlSocket->connectToServer()){
		return true;
	}else{
		delete ctrlSocket;
		ctrlSocket=NULL;
		return false;
	}
}
bool CConnectManager::createTouchSocket(string mdIPAddress){
	if (ctrlSocket != NULL) {
		delete ctrlSocket;
	}
	ctrlSocket=new CSocketConnector(mdIPAddress, TOUCH_SOCKET_PORT_MD, "");

	if(ctrlSocket->connectToServer()){
		return true;
	}else{
		delete ctrlSocket;
		ctrlSocket=NULL;
		return false;
	}
}

bool CConnectManager::createTouchSocket(string mdIPAddress, string interfaceName){
	if (ctrlSocket != NULL) {
		delete ctrlSocket;
	}
	ctrlSocket=new CSocketConnector(mdIPAddress, TOUCH_SOCKET_PORT_MD, interfaceName);

	if(ctrlSocket->connectToServer()){
		return true;
	}else{
		delete ctrlSocket;
		ctrlSocket=NULL;
		return false;
	}
}

bool CConnectManager::createTouchSocket(int type) {
    if (type == CONNECT_TYPE_EAP) {
       ctrlSocket = new CSocketConnector(LOCAL_IP_ADDR,
           TOUCH_SOCKET_PORT_HU_EAP, "");
    } else if (type == CONNECT_TYPE_AOA) {
       ctrlSocket = new CSocketConnector(LOCAL_IP_ADDR,
           TOUCH_SOCKET_PORT_HU_AOA, "");
    }

    if (ctrlSocket->connectToServer()) {
        return true;
    } else {
        delete ctrlSocket;
        ctrlSocket = NULL;
        return false;
    }
}

bool CConnectManager::readCmdData(u8* data, u32 len){
	if(NULL==cmdSocket){
		CCarLifeLog::carLifeLogLnWithPrefix("cmdSocket is null!");
		return false;
		}
	
	if(!cmdSocket->iSocket->recv(data,  len)){
		cmdSocket->setConnectStatus(false);

		CCarLifeLog::carLifeLogLnWithPrefix("socket.recv is failed!");
		return false;
		}

	return true;
}
bool CConnectManager::writeCmdData(u8* data, u32 len){
	if(NULL==cmdSocket){
		CCarLifeLog::carLifeLogLnWithPrefix("cmdSocket is null!");
		return false;
		}
	
	if(!cmdSocket->iSocket->send(data,  len)){
		cmdSocket->setConnectStatus(false);
		CCarLifeLog::carLifeLogLnWithPrefix("socket.send is failed!");
		return false;
		}

	return true;
}

bool CConnectManager::readVideoData(u8*data, u32 len){
	if(NULL==videoSocket){
		CCarLifeLog::carLifeLogLnWithPrefix("videoSocket is null!");
		return false;
		}
	
	if(!videoSocket->iSocket->recv(data,  len)){
		videoSocket->setConnectStatus(false);
		CCarLifeLog::carLifeLogLnWithPrefix("socket.recv is failed!");
		return false;
		}

	return true;
}

bool CConnectManager::sendVideoHeartBeat(u8* data, u32 len) {
    if (NULL == videoSocket) {
        ALOGD("videoSocket is null!");
		return false;
		}

    if (!videoSocket->iSocket->send(data, len)) {
        videoSocket->setConnectStatus(false);
        ALOGD("videoSocket socket.send is failed!");
		return false;
		}
	return true;
}

bool CConnectManager::readMediaData(u8*data, u32 len){
	if(NULL==mediaSocket){
		CCarLifeLog::carLifeLogLnWithPrefix("mediaSocket is null!");
		return false;
		}
	
	if(!mediaSocket->iSocket->recv(data,  len)){
		mediaSocket->setConnectStatus(false);
		CCarLifeLog::carLifeLogLnWithPrefix("socket.recv is failed!");
		return false;
		}

	return true;
}

bool CConnectManager::readTTSData(u8*data, u32 len){
	if(NULL==ttsSocket){
		CCarLifeLog::carLifeLogLnWithPrefix("ttsSocket is null!");
		return false;
		}
	
	if(!ttsSocket->iSocket->recv(data,  len)){
		ttsSocket->setConnectStatus(false);
		CCarLifeLog::carLifeLogLnWithPrefix("socket.recv is failed!");
		return false;
		}

	return true;
}

bool CConnectManager::readVRData(u8*data, u32 len){
	if(NULL==vrSocket){
		CCarLifeLog::carLifeLogLnWithPrefix("vrSocket is null!");
		return false;
		}
	
	if(!vrSocket->iSocket->recv(data,  len)){
		vrSocket->setConnectStatus(false);
		CCarLifeLog::carLifeLogLnWithPrefix("socket.recv is failed!");
		return false;
		}

	return true;
}

bool CConnectManager::writeVRData(u8*data, u32 len){
	if(NULL==vrSocket){
		CCarLifeLog::carLifeLogLnWithPrefix("vrSocket is null!");
		return false;
		}
	
	if(!vrSocket->iSocket->send(data,  len)){
		vrSocket->setConnectStatus(false);
		CCarLifeLog::carLifeLogLnWithPrefix("socket.send is failed!");
		return false;
		}

	return true;
}

bool CConnectManager::writeCtrlData(u8*data, u32 len){
	if(NULL==ctrlSocket){
		CCarLifeLog::carLifeLogLnWithPrefix("ctrlSocket is null!");
		return false;
		}
	
	if(!ctrlSocket->iSocket->send(data,  len)){
		ctrlSocket->setConnectStatus(false);
		CCarLifeLog::carLifeLogLnWithPrefix("socket.send is failed!");
		return false;
		}

	return true;
}





















