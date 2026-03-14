/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "BootdStateFactoryConfig.h"

#include <CancelShutdownAnimation.h>
#include <FinishEarlyHmi.h>
#include <ForcedCompletionEarlyServices.h>
#include <RequestDisplayStartupAnimationViaSurfaceflinger.h>
#include <RequestEndScreen.h>
#include <RequestSplashScreen.h>
#include <ShowBlackScreenViaSurfaceflinger.h>
#include <ShowDiViaSurfaceflinger.h>
#include <ShowTransparentScreenAfterBlackScreen.h>
#include <ShowTransparentScreenOnEarlyPhase.h>
#include <ShowTransparentScreenOnIdle.h>
#include <ShowTransparentScreenOnStart.h>
#include <ShowTransparentScreenOnSystemStateDetectionBs.h>
#include <ShowTransparentScreenViaSurfaceflinger.h>
#include <ShutdownAnimationRequested.h>
#include <SystemStateDetectionOnBlackScreen.h>
#include <SystemStateDetectionOnCameraReady.h>
#include <SystemStateDetectionOnEarlyRvc.h>
#include <WaitAcceptButton.h>
#include <WaitCameraReady.h>
#include <WaitCameraReadyOnEarlyRvc.h>
#include <WaitEarlyHmiReady.h>
#include <WaitEarlyServicesTerminated.h>
#include <WaitEarlyServicesTerminationOnEarlyRvc.h>
#include <WaitEarlyShiftPositionNormal.h>
#include <WaitShiftPositionNormal.h>
#include <WaitShiftPositionNormalOnCameraReady.h>
#include <WaitStartupAnimationComplete.h>
#include <WaitSurfaceFlinger.h>
#include <WaitSuspend.h>
#include <WaitVpsReady.h>
#include <WaitVpsReadyOnIdle.h>
#include <WaitVpsReadyOnStart.h>

#include <cassert>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

BootdStateFactoryConfig::BootdStateFactoryConfig(
    BootdStateFactory& factory,
    CpuComClient& cpuComClient,
    IpcSender& ipcSender,
    ISurfaceflingerDetector& surfaceflingerDetector,
    IHwComposerSwitcher& hwComposerSwitcher,
    IEarlyServicesController& earlyServicesController,
    IEarlyServicesNotificationSender& earlyServicesNotificationSender,
    ITimer& earlyMainWaitingTimer,
    IAnimationController& animationController)
    : mFactory{factory}
    , mCpuComClient{cpuComClient}
    , mIpcSender{ipcSender}
    , mSurfaceflingerDetector{surfaceflingerDetector}
    , mHwComposerSwitcher{hwComposerSwitcher}
    , mEarlyServicesController{earlyServicesController}
    , mEarlyServicesNotificationSender{earlyServicesNotificationSender}
    , mEarlyMainWaitingTimer{earlyMainWaitingTimer}
    , mAnimationController{animationController}
{
}

