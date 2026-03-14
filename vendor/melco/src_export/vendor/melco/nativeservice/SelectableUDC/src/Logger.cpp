/*
 * COPYRIGHT (C) 2019-2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Logger.h"
#include "libMelcoCommon.h"

using namespace com::mitsubishielectric::ahu::common;

void com::mitsubishielectric::ahu::selectableudc::LogInitialize()
{
    const common::LogMessageFormats messages = {
        {Started, "SelectableUDC successfully started\n"},
        {Terminated, "SelectableUDC successfully terminated\n"},
    };

    common::InitializeFunctionID(common::FunctionID::selectable_udc, messages);
}

void com::mitsubishielectric::ahu::selectableudc::LogTerminate()
{
    common::TerminateFunctionID(common::FunctionID::selectable_udc);
}
