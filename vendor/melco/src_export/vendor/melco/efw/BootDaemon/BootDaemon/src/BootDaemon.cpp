/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// LCOV_EXCL_START
// This is excluded from a unit test coverage report because this class has no logic inside and is
// used as a holder for other objects.

#include "BootDaemon.h"

#include <BootDaemonClientCreator.h>
#include <ClientCreator.h>
#include <CpuCom.h>
#include <EarlymClientCreator.h>
#include <InBootdEvent.h>

#include "BootDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

BootDaemon::BootDaemon(
    IEventReceiver& eventReceiver,
    IEventSource& eventSource,
    IMessageReceiver& messageReceiver,
    IDisconnectListener& disconnectListener,
    IClientIdProvider& clientIdProvider,
    IMessageServer& messageServer,
    std::chrono::milliseconds earlymainTimeout,
    std::weak_ptr<earlymainlib::IBootdListener> earlyServicesReceiver,
    std::unique_ptr<earlymainlib::IBootdClient> earlyServicesNativeClient,
    std::weak_ptr<earlycameralib::IBootDaemonListener> earlyCameraStatusReceiver,
    std::unique_ptr<earlycameralib::IEarlyBootDaemonClient> earlyCameraNativeClient,
    IAndroidPropertyGetter& androidPropertyGetter,
    IHwComposerSwitcher& hwComposerSwitcher,
    std::shared_ptr<ISysfsNode> userStatusNode,
    std::shared_ptr<cpucom::v2::ICpuCom> cpuComNativeClient,
    vpdlib::IBootDaemonCallback& vpdHmiSubscription,
    std::unique_ptr<vehiclepwrmgr::lib::IBootDaemonClient> vpdNativeClient)
    : mEventReceiver{eventReceiver}
    , mEventSource{eventSource}
    , mSocketServer{messageReceiver, disconnectListener, messageServer}
    , mEarlyMainWaitingTimer{mEventReceiver, earlymainTimeout}
    , mStateMachine{mStateFactory}
    , mIpcSender{mSocketServer, clientIdProvider, mVpdHmiClient}
    , mEarlyServicesReceiver{earlyServicesReceiver}
    , mEarlyServicesBootdClient{std::move(earlyServicesNativeClient)}
    , mEarlyServicesSender{mEarlyServicesBootdClient.get()}
    , mEarlyCameraStatusReceiver{earlyCameraStatusReceiver}
    , mEarlyCameraClient{std::move(earlyCameraNativeClient)}
    , mEarlyCameraNotificationSender{mEarlyCameraClient.get()}
    , mStateMachineDecorator{mStateMachine,          mIpcSender.getCameraDaemonNotificationSender(),
                             mEarlyServicesSender,   mEarlyCameraNotificationSender,
                             mVpdHmiClient,          mEarlyMainWaitingTimer,
                             mStateMachine.context()}
    , mEventHandler{mEventSource, mEventReceiver, mStateMachineDecorator}
    , mEventHandlerConfig{mEventHandler}
    , mAndroidPropertyGetter{androidPropertyGetter}
    , mSurfaceflingerDetector{mEventReceiver, mAndroidPropertyGetter}
    , mHwComposerSwitcher{hwComposerSwitcher}
    , mEarlyServicesController{mEventReceiver, userStatusNode}
    , mCpuComClient{cpuComNativeClient, mEventReceiver}
    , mFactoryConfig{mStateFactory,           mCpuComClient,          mIpcSender,
                     mSurfaceflingerDetector, mHwComposerSwitcher,    mEarlyServicesController,
                     mEarlyServicesSender,    mEarlyMainWaitingTimer, mAnimationController}
    , mVpdHmiSubscription{vpdHmiSubscription}
    , mVpdHmiClient{mVpdHmiSubscription}
    , mVpdNativeClient{std::move(vpdNativeClient)}
    , mVpdClient{mVpdNativeClient.get(), mVpdHmiClient}
{
    mFactoryConfig.doConfig();
    mEventHandlerConfig.doConfig();

    mStateMachine.setState(BootdStateId::WaitEarlyHmiReady);
}

BootDaemon::~BootDaemon() { stop(); }

void BootDaemon::start()
{
    mSocketServer.start();
    mEarlyServicesController.startObserveEarlyServicesStatuses();

    mEventHandler.start();
}

void BootDaemon::stop()
{
    mEventReceiver.onEventReceived(common::InBootdEvent::commonTermination);
    mEventHandler.stop();
    mSocketServer.stop();
    mEarlyServicesController.stopObservingEarlyServicesStatuses();
    mSurfaceflingerDetector.stop();
    mEarlyMainWaitingTimer.stop();
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

// LCOV_EXCL_STOP
