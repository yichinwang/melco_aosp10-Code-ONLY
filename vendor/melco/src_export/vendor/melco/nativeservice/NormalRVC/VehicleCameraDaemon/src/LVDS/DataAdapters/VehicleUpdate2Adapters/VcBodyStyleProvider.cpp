/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VcBodyStyleProvider.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

VcBodyStyleProvider::VcBodyStyleProvider(IConfigProvider<EBodyStyle>& provider)
{
    EBodyStyle readValue = provider.receiveParameter();
    if (readValue == EBodyStyle::UNDEFINED) {
        mBodyStyle = EBodyStyle::BODY_SNA;
    }
    else {
        mBodyStyle = readValue;
    }
}

EBodyStyle VcBodyStyleProvider::getBodyStyle() const { return mBodyStyle; }

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
