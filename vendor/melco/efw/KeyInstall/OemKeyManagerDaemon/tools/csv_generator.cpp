/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <iostream>
#include "OemKeyManagerLogDog.h"

using com::mitsubishielectric::ahu::oemkeymanager::GuardWrapper;

int main()
{
    GuardWrapper::getGuard().DumpConfig(std::cout);
    return 0;
}
