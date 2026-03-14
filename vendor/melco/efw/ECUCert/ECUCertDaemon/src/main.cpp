/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ECUCert.h"
#include "ECUCertLog.h"
#include "libMelcoCommon.h"

using namespace com::mitsubishielectric::ahu::common;
using namespace com::mitsubishielectric::ahu::ecucert;

int main()
{
    InitializeCommonLogMessages();
    InitializeECUCertLogMessages();

    ECUCert instance;
    instance.start();

    TerminateECUCertLogMessages();
    TerminateCommonLogMessages();

    return 0;
}
