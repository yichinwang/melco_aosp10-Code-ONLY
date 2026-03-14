/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <iostream>
#include "KeysInstallerLogDog.h"

using com::mitsubishielectric::ahu::libkeysinstaller::GuardWrapperInst;

int main()
{
    GuardWrapperInst::getGuard().DumpConfig(std::cout);
    return 0;
}
