/**
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <ServerSocket.h>
#include <Socket.h>
#include <memory>

#include "dcsd_server_socket.h"

using com::mitsubishielectric::ahu::common::ServerSocket;
using com::mitsubishielectric::ahu::common::Socket;

DcsdServerSocket::DcsdServerSocket(std::unique_ptr<ServerSocket> sock)
    : server_socket_(std::move(sock))
{
    ServerSocket::onNewConnection_t newConnection = [](std::shared_ptr<Socket>) {};
    ServerSocket::onConnectionClosed_t connectionClosed = [](std::shared_ptr<Socket>) {};
    ServerSocket::onReadyRead_t readyRead = [](std::shared_ptr<Socket>) {};

        bool result = server_socket_->start(newConnection, connectionClosed, readyRead);
        LOGI("Server start %d", result);
}
DcsdServerSocket::~DcsdServerSocket()
{
        server_socket_->stop();
        server_socket_.reset();
}
