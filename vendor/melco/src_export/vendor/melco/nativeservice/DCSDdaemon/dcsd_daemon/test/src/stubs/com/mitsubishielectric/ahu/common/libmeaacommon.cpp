/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "libmeaacommon.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace common {

namespace log_verifyer {
InitializationTerminationStateholder initTerminateState;
}
void InitializeCommonLogMessages() { log_verifyer::initTerminateState.initialized = true; };
void TerminateCommonLogMessages() { log_verifyer::initTerminateState.terminated = true; };

}  // namespace common
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
