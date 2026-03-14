
#include "mockextnetdimpl.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extnetservice {
namespace impl {

MockExtNetDImpl::MockExtNetDImpl(std::shared_ptr<utils::ApiWrapper> apiWrapper)
    : ExtNetDImpl(apiWrapper)
{
}

MockExtNetDImpl::~MockExtNetDImpl() {}

void MockExtNetDImpl::onReadyRead(ExtNetDClientSocketPtr socket) noexcept
{
    ExtNetDImpl::onReadyRead(socket);
}

void MockExtNetDImpl::sendExecStatus(ExtNetDClientSocketPtr socket,
                                     const std::string& status) noexcept
{
    ExtNetDImpl::sendExecStatus(socket, status);
}

int MockExtNetDImpl::execCmd(Command& command) noexcept { return ExtNetDImpl::execCmd(command); }
}  // namespace impl
}  // namespace extnetservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
