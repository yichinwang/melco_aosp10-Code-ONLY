/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "RrDuallyPresentHolder.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

RrDuallyPresentHolder::RrDuallyPresentHolder(IConfigProvider<EDuallyPrsnt>& provider)
{
    EDuallyPrsnt readValue = provider.receiveParameter();
    mIsDuallyPresentActive = readValue == EDuallyPrsnt::PRESENT;
}

bool RrDuallyPresentHolder::getDuallyPresent() const { return mIsDuallyPresentActive; }

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
