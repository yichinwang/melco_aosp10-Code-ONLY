/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CpuCommands.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

uint16_t convertCpuCommand(const common::CpuCommand& command)
{
    return static_cast<uint16_t>(command.first << 8 | command.second);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
