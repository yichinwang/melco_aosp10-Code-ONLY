/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "KeyEventDispatcherHolder.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {
namespace impl {

KeyEventDispatcherHolder::KeyEventDispatcherHolder(
    IMessageServer& messageServer,
    ListenerManager& listenerManager,
    IMonitorListenerProvider& monitorListenerProvider,
    IMonitorKeyConverter& monitorKeyConverter,
    IKeyConverter& keyConverter,
    IKeySuspendStatus& keySuspendStatus)
    : mAndroidFwKeyEventNotifier{messageServer}
    , mSecondPartyAppKeyEventNotifier{messageServer}
    , mKeyEventNotifier{messageServer, listenerManager}
    , mMonitorNotifier{messageServer, monitorListenerProvider}
    , mKeyEventProcessor{mKeyEventNotifier, keyConverter}
    , mSecondPartyAppKeyEventProcessor{mSecondPartyAppKeyEventNotifier, mKeyEventProcessor,
                                       keyConverter}
    , mAndroidFwKeyEventProcessor{mAndroidFwKeyEventNotifier, mSecondPartyAppKeyEventProcessor,
                                  keyConverter}
    , mSuspendedKeyChecker{mAndroidFwKeyEventProcessor, keySuspendStatus}
    , mMonitorEventProcessor{mMonitorNotifier, mSuspendedKeyChecker, monitorKeyConverter}
{
}

auto KeyEventDispatcherHolder::getIAndroidFwKeyEventSubscription()
    -> IAndroidFwKeyEventSubscription&
{
    return mAndroidFwKeyEventNotifier;
}

auto KeyEventDispatcherHolder::getISecondPartyAppKeyEventSubscription()
    -> ISecondPartyAppKeyEventSubscription&
{
    return mSecondPartyAppKeyEventNotifier;
}

auto KeyEventDispatcherHolder::getIKeyEventProcessor() -> IKeyEventProcessor&
{
    return mMonitorEventProcessor;
}

auto KeyEventDispatcherHolder::getEiksKeyEventProcessor() -> IKeyEventProcessor&
{
    return mKeyEventProcessor;
}

}  // namespace impl
}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
