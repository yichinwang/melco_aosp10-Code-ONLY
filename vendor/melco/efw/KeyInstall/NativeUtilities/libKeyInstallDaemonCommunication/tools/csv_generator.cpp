/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <iostream>
#include "KeyInstallDaemonCommunicationLogDog.h"

using com::mitsubishielectric::ahu::libkeyinstalldaemoncommunication::GuardWrapperCon;

int main()
{
    GuardWrapperCon::getGuard().DumpConfig(std::cout);
    return 0;
}