void BootdStateFactoryConfig::doConfig()
{
    // Main branch
    mFactory.addCreator(BootdStateId::WaitEarlyHmiReady, [this](auto& sm) {
        return std::make_unique<WaitEarlyHmiReady>(sm, mHwComposerSwitcher);
    });

    mFactory.addCreator(BootdStateId::WaitSurfaceFlinger, [this](auto& sm) {
        return std::make_unique<WaitSurfaceFlinger>(sm, mSurfaceflingerDetector, mCpuComClient);
    });

    mFactory.addCreator(BootdStateId::WaitCameraReady,
                        [](auto& sm) { return std::make_unique<WaitCameraReady>(sm); });

    mFactory.addCreator(BootdStateId::WaitEarlyServicesTerminated, [this](auto& sm) {
        return std::make_unique<WaitEarlyServicesTerminated>(
            sm, mIpcSender.getCameraDaemonNotificationSender(), mEarlyServicesNotificationSender,
            mCpuComClient.getEarlyStartCompleteSender(), mEarlyMainWaitingTimer,
            mAnimationController, mHwComposerSwitcher);
    });

    mFactory.addCreator(BootdStateId::RequestSplashScreen, [this](auto& sm) {
        return std::make_unique<RequestSplashScreen>(sm, mIpcSender.getEarlyHmiNotificationSender(),
                                                     mCpuComClient.getDispStatusSender());
    });

    mFactory.addCreator(BootdStateId::ShowDiViaSurfaceflinger, [this](auto& sm) {
        return std::make_unique<ShowDiViaSurfaceflinger>(
            sm, mIpcSender.getEarlyHmiNotificationSender(), mCpuComClient.getDispStatusSender());
    });

    mFactory.addCreator(BootdStateId::WaitVpsReady,
                        [](auto& sm) { return std::make_unique<WaitVpsReady>(sm); });

    mFactory.addCreator(BootdStateId::WaitAcceptButton, [this](auto& sm) {
        return std::make_unique<WaitAcceptButton>(sm, mIpcSender.getEarlyHmiNotificationSender());
    });

    mFactory.addCreator(BootdStateId::FinishEarlyHmi, [this](auto& sm) {
        return std::make_unique<FinishEarlyHmi>(sm, mIpcSender.getEarlyHmiNotificationSender(),
                                                mIpcSender.getCameraDaemonNotificationSender(),
                                                mIpcSender.getVpdNotificationSenderWrapper(),
                                                mEarlyServicesController, mHwComposerSwitcher);
    });

    mFactory.addCreator(BootdStateId::RequestEndScreen, [this](auto& sm) {
        return std::make_unique<RequestEndScreen>(sm, mIpcSender.getEarlyHmiNotificationSender());
    });

    mFactory.addCreator(BootdStateId::WaitSuspend,
                        [](auto& sm) { return std::make_unique<WaitSuspend>(sm); });

    // Subsidiary states for system state checking
    mFactory.addCreator(BootdStateId::SystemStateDetectionOnCameraReady, [this](auto& sm) {
        return std::make_unique<SystemStateDetectionOnCameraReady>(
            sm, mCpuComClient.getSwitchOnStatusRequestSender());
    });

    // Reverse gear branch
    mFactory.addCreator(BootdStateId::WaitShiftPositionNormal, [this](auto& sm) {
        return std::make_unique<WaitShiftPositionNormal>(
            sm, mIpcSender.getEarlyHmiNotificationSender());
    });

    mFactory.addCreator(BootdStateId::WaitEarlyShiftPositionNormal, [this](auto& sm) {
        return std::make_unique<WaitEarlyShiftPositionNormal>(
            sm, mIpcSender.getEarlyHmiNotificationSender(), mEarlyServicesNotificationSender);
    });

    mFactory.addCreator(BootdStateId::WaitCameraReadyOnEarlyRvc, [this](auto& sm) {
        return std::make_unique<WaitCameraReadyOnEarlyRvc>(sm, mEarlyServicesNotificationSender,
                                                           mEarlyMainWaitingTimer);
    });

    mFactory.addCreator(BootdStateId::WaitEarlyServicesTerminationOnEarlyRvc, [this](auto& sm) {
        return std::make_unique<WaitEarlyServicesTerminationOnEarlyRvc>(
            sm, mIpcSender.getCameraDaemonNotificationSender(),
            mCpuComClient.getEarlyStartCompleteSender(), mEarlyMainWaitingTimer,
            mHwComposerSwitcher);
    });

    mFactory.addCreator(BootdStateId::WaitShiftPositionNormalOnCameraReady, [this](auto& sm) {
        return std::make_unique<WaitShiftPositionNormalOnCameraReady>(
            sm, mIpcSender.getEarlyHmiNotificationSender());
    });

    mFactory.addCreator(BootdStateId::SystemStateDetectionOnEarlyRvc, [this](auto& sm) {
        return std::make_unique<SystemStateDetectionOnEarlyRvc>(
            sm, mCpuComClient.getSwitchOnStatusRequestSender(), mAnimationController);
    });

    mFactory.addCreator(BootdStateId::ShowTransparentScreenOnEarlyPhase, [this](auto& sm) {
        return std::make_unique<ShowTransparentScreenOnEarlyPhase>(
            sm, mIpcSender.getEarlyHmiNotificationSender());
    });

    mFactory.addCreator(BootdStateId::ShowTransparentScreenOnStart, [this](auto& sm) {
        return std::make_unique<ShowTransparentScreenOnStart>(
            sm, mIpcSender.getEarlyHmiNotificationSender(), mAnimationController);
    });

    mFactory.addCreator(BootdStateId::ShowTransparentScreenViaSurfaceflinger, [this](auto& sm) {
        return std::make_unique<ShowTransparentScreenViaSurfaceflinger>(
            sm, mIpcSender.getEarlyHmiNotificationSender());
    });

    mFactory.addCreator(BootdStateId::ShowTransparentScreenAfterBlackScreen, [this](auto& sm) {
        return std::make_unique<ShowTransparentScreenAfterBlackScreen>(
            sm, mIpcSender.getEarlyHmiNotificationSender());
    });

    mFactory.addCreator(BootdStateId::ShowTransparentScreenOnSystemStateDetectionBs,
                        [this](auto& sm) {
                            return std::make_unique<ShowTransparentScreenOnSystemStateDetectionBs>(
                                sm, mIpcSender.getEarlyHmiNotificationSender());
                        });

    // User off branch
    mFactory.addCreator(BootdStateId::ShowBlackScreenViaSurfaceflinger, [this](auto& sm) {
        return std::make_unique<ShowBlackScreenViaSurfaceflinger>(
            sm, mIpcSender.getEarlyHmiNotificationSender(), mCpuComClient.getDispStatusSender());
    });

    mFactory.addCreator(BootdStateId::SystemStateDetectionOnBlackScreen, [this](auto& sm) {
        return std::make_unique<SystemStateDetectionOnBlackScreen>(
            sm, mCpuComClient.getSwitchOnStatusRequestSender(), mAnimationController);
    });

    mFactory.addCreator(
        BootdStateId::RequestDisplayStartupAnimationViaSurfaceflinger, [this](auto& sm) {
            return std::make_unique<RequestDisplayStartupAnimationViaSurfaceflinger>(
                sm, mIpcSender.getEarlyHmiNotificationSender(),
                mCpuComClient.getDispStatusSender());
        });

    mFactory.addCreator(BootdStateId::WaitStartupAnimationComplete, [](auto& sm) {
        return std::make_unique<WaitStartupAnimationComplete>(sm);
    });

    // Shutdown animation request branсh
    mFactory.addCreator(BootdStateId::ShutdownAnimationRequested, [this](auto& sm) {
        return std::make_unique<ShutdownAnimationRequested>(
            sm, mIpcSender.getEarlyHmiNotificationSender(),
            mCpuComClient.getShutdownAnimationStatusSender());
    });

    mFactory.addCreator(BootdStateId::CancelShutdownAnimation, [this](auto& sm) {
        return std::make_unique<CancelShutdownAnimation>(
            sm, mIpcSender.getEarlyHmiNotificationSender(),
            mCpuComClient.getShutdownAnimationStatusSender(), mAnimationController);
    });

    // Idle-specifyc branch
    mFactory.addCreator(BootdStateId::WaitVpsReadyOnStart,
                        [](auto& sm) { return std::make_unique<WaitVpsReadyOnStart>(sm); });

    mFactory.addCreator(BootdStateId::WaitVpsReadyOnIdle, [this](auto& sm) {
        return std::make_unique<WaitVpsReadyOnIdle>(sm,
                                                    mCpuComClient.getSwitchOnStatusRequestSender());
    });

    mFactory.addCreator(BootdStateId::ShowTransparentScreenOnIdle, [this](auto& sm) {
        return std::make_unique<ShowTransparentScreenOnIdle>(
            sm, mIpcSender.getEarlyHmiNotificationSender());
    });

    // special state for ForcedCompletionEarlyServices
    mFactory.addCreator(BootdStateId::ForcedCompletionEarlyServices, [this](auto& sm) {
        return std::make_unique<ForcedCompletionEarlyServices>(
            sm, mEarlyServicesNotificationSender, mEarlyServicesController,
            mIpcSender.getCameraDaemonNotificationSender(),
            mCpuComClient.getEarlyStartCompleteSender(), mIpcSender.getEarlyHmiNotificationSender(),
            mHwComposerSwitcher);
    });

    assert(mFactory.isFactoryMapCompleted());
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
