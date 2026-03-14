/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ShowDiViaSurfaceflinger.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

ShowDiViaSurfaceflinger::ShowDiViaSurfaceflinger(
    IBootdStateMachine& sm,
    IEarlyHmiNotificationSender& earlyHmiNotificationSender,
    IDispStatusSender& mDispStatusSender)
    : BootdBaseState{sm}
    , mEarlyHmiNotificationSender{earlyHmiNotificationSender}
    , mDispStatSender{mDispStatusSender}
{
}

void ShowDiViaSurfaceflinger::onEnter()
{
    if (mStateMachine.context().isVpsReady()) {
        if (mStateMachine.context().isRvcOnAndroidPhase()) {
            mStateMachine.setState(BootdStateId::FinishEarlyHmi);
        }
        else {
            mEarlyHmiNotificationSender.displayDisclaimerWithAcceptButtonViaSurfaceflinger();
            mStateMachine.context().setDiDisplayed();
            mStateMachine.setState(BootdStateId::WaitAcceptButton);
        }
    }
    else {
        mEarlyHmiNotificationSender.displayDisclaimerViaSurfaceflinger();
        mStateMachine.context().setDiDisplayed();
        mStateMachine.setState(BootdStateId::WaitVpsReady);
    }
}

void ShowDiViaSurfaceflinger::onExit() { mDispStatSender.sendSplashscreenDisplay(); }

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
