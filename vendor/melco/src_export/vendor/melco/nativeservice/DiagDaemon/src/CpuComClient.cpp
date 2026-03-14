/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CpuComClient.h"
#include "DiagDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace diagdaemon {

static const CpuCommand COMMAND_DTC_NOTIFICATION{0xD2, 0x85};
std::unique_ptr<cpucom::ICpuCom> CpuComClient::mCpuCom = nullptr;

CpuComClient::CpuComClient(std::function<std::unique_ptr<cpucom::ICpuCom>()> cpuComCreator)
    : mCpuComCreator(cpuComCreator)
{
}

CpuComClient::~CpuComClient()
{
    if (!mCpuCom) {
        MLOGE(common::FunctionID::diag_daemon, LogID::CpuComClient_CpuCom_is_terminated);
        return;
    }
    mCpuCom->unsubscribe(CommandListener::COMMAND_DTC_CLEAR_NOTIFICATION, &mCommandListener);
    mCpuCom->unsubscribe(CommandListener::COMMAND_DTC_GENERAL_ENABLE, &mCommandListener);
    mCpuCom->setErrorCallback(nullptr);

    MLOGE(common::FunctionID::diag_daemon, LogID::CpuComClient_CpuCom_is_terminated);
}

bool CpuComClient::start()
{
    if (!mCpuCom) {
        if (mCpuComCreator) {
            mCpuCom = mCpuComCreator();
        }
        if (!mCpuCom) {
            MLOGE(common::FunctionID::diag_daemon,
                  LogID::CpuComClient_start_CpuCom_is_not_initialized);
            return false;
        }
    }
    mCpuCom->subscribe(CommandListener::COMMAND_DTC_CLEAR_NOTIFICATION, &mCommandListener);
    mCpuCom->subscribe(CommandListener::COMMAND_DTC_GENERAL_ENABLE, &mCommandListener);
    mCpuCom->setErrorCallback(&mCommandListener);
    return true;
}

void CpuComClient::stop()
{
    if (!mCpuCom) {
        MLOGE(common::FunctionID::diag_daemon, LogID::CpuComClient_CpuCom_is_terminated);
        return;
    }
    mCpuCom->unsubscribe(CommandListener::COMMAND_DTC_CLEAR_NOTIFICATION, &mCommandListener);
    mCpuCom->unsubscribe(CommandListener::COMMAND_DTC_GENERAL_ENABLE, &mCommandListener);
    mCpuCom->setErrorCallback(nullptr);
}

void CpuComClient::sendNotification(int troubleCode, DtcStatus_t status) const
{
    std::vector<uint8_t> data;
    data.push_back(static_cast<uint8_t>((troubleCode & 0x00ff0000) >> 16));
    data.push_back(static_cast<uint8_t>((troubleCode & 0x0000ff00) >> 8));
    data.push_back(static_cast<uint8_t>((troubleCode & 0x000000ff) >> 0));
    data.push_back(static_cast<uint8_t>(status));

    MLOGD(common::FunctionID::diag_daemon, LogID::CpuComClient_SendNotification, troubleCode,
          status);

    mCpuCom->send(COMMAND_DTC_NOTIFICATION, data);
}

void CpuComClient::setCommandListener(const CommandListener& commandListener)
{
    mCommandListener = commandListener;
}

}  // namespace diagdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

