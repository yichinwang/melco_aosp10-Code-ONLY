/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "NotifyCloseResult.h"

#include "IFdrStateMachine.h"
#include "IFileCloseListener.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

NotifyCloseResult::NotifyCloseResult(IFdrStateMachine& sm, IFileCloseListener& listener)
    : FdrAbstractState{sm}
    , mFileCloseListener{listener}
{
}

void NotifyCloseResult::onEnter()
{
    mFileCloseListener.onFileClosed();
    transitionTo(FdrStateId::NormalOperation);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
