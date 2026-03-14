/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VcXwdProvider.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

VcXwdProvider::VcXwdProvider(IConfigProvider<EXwd>& provider)
{
    EXwd readValue = provider.receiveParameter();
    if (readValue == EXwd::UNDEFINED) {
        mXwd = EXwd::XWD_2FT;
    }
    else {
        mXwd = readValue;
    }
}

EXwd VcXwdProvider::getXwd() const { return mXwd; }

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
