#include "mock_logdog_adapter_impl.h"

MockLogdogAdapterImpl::MockLogdogAdapterImpl()
    : LogdogAdapterImpl(1001)
{
}

int MockLogdogAdapterImpl::write(LogdogDataAdapterImpl&, int) { return 0; }

int MockLogdogAdapterImpl::initialize() { return 1; }

int MockLogdogAdapterImpl::terminate() { return 1; }

std::shared_ptr<ILogdogDataAdapter> MockLogdogAdapterImpl::createData(const int id)
{
    return std::make_shared<MockLogdogDataAdapterImpl>(id, getptr());
}

std::shared_ptr<LogdogAdapterImpl> MockLogdogAdapterImpl::getptr() { return shared_from_this(); }

MockLogdogDataAdapterImpl::MockLogdogDataAdapterImpl(int i, std::shared_ptr<LogdogAdapterImpl> p)
    : LogdogDataAdapterImpl(i, p)
{
    id = i;
    adapter = std::static_pointer_cast<MockLogdogAdapterImpl>(p);
}

ILogdogDataAdapter& MockLogdogDataAdapterImpl::put(const uint64_t content)
{
    return makePut(content);
}

ILogdogDataAdapter& MockLogdogDataAdapterImpl::put(const int content) { return makePut(content); }

ILogdogDataAdapter& MockLogdogDataAdapterImpl::put(const unsigned int content)
{
    return makePut(content);
}

ILogdogDataAdapter& MockLogdogDataAdapterImpl::put(const short content) { return makePut(content); }

ILogdogDataAdapter& MockLogdogDataAdapterImpl::put(const unsigned short content)
{
    return makePut(content);
}

ILogdogDataAdapter& MockLogdogDataAdapterImpl::put(const char content) { return makePut(content); }

ILogdogDataAdapter& MockLogdogDataAdapterImpl::put(const unsigned char content)
{
    adapter->to_write.push_back(std::make_pair(id, content));
    return makePut(content);
}

ILogdogDataAdapter& MockLogdogDataAdapterImpl::put(const double content)
{
    return makePut(content);
}

ILogdogDataAdapter& MockLogdogDataAdapterImpl::put(const float content) { return makePut(content); }

ILogdogDataAdapter& MockLogdogDataAdapterImpl::put(const bool content) { return makePut(content); }

ILogdogDataAdapter& MockLogdogDataAdapterImpl::put(const int, const std::string&) { return *this; }

int MockLogdogDataAdapterImpl::write(const int) { return 0; }
