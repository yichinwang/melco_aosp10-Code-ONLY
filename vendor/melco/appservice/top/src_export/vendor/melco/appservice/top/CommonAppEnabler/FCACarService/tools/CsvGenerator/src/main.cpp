/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "logs/fca_car_service_init_log.h"

#include "Log.h"

#include <iostream>

using namespace com::mitsubishielectric::ahu::fcacarservice;
using com::mitsubishielectric::ahu::common::FunctionID;

int main()
{
    FCSInitLog::InitializeFcaCarServiceInitLogMessages();
    DumpToCsvConfig(FunctionID::fca_car_service_jni_init, std::cout);
    FCSInitLog::TerminateFcaCarServiceInitLogMessages();
    return 0;
}
