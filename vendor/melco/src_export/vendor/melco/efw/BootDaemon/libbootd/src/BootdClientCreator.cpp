/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// LCOV_EXCL_START
// This is excluded from a unit test coverage report because it has no logic.

#include <BootdClientCreator.h>

#include <CameraDaemonClient.h>
#include <EarlyHmiClient.h>

#include <SocketClient.h>

#include <LibBootdLog.h>

#include <memory>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace lib {

std::unique_ptr<IEarlyHmiClient> BootdClientCreator::createEarlyHmiClient(
    std::weak_ptr<IEarlyHmiListener> listener)
{
    InitializeLogMessages();
    return std::make_unique<EarlyHmiClient>(std::make_unique<SocketClient>(), listener);
}

std::unique_ptr<ICameraDaemonClient> BootdClientCreator::createCameraDaemonClient(
    std::weak_ptr<ICameraDaemonListener> listener)
{
    InitializeLogMessages();
    return std::make_unique<CameraDaemonClient>(std::make_unique<SocketClient>(), listener);
}

}  // namespace lib
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

// LCOV_EXCL_STOP
