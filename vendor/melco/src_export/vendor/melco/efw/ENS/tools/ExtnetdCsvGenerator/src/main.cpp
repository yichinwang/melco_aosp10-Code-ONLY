/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "extnetdlog.h"

#include <iostream>

using namespace com::mitsubishielectric::ahu::extnetservice;

int main()
{
    InitializeExtNetDLogMessages();
    DumpToCsvConfig(FunctionID::extnetd, std::cout);
    TerminateExtNetDLogMessages();
    return 0;
}
