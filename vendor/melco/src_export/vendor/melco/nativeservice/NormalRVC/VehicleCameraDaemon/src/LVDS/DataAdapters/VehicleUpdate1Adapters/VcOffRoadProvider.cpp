/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VcOffRoadProvider.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

VcOffRoadProvider::VcOffRoadProvider(IConfigProvider<EOffRoad>& provider)
{
    EOffRoad readValue = provider.receiveParameter();
    mIsOffRoadActive = readValue == EOffRoad::PRESENT;
}

bool VcOffRoadProvider::getOffRoad() const { return mIsOffRoadActive; }

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
