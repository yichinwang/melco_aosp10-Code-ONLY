/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ExternalInputKeyDaemonLog.h"
#include "Log.h"

#include <iostream>

int main()
{
    using com::mitsubishielectric::ahu::extinpkey::impl::InitializeExternalInputKeyLogMessages;
    InitializeExternalInputKeyLogMessages();

    using ::com::mitsubishielectric::ahu::common::DumpToCsvConfig;
    using ::com::mitsubishielectric::ahu::extinpkey::impl::EIKD;
    DumpToCsvConfig(EIKD, std::cout);

    using com::mitsubishielectric::ahu::extinpkey::impl::TerminateExternalInputKeyLogMessages;
    TerminateExternalInputKeyLogMessages();

    return 0;
}
