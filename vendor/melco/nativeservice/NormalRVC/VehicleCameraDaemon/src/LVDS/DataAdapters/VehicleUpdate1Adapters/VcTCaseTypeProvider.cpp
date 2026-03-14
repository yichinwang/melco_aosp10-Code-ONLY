/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VcTCaseTypeProvider.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

VcTCaseTypeProvider::VcTCaseTypeProvider(IConfigProvider<ETCaseType>& provider)
{
    ETCaseType readValue = provider.receiveParameter();
    if (readValue == ETCaseType::UNDEFINED) {
        mTCaseType = ETCaseType::NOT_PRESENT;
    }
    else {
        mTCaseType = readValue;
    }
}

ETCaseType VcTCaseTypeProvider::getTCaseType() const { return mTCaseType; }

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
