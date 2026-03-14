/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "BootDaemonClientCreator.h"
#include "BootDaemonClient.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {
namespace lib {

std::unique_ptr<IEarlyBootDaemonClient> BootDaemonClientCreator::createBootDaemonClient(
    std::weak_ptr<IBootDaemonListener> listener)
{
    return std::make_unique<BootDaemonClient>(listener);
}

}  // namespace lib
}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
