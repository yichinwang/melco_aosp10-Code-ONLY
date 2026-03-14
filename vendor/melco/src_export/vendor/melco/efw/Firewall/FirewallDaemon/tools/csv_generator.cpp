/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <iostream>
#include "FirewallDaemonLogDog.h"

int main()
{
    com::mitsubishielectric::ahu::firewall::GuardWrapper::getGuard().DumpConfig(std::cout);
    return 0;
}
