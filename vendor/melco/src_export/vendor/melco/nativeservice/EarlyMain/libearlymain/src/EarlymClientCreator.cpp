/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <EarlymClientCreator.h>

#include <BootdClient.h>
#include <EarlyCameraClient.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace lib {

std::unique_ptr<IBootdClient> EarlymClientCreator::createBootdClient(
    std::weak_ptr<IBootdListener> listener)
{
    return std::make_unique<BootdClient>(listener);
}

std::unique_ptr<IEarlyCameraClient> EarlymClientCreator::createEarlyCameraClient(
    std::weak_ptr<IEarlyCameraListener> listener)
{
    return std::make_unique<EarlyCameraClient>(listener);
}

}  // namespace lib
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
