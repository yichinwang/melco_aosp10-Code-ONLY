/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CpuComProxy.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using common::CpuCommand;
using cpucom::ICpuCom;
using cpucom::ICpuCommandErrorListener;
using cpucom::ICpuCommandListener;

CpuComProxy::CpuComProxy(std::unique_ptr<cpucom::ICpuCom> cpuCom)
    : mCpuCom(std::move(cpuCom))
{
    if (mCpuCom == nullptr) {
        MLOGE(LogFuncId::NRVC, LogId::CpuComProxy_ICpuCom_interface_is_null);
    }
}

bool CpuComProxy::isValidClient() const { return mCpuCom != nullptr; }

void CpuComProxy::send(const CpuCommand& command, const std::vector<uint8_t>& data)
{
    if (mCpuCom != nullptr) {
        mCpuCom->send(command, data);
    }
}

void CpuComProxy::subscribe(const CpuCommand& command, ICpuCommandListener* listener)
{
    if (mCpuCom != nullptr) {
        mCpuCom->subscribe(command, listener);
    }
}

void CpuComProxy::subscribe(const std::list<CpuCommand>& commands, ICpuCommandListener* listener)
{
    if (mCpuCom != nullptr) {
        mCpuCom->subscribe(commands, listener);
    }
}

void CpuComProxy::unsubscribe(const CpuCommand& command, ICpuCommandListener* listener)
{
    if (mCpuCom != nullptr) {
        mCpuCom->unsubscribe(command, listener);
    }
}

void CpuComProxy::unsubscribe(const std::list<CpuCommand>& commands, ICpuCommandListener* listener)
{
    if (mCpuCom != nullptr) {
        mCpuCom->unsubscribe(commands, listener);
    }
}

void CpuComProxy::setErrorCallback(ICpuCommandErrorListener* listener)
{
    if (mCpuCom != nullptr) {
        mCpuCom->setErrorCallback(listener);
    }
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
