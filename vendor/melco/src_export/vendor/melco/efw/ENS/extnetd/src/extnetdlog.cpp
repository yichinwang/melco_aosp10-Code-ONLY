/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "extnetdlog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extnetservice {

void InitializeExtNetDLogMessages()
{
    common::InitializeFunctionID(FunctionID::extnetd, EXTNETD_LOG_MSG);
}

void TerminateExtNetDLogMessages() { common::TerminateFunctionID(FunctionID::extnetd); }

}  // namespace extnetservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
