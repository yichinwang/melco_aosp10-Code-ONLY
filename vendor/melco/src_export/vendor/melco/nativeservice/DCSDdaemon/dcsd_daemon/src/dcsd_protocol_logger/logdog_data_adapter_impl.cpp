/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DcsdLog.h"
#include "logdog_adapter_impl.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsd_daemon {

LogdogDataAdapterImpl::LogdogDataAdapterImpl(const int id,
                                             std::shared_ptr<ILogdogAdapterImpl> adapter)
{
    message_ = std::make_unique<LogdogCyclicData>(id);
    if (adapter != nullptr) {
        logdogAdapter_ = adapter;
    }
    else {
        LOGE("Invalid adapter parameter");
    }
}
ILogdogDataAdapter& LogdogDataAdapterImpl::put(const uint64_t content)
{
    message_->put(content);
    return *this;
}
ILogdogDataAdapter& LogdogDataAdapterImpl::put(const int content)
{
    message_->put(content);
    return *this;
}
ILogdogDataAdapter& LogdogDataAdapterImpl::put(const unsigned int content)
{
    message_->put(content);
    return *this;
}
ILogdogDataAdapter& LogdogDataAdapterImpl::put(const short content)
{
    message_->put(content);
    return *this;
}
ILogdogDataAdapter& LogdogDataAdapterImpl::put(const unsigned short content)
{
    message_->put(content);
    return *this;
}
ILogdogDataAdapter& LogdogDataAdapterImpl::put(const char content)
{
    message_->put(content);
    return *this;
}
ILogdogDataAdapter& LogdogDataAdapterImpl::put(const unsigned char content)
{
    message_->put(content);
    return *this;
}
ILogdogDataAdapter& LogdogDataAdapterImpl::put(const double content)
{
    message_->put(content);
    return *this;
}
ILogdogDataAdapter& LogdogDataAdapterImpl::put(const float content)
{
    message_->put(content);
    return *this;
}
ILogdogDataAdapter& LogdogDataAdapterImpl::put(const bool content)
{
    message_->put(content);
    return *this;
}
ILogdogDataAdapter& LogdogDataAdapterImpl::put(const int size, const std::string& content)
{
    message_->put(size, content);
    return *this;
}

int LogdogDataAdapterImpl::write(const int level) { return logdogAdapter_->write(*this, level); }

LogdogDataAdapterImpl::~LogdogDataAdapterImpl() {}

LogdogCyclicData& LogdogDataAdapterImpl::make() { return message_->make(); }

}  // namespace dcsd_daemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
