/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VpdNotificationSenderWrapper.h"

#include <IBootdFsmContext.h>
#include <IVpdNotificationSender.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

VpdNotificationSenderWrapper::VpdNotificationSenderWrapper(
    IVpdNotificationSender& vpdNotificationSender)
    : mVpdNotificationSender{vpdNotificationSender}
{
}

void VpdNotificationSenderWrapper::sendHandOffResponsibility(const IBootdFsmContext& context)
{
    if (isStartupAnimationDisplayed(context.isStartupAnimationDisplayed(),
                                    context.isStartupAnimationRequested(), context.isUserOn()) ||
        context.isEarlyHmiEndRequested()) {
        if (context.isDiDisplayed()) {
            mVpdNotificationSender.handOffResponsibilityStartupAnimationAndDiDisplayed();
        }
        else {
            mVpdNotificationSender.handOffResponsibilityStartupAnimationDisplayed();
        }
    }
    else {
        mVpdNotificationSender.handOffResponsibility();
    }
}

bool VpdNotificationSenderWrapper::isStartupAnimationDisplayed(const bool startupAnim,
                                                               const bool startupAnimRequest,
                                                               const bool userOn)
{
    return startupAnim || (startupAnimRequest && (!userOn));
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
