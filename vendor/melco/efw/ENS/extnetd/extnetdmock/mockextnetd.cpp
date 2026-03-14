#include "mockextnetd.h"
#include "mockextnetdimpl.h"
#include "mockapiwrapper.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extnetservice {
namespace impl {

MockExtNetD::MockExtNetD()
    : ExtNetD()
{
}

MockExtNetD::MockExtNetD(std::unique_ptr<ExtNetDImpl> ptr)
    :ExtNetD(std::move(ptr))
{
}

MockExtNetD::~MockExtNetD() {}

void MockExtNetD::start() noexcept
{
    ExtNetD::start();
}

void MockExtNetD::stop() noexcept
{
    ExtNetD::stop();
}

}  // namespace impl
}  // namespace extnetservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
