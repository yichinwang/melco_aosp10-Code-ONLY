/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EarlyCameraListenerHolders.h"
#include "EarlymClientCreator.h"

#include "MockEarlyCameraClientProxi.h"
#include "MockIBootdClient.h"
#include "MockIEarlyCameraClient.h"
namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

static std::weak_ptr<earlymain::lib::IBootdListener> gsBootListener;
static std::weak_ptr<earlymain::lib::IEarlyCameraListener> gsEarlyCameraListener;

std::shared_ptr<earlymain::lib::IBootdListener> EarlyCameraListenerHolders::getBootListener()
{
    return gsBootListener.lock();
}

std::shared_ptr<earlymain::lib::IEarlyCameraListener>
EarlyCameraListenerHolders::getEarlyCameraListener()
{
    return gsEarlyCameraListener.lock();
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace lib {

std::unique_ptr<IBootdClient> EarlymClientCreator::createBootdClient(
    std::weak_ptr<IBootdListener> listener)
{
    earlycamera::gsBootListener = listener;
    return std::make_unique<earlycamera::MockIBootdClient>();
}

std::unique_ptr<IEarlyCameraClient> EarlymClientCreator::createEarlyCameraClient(
    std::weak_ptr<IEarlyCameraListener> listener)
{
    earlycamera::gsEarlyCameraListener = listener;

    return std::unique_ptr<IEarlyCameraClient>{
        new earlycamera::MockEarlyCameraClientProxi{earlycamera::getMockEarlyCameraClient()}};
}

}  // namespace lib
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
