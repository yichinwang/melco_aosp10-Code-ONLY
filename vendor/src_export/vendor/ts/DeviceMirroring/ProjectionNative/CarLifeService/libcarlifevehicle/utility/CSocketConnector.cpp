/*******************************************************
	Author: 
		Liu Caiquan
	Date: 
		@8th-December-2016@

	CarLife Protocol version:
		@V1.2.4@
							Copyright (C) Under BaiDu, Inc.
*******************************************************/
#include "CSocketConnector.h"
#include <netinet/tcp.h>
#include <utils/Log.h>
#include "CCarLifeLog.h"

using namespace std;

const int SEND_BUFFER_SIZE = 320 * 1024;
const int RECEIVE_BUFFER_SIZE = 320 * 1024;

CSocketConnector::CSocketConnector(string serverIP, u32 port, string interfaceName)
{
    if(serverIP.find(":",0)!=string::npos){
	CCarLifeLog::carLifeLogLnWithPrefix("iSockset=&socketv6");
	iSocket=&socketv6;
        iSocketClient = &socketv6Client;
    }else{
    	CCarLifeLog::carLifeLogLnWithPrefix("iSockset=&socket");
    	iSocket=&socket;
        iSocketClient = &socketClient;
    }
	
    setConnectStatus(false);

    mdServerIP = serverIP;
    mdServerPort = port;
    networkCardInterfaceName=interfaceName;
}
CSocketConnector::~CSocketConnector()
{

}

void CSocketConnector::disconnect()
{
    cout<<"CSocketConnector::disconnect"<<endl;
    setConnectStatus(false);
    if(iSocketClient != NULL){
        iSocketClient->disconnect();
    }
    if(iSocket != NULL){
        iSocket->disconnect();
    }
}

bool CSocketConnector::getConnectStatus()
{
    return isConnected;
}

bool CSocketConnector::creatServerAndAccept() {
    if (!iSocket->create()) {
        ALOGD("socket.create fail!");
        return false;
    }

    if (!iSocket->bind(mdServerPort)) {
        ALOGD("socket.bind fail!");
        return false;
    }

    if (!iSocket->listen()) {
        ALOGD("socket.listen fail!");
        return false;
    }

    if (!iSocket->accept(iSocketClient)) {
        ALOGD("socket.accept fail!");
        return false;
    }

    int on = 1;
    int sendBuffer = SEND_BUFFER_SIZE;
    int recvBuffer = RECEIVE_BUFFER_SIZE;
    setsockopt(iSocketClient->getSocketFd(), IPPROTO_TCP, TCP_NODELAY,
               reinterpret_cast<void *>(&on), sizeof(on));
    setsockopt(iSocketClient->getSocketFd(), SOL_SOCKET,  SO_SNDBUF,
               (const char*)&sendBuffer,      sizeof(int));
    setsockopt(iSocketClient->getSocketFd(), SOL_SOCKET,  SO_RCVBUF,
               (const char*)&recvBuffer,      sizeof(int));

    return true;
}

bool CSocketConnector::connectToServer()
{
    if ( ! iSocket->create() )
    {
	CCarLifeLog::carLifeLogLnWithPrefix("socket.create fail!");
        return false;
    }

    if ( ! iSocket->connect ( mdServerIP, mdServerPort, networkCardInterfaceName ) )
    {	
	CCarLifeLog::carLifeLogWithPrefix("mdServerIP: ");
	CCarLifeLog::carLifeLog(mdServerIP);
	CCarLifeLog::carLifeLog(" mdServerPort: ");
	CCarLifeLog::carLifeLog(mdServerPort);
	CCarLifeLog::carLifeLog("\n");
	
	CCarLifeLog::carLifeLogLnWithPrefix("socket.connect fail!");
        return false;
    }
    setConnectStatus(true);
    return true;
}

























