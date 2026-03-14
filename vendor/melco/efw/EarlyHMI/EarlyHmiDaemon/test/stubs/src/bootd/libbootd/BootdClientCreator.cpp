/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "BootdClientCreator.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace lib {

std::weak_ptr<IEarlyHmiListener> BootdClientCreator::mockEarlyHmiListener;

std::unique_ptr<IEarlyHmiClient> BootdClientCreator::createEarlyHmiClient(
    std::weak_ptr<IEarlyHmiListener> listener)
{
    mockEarlyHmiListener = listener;
    return nullptr;
}

std::weak_ptr<IEarlyHmiListener> BootdClientCreator::getListener() { return mockEarlyHmiListener; }

}  // namespace lib
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
