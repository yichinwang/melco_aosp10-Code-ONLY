/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "logdog_adapter_impl.h"

using logdCyclic_ = mitsubishielectric::ahu::logdoglib::LogdogCyclic;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsd_daemon {

LogdogAdapterImpl::LogdogAdapterImpl(int functionId)
    : functionId_(functionId)
{
}

int LogdogAdapterImpl::write(LogdogDataAdapterImpl& data, const int level)
{
    return logdCyclic_::getInstance(functionId_).write(data.make(), level);
}

int LogdogAdapterImpl::initialize() { return logdCyclic_::getInstance(functionId_).initialize(); }

int LogdogAdapterImpl::terminate() { return logdCyclic_::getInstance(functionId_).terminate(); }

std::shared_ptr<ILogdogDataAdapter> LogdogAdapterImpl::createData(const int id)
{
    return std::make_shared<LogdogDataAdapterImpl>(id, getptr());
}

LogdogAdapterImpl::~LogdogAdapterImpl()
{
    try {
        terminate();
    }
    catch (const std::bad_alloc& ex) {
        return;
    }
}

std::shared_ptr<LogdogAdapterImpl> LogdogAdapterImpl::getptr() { return shared_from_this(); };

}  // namespace dcsd_daemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
