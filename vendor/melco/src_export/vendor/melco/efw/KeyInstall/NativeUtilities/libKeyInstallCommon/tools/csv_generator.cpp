/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <iostream>
#include "KeyInstallCommonLogDog.h"

using com::mitsubishielectric::ahu::libkeyinstallcommon::GuardWrapperCommon;

int main()
{
    GuardWrapperCommon::getGuard().DumpConfig(std::cout);
    return 0;
}
