/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include "DCSDMessenger.h"
#include "DiagDaemonLog.h"

#include <dcsd_server_constants.h>
#include <Executors.h>
#include <Socket.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace diagdaemon {

namespace common = com::mitsubishielectric::ahu::common;

std::shared_ptr<DCSDMessenger> gInstance = nullptr;

std::shared_ptr<DCSDMessenger> DCSDMessenger::getInstance()
{
    if (gInstance == nullptr) {
        gInstance = std::shared_ptr<DCSDMessenger>(new DCSDMessenger(), Deleter());
        gInstance->init();
    }
    MLOGI(common::FunctionID::diag_daemon, DCSDMessenger_GetInstance, (int)gInstance.use_count());
    return gInstance;
}

void DCSDMessenger::connectionClosedCallback()
{
    // NOTE: shouldn't happen in normal flow, potentially should be treated as an error
    gInstance->mIsConnected = false;
    MLOGI(common::FunctionID::diag_daemon, DCSDMessenger_Connection_Closed,
        (int)gInstance.use_count());
}

void DCSDMessenger::connectionResumedCallback()
{
    // NOTE: potentially a call connect() could be used to reconnect
    MLOGI(common::FunctionID::diag_daemon, DCSDMessenger_Connection_Resumed,
        (int)gInstance.use_count());
}

DCSDMessenger::DCSDMessenger() :
    Messenger(dscd_server::DCSD_NOTIFICATION_SOCKET_SERVER_NAME,
                std::make_unique<common::Socket>(),
                std::make_unique<common::PausableSingleThreadExecutor>(),
                std::make_unique<common::SingleThreadExecutor>()),
    mIsConnected(false)
{
}

DCSDMessenger::~DCSDMessenger()
{
    disconnect();
}

bool DCSDMessenger::connect()
{
    // forbid to connect for the global instance, only for childes
    if (mIsConnected == false && gInstance.use_count() > 1) {
        mIsConnected = Messenger::connect();
    }
    MLOGI(common::FunctionID::diag_daemon, DCSDMessenger_Connect,
        mIsConnected, (int)gInstance.use_count());
    return mIsConnected;
}

void DCSDMessenger::disconnect()
{
    // disconnect when only one or none child is alive
    if (mIsConnected == true && gInstance.use_count() <= 2) {
        mIsConnected = false;
        Messenger::disconnect();
    }
    MLOGI(common::FunctionID::diag_daemon, DCSDMessenger_Disconnect,
        mIsConnected, (int)gInstance.use_count());
}

bool DCSDMessenger::isConnected()
{
    return gInstance->mIsConnected;
}

int DCSDMessenger::getClientsCount()
{
    int count = gInstance.use_count() - 1;
    return count < 0 ? 0 : count;
}

bool DCSDMessenger::init()
{
    return common::Messenger<dscd_server::Commands>::initialize(
        connectionClosedCallback, connectionResumedCallback);
}

}  // namespace diagdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

