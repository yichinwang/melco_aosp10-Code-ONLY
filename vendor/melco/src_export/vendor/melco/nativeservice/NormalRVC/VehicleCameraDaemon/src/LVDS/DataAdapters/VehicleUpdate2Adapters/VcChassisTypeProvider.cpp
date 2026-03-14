/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VcChassisTypeProvider.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

VcChassisTypeProvider::VcChassisTypeProvider(IConfigProvider<uint8_t>& provider)
    : mChassisType{provider.receiveParameter()}
{
}

uint8_t VcChassisTypeProvider::getChassisType() const { return mChassisType; }

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
