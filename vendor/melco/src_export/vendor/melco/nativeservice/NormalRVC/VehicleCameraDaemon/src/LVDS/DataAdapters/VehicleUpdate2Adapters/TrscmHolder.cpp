/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TrscmHolder.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

TrscmHolder::TrscmHolder(IConfigProvider<bool>& provider)
    : mTrscmValue{provider.receiveParameter()}
{
}

bool TrscmHolder::getTrscm() const { return mTrscmValue; }

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
