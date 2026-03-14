/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VcpuEventBaseUnit.h"
#include "AutomaticModeControllerUnit/AutomaticModeConfig.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

VcpuEventBaseUnit::VcpuEventBaseUnit(CarlineType carLine,
                                     ITransmissionTypeChecker& transmissonTypeChecker)
{
    mSpeedChecker = AutomaticModeConfig::getSpeedChecker(carLine);
    mDelayShiftPosChecker =
        AutomaticModeConfig::getDelayAccordanceChecker(carLine, transmissonTypeChecker);
}
