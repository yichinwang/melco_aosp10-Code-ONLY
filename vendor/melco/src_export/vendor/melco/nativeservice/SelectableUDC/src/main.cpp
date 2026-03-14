/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "JobInfo.h"
#include "Logger.h"
#include "libMelcoCommon.h"
#include <cstdlib>

namespace common = com::mitsubishielectric::ahu::common;
namespace selectableudc = com::mitsubishielectric::ahu::selectableudc;

int main(void)
{
    common::InitializeCommonLogMessages();
    selectableudc::LogInitialize();
    MLOGI(common::FunctionID::selectable_udc, selectableudc::LogId::Started);

    // Do the job
    selectableudc::JobInfo j;
    j.CheckUsbDevice();

    MLOGI(common::FunctionID::selectable_udc, selectableudc::LogId::Terminated);
    selectableudc::LogTerminate();
    common::TerminateCommonLogMessages();

    exit(EXIT_SUCCESS);
}
