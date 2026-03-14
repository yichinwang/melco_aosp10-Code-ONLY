/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#ifdef private
#undef private
#endif
#include "gmock/gmock.h"
#include <gtest/gtest.h>
#define private public

#include "exlogger/ExLoggerClientSocketThreadBase.h"

#include "poll_mock.h"
#include "socket_mock.h"

namespace
{

using mitsubishielectric::ahu::logdogdaemon::ExLoggerClientSocketThreadBase;
using mitsubishielectric::ahu::logdogdaemon::ExLoggerSendData;

/* ************************** Socket mock *********************************** */

uint8_t socket_send_fail = 1;
ssize_t socket_send_ret = 1;

ssize_t mock_socket_send(int sockfd, const void* buf, size_t len, int flags)
{
    if (!socket_send_fail)
    {
        return socket_send_ret;
    }
    else
    {
        return -1;
    }
}

uint8_t socket_socket_fail = 1;

int mock_socket_socket(int domain, int type, int protocol)
{
    if (!socket_socket_fail)
    {
        return 0;
    }
    else
    {
        return -1;
    }
}

uint8_t socket_recv_fail = 1;
std::vector<uint8_t> socket_recv_data;

ssize_t mock_socket_recv(int sockfd, void* buf, size_t len, int flags)
{
    if (!socket_recv_fail)
    {
        memcpy(buf, &socket_recv_data[0], len);
        return socket_recv_data.size();
    }
    else
    {
        return 0;
    }
}

/* ************************************************************************** */

/* ************************** Poll mock ************************************* */

uint8_t poll_poll_fail = 1;
int poll_poll_ret = 0;

int mock_poll_poll(struct pollfd fds[], nfds_t nfds, int timeout)
{
    if (!poll_poll_fail)
    {
        for (size_t i = 0; i < nfds; ++i)
        {
            fds[i].revents = fds[i].events;
        }

        return poll_poll_ret;
    }
    else
    {
        return 0;
    }
}

/* ************************************************************************** */

ExLoggerClientSocketThreadBase* obj = nullptr;
ExLoggerSendData* exLoggerSendData_obj = nullptr;

class mock_ExLoggerClientSocketThreadBase
    : public ExLoggerClientSocketThreadBase
{
public:
    mock_ExLoggerClientSocketThreadBase(const std::string& socketName)
        : ExLoggerClientSocketThreadBase(socketName)
    {
    }

    ExLoggerSendData*
    sendDataMaker(const std::string filefullPath) override
    {
        return exLoggerSendData_obj;
    }
};

class ExLoggerClientSocketThreadBaseTest : public ::testing::Test
{
protected:
    void SetUp() override
    {
        // set custom logic for system functions
        poll_mock_poll_set(&mock_poll_poll);
        socket_mock_recv_set(&mock_socket_recv);
        socket_mock_socket_set(&mock_socket_socket);
        socket_mock_send_set(&mock_socket_send);
    }

    void TearDown() override
    {
        // revert system functions to default
        poll_mock_poll_set(nullptr);
        socket_mock_recv_set(nullptr);
        socket_mock_socket_set(nullptr);
        socket_mock_send_set(nullptr);
    }
};

TEST_F(ExLoggerClientSocketThreadBaseTest, initializeAndStartThread)
{
    std::cerr << "ExLoggerClientSocketThreadBase_0" << std::endl;

    obj = new mock_ExLoggerClientSocketThreadBase("socketName");

    poll_poll_fail = 0;
    poll_poll_ret = 1;

    obj->threadStart();
    sleep(1);

    socket_socket_fail = 0;
    obj->threadRestart();
    sleep(1);
}

TEST_F(ExLoggerClientSocketThreadBaseTest, sendExternalLoggerResultWaiting)
{
    obj->sendExternalLoggerResultWaiting();
}

TEST_F(ExLoggerClientSocketThreadBaseTest, readMessage)
{
    const uint32_t kMaxBufferLength = 1024;
    std::vector<uint8_t> tmp(kMaxBufferLength,
        LOGDOG_EXLOGGER_NOTIFY_MSG_RESULT_SUCCESS);
    socket_recv_data = tmp;
    socket_recv_fail = 0;

    socket_recv_data[0] = LOGDOG_EXLOGGER_NOTIFY_MSG_STATE_CONNECTED;
    socket_recv_data[1] = LOGDOG_EXLOGGER_NOTIFY_MSG_STATE_DISCONNECTED;
    socket_recv_data[2] = LOGDOG_EXLOGGER_NOTIFY_MSG_RESULT_SUCCESS;
    socket_recv_data[3] = LOGDOG_EXLOGGER_NOTIFY_MSG_RESULT_SEND_ERROR;
    socket_recv_data[4] = LOGDOG_EXLOGGER_NOTIFY_MSG_STATE_DISCONNECTED;
    socket_recv_data[5] = LOGDOG_EXLOGGER_NOTIFY_MSG_RESULT_NONE;

    obj->threadRestart();
    usleep(500000);
    socket_recv_data.clear();
    for (size_t i = 0; i < 5; i++)
    {
        obj->sendExternalLoggerResultWaiting();
    }
    // sleep(1);
}

TEST_F(ExLoggerClientSocketThreadBaseTest, sendDataFile)
{
    std::vector<std::string> data { "filepath1" };
    obj->sendDataFile(data);
    exLoggerSendData_obj = new ExLoggerSendData();
    uint8_t* sendData = new uint8_t[5];
    exLoggerSendData_obj->buff = sendData;
    obj->sendDataFile(data);

    exLoggerSendData_obj = new ExLoggerSendData();
    sendData = new uint8_t[5];
    exLoggerSendData_obj->buff = sendData;
    obj->setExternalLoggerConnected(true);
    obj->sendDataFile(data);

    exLoggerSendData_obj = new ExLoggerSendData();
    sendData = new uint8_t[5];
    exLoggerSendData_obj->buff = sendData;
    socket_send_fail = 0;
    obj->setExternalLoggerConnected(true);
    obj->sendDataFile(data);

    obj->externalLoggerWaitingForReconnection();
}

TEST_F(ExLoggerClientSocketThreadBaseTest, stopAndDeleteThread)
{
    obj->threadAbort();
    obj->threadJoin();
    delete obj;
    std::cerr << "ExLoggerClientSocketThreadBase_1" << std::endl;
}

} // namespace
