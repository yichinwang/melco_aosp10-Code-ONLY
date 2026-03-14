/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TerminationRequest.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

TerminationRequest::TerminationRequest(
    IEarlyMainStateMachine& sm,
    IEarlyCameraNotificationSender& earlyCameraNotificationSender)
    : EarlyMainBaseState(sm)
    , mEarlyCameraNotificationSender(earlyCameraNotificationSender)
{
}

void TerminationRequest::onEnter()
{
    mEarlyCameraNotificationSender.terminateEarlyCamera();
    mStateMachine.setState(EarlyMainStateId::EarlyMainFinished);
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
