/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "libExternalInputKey.h"
#include "libExternalInputKeyInternal.h"

#include <iostream>

int main()
{
    using com::mitsubishielectric::ahu::extinpkey::InitializeLibExternalInputKeyLogMessages;
    InitializeLibExternalInputKeyLogMessages();

    using ::com::mitsubishielectric::ahu::common::DumpToCsvConfig;
    using ::com::mitsubishielectric::ahu::extinpkey::EIKL;
    DumpToCsvConfig(EIKL, std::cout);

    using com::mitsubishielectric::ahu::extinpkey::TerminateLibExternalInputKeyLogMessages;
    TerminateLibExternalInputKeyLogMessages();

    return 0;
}
