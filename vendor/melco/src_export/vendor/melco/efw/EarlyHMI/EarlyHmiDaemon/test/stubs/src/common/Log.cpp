/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Log.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace common {

void InitializeFunctionID(FunctionID functionID, const LogMessageFormats& descriptions)
{
    (void)functionID;
    (void)descriptions;
}
void TerminateFunctionID(FunctionID functionID) { (void)functionID; }

}  // namespace common
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
