/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "NeutralStatusHolder.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

NeutralStatusHolder::NeutralStatusHolder()
    : mNeutralStatus(ENeutralStatus::SNA){};

ENeutralStatus NeutralStatusHolder::getNeutralStatus() const { return mNeutralStatus; }

void NeutralStatusHolder::onNeutralStatusNotified(ENeutralStatus neutralStatus)
{
    mNeutralStatus = neutralStatus;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com