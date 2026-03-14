/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <ClientCreator.h>
#include <assert.h>
#include <stdio.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehiclepwrmgr {
namespace lib {

ICpuComClient* ClientCreator::CreateCpuComClient()
{
    printf("ClientCreator::CreateCpuComClient\n");
    assert(false);
    return nullptr;
}

INativeClient* ClientCreator::CreateNativeClient()
{
    printf("ClientCreator::CreateNativeClient\n");
    assert(false);
    return nullptr;
}

IVpsClient* ClientCreator::CreateVpsClient()
{
    printf("ClientCreator::CreateVpsClient\n");
    assert(false);
    return nullptr;
}

INativeClient* ClientCreator::CreateLogdogClient()
{
    printf("ClientCreator::CreateLogdogClient\n");
    return nullptr;
}

IBootDaemonClient* ClientCreator::CreateBootDaemonClient()
{
    printf("ClientCreator::CreateBootDaemonClient\n");
    assert(false);
    return nullptr;
}

}  // namespace lib
}  // namespace vehiclepwrmgr
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
