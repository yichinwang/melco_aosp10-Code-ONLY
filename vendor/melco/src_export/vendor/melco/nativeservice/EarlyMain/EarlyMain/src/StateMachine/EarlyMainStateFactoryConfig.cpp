/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EarlyMainStateFactoryConfig.h"

#include "EarlyMainStateFactory.h"
#include <DisplayRvc.h>
#include <EarlyMainFinished.h>
#include <IScreenHandler.h>
#include <ITimer.h>
#include <InitialState.h>
#include <IpcSender.h>
#include <ShowBlackScreen.h>
#include <ShowFinalBlackScreen.h>
#include <ShowSplash.h>
#include <ShowStartupAnimation.h>
#include <TerminationRequest.h>
#include <WaitEarlyCameraFinished.h>
#include <WaitSplashComplete.h>
#include <WaitSuspend.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

EarlyMainStateFactoryConfig::EarlyMainStateFactoryConfig(
    EarlyMainStateFactory& factory,
    IEventHandler& eventHandler,
    IScreenHandler& screenHandler,
    IDisplayResourceReleaser& displayResourceReleaser,
    IpcSender& ipcSender,
    IVcpuInfoController& vcpuInfoController,
    ITimer& earlyCameraFinishedTimer)
    : mFactory{factory}
    , mEventHandler{eventHandler}
    , mScreenHandler{screenHandler}
    , mDisplayResourceReleaser{displayResourceReleaser}
    , mIpcSender{ipcSender}
    , mVcpuInfoController{vcpuInfoController}
    , mEarlyCameraFinishedTimer{earlyCameraFinishedTimer}
{
}

void EarlyMainStateFactoryConfig::doConfig()
{
    mFactory.addCreator(EarlyMainStateId::InitialState,
                        [](auto& sm) { return std::make_unique<InitialState>(sm); });
    mFactory.addCreator(EarlyMainStateId::ShowStartupAnimation, [this](auto& sm) {
        return std::make_unique<ShowStartupAnimation>(sm, mScreenHandler);
    });
    mFactory.addCreator(EarlyMainStateId::ShowSplash, [this](auto& sm) {
        return std::make_unique<ShowSplash>(sm, mScreenHandler);
    });
    mFactory.addCreator(EarlyMainStateId::WaitSplashComplete, [this](auto& sm) {
        return std::make_unique<WaitSplashComplete>(
            sm, mIpcSender.getEarlyCameraNotificationSender(), mEarlyCameraFinishedTimer);
    });
    mFactory.addCreator(EarlyMainStateId::EarlyMainFinished, [this](auto& sm) {
        return std::make_unique<EarlyMainFinished>(sm, mIpcSender.getBootDaemonNotificationSender(),
                                                   mVcpuInfoController, mDisplayResourceReleaser);
    });
    mFactory.addCreator(EarlyMainStateId::WaitSuspend, [this](auto& sm) {
        return std::make_unique<WaitSuspend>(sm, mEventHandler);
    });
    mFactory.addCreator(EarlyMainStateId::ShowBlackScreen, [this](auto& sm) {
        return std::make_unique<ShowBlackScreen>(sm, mScreenHandler);
    });
    mFactory.addCreator(EarlyMainStateId::ShowFinalBlackScreen, [this](auto& sm) {
        return std::make_unique<ShowFinalBlackScreen>(sm, mScreenHandler);
    });
    mFactory.addCreator(EarlyMainStateId::DisplayRvc, [this](auto& sm) {
        return std::make_unique<DisplayRvc>(sm, mIpcSender.getEarlyCameraNotificationSender(),
                                            mScreenHandler);
    });
    mFactory.addCreator(EarlyMainStateId::TerminationRequest, [this](auto& sm) {
        return std::make_unique<TerminationRequest>(sm,
                                                    mIpcSender.getEarlyCameraNotificationSender());
    });
    mFactory.addCreator(EarlyMainStateId::WaitEarlyCameraFinished, [this](auto& sm) {
        return std::make_unique<WaitEarlyCameraFinished>(
            sm, mIpcSender.getEarlyCameraNotificationSender(), mEarlyCameraFinishedTimer);
    });
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
