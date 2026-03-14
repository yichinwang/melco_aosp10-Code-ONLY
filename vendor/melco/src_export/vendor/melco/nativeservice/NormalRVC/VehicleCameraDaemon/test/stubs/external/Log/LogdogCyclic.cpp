/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LogdogCyclic.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdoglib {

LogdogCyclic& LogdogCyclic::getInstance(const int functionId)
{
    static LogdogCyclic instance(functionId);
    return instance;
}
}  // namespace logdoglib
}  // namespace ahu
}  // namespace mitsubishielectric