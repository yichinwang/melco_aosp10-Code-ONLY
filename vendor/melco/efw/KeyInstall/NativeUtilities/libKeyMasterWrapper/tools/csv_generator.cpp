/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "KeyMasterWrapperLog.h"
#include <iostream>

using com::mitsubishielectric::ahu::libkeymasterwrapper::KeyMasterWrapperFunctionID;
using com::mitsubishielectric::ahu::libkeymasterwrapper::InitializeKeyMasterWrapperLogMessages;
using com::mitsubishielectric::ahu::libkeymasterwrapper::TerminateKeyMasterWrapperLogMessages;

int main()
{
    InitializeKeyMasterWrapperLogMessages();
    DumpToCsvConfig(KeyMasterWrapperFunctionID, std::cout);
    TerminateKeyMasterWrapperLogMessages();
    return 0;
}
