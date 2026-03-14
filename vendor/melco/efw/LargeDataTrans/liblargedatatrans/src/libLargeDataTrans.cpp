/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "libLargeDataTrans.h"
#include "Log.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace largedatatrans {

using common::DisplayTypeDecInt32;
using common::DisplayTypeString;

void InitializeLibLargeDataTransLogMessages()
{
    // LCOV_EXCL_START - exclude compiler specific generated stuff
    const common::LogMessageFormats logMessages = {
        {LogID::SocketConnectSuccess, "[Socket] connect succeeded\n"},
        {LogID::SocketConnectFailure,
         "[Socket] connect failed: errno = %d\n",
         {DisplayTypeDecInt32("errno")}},
        // {LogID::debug_msg, "LDT: DEBUG: %s", {DisplayTypeString{124, "msg"}}},
    };
    // LCOV_EXCL_STOP
    common::InitializeFunctionID(common::FunctionID::largedatatrans_lib, logMessages);
}

void TerminateLibLargeDataTransLogMessages()
{
    common::TerminateFunctionID(common::FunctionID::largedatatrans_lib);
}

}  // namespace largedatatrans
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
