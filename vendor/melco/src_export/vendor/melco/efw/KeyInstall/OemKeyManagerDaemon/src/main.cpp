/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <unistd.h>

#include "OemKeyManager.h"
#ifndef KI_DISABLE_LOGDOG
#include "OemKeyManagerLogDog.h"
#endif

using com::mitsubishielectric::ahu::oemkeymanager::GuardWrapper;

int main()
{
    LOGD(GuardWrapper::getGuard().getLogger(), "OemKeyManager: Started");
    com::mitsubishielectric::ahu::oemkeymanager::OemKeyManager inst;
    inst.start();
    LOGD(GuardWrapper::getGuard().getLogger(), "OemKeyManager: Stopped");
    exit(EXIT_SUCCESS);
}
