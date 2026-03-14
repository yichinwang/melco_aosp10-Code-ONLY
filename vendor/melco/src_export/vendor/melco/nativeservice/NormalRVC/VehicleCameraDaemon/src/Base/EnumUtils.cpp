/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include "CpuComInteraction/EIgnition.h"
#include "CpuComInteraction/EIgnitionSR22.h"
#include "CpuComInteraction/EInteractionIgnition.h"
#include "CpuComInteraction/ESWDLIgnition.h"
#include "CpuComInteraction/ESWDLInteraction.h"
#include <cstring>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

const char* toString(EInteractionIgnition value, bool withoutEnumName)
{
    const char* res = nullptr;

    switch (value) {
    case EInteractionIgnition::INITIALIZATION:
        res = "EInteractionIgnition::INITIALIZATION";
        break;
    case EInteractionIgnition::OFF:
        res = "EInteractionIgnition::OFF";
        break;
    case EInteractionIgnition::ON:
        res = "EInteractionIgnition::ON";
        break;
    case EInteractionIgnition::PRE_START:
        res = "EInteractionIgnition::PRE_START";
        break;
    case EInteractionIgnition::START:
        res = "EInteractionIgnition::START";
        break;
    case EInteractionIgnition::CRANKING:
        res = "EInteractionIgnition::CRANKING";
        break;
    case EInteractionIgnition::ON_ENGINE_ON:
        res = "EInteractionIgnition::ON_ENGINE_ON";
        break;
    case EInteractionIgnition::PRE_OFF:
        res = "EInteractionIgnition::PRE_OFF";
        break;
    case EInteractionIgnition::SNA:
        res = "EInteractionIgnition::SNA";
        break;
    default:
        res = "EInteractionIgnition::UNKNOWN_VALUE";
        break;
    }

    if (withoutEnumName) {
        res += strlen("EInteractionIgnition::");
    }
    return res;
}

const char* toString(ESWDLInteraction value, bool withoutEnumName)
{
    const char* res = nullptr;

    switch (value) {
    case ESWDLInteraction::Initialization:
        res = "ESWDLInteraction::Initialization";
        break;
    case ESWDLInteraction::Ignition_Off_WithoutKey:
        res = "ESWDLInteraction::Ignition_Off_WithoutKey";
        break;
    case ESWDLInteraction::Ignition_Off:
        res = "ESWDLInteraction::Ignition_Off";
        break;
    case ESWDLInteraction::Ignition_Acc:
        res = "ESWDLInteraction::Ignition_Acc";
        break;
    case ESWDLInteraction::Ignition_On:
        res = "ESWDLInteraction::Ignition_On";
        break;
    case ESWDLInteraction::Ignition_Pre_Start:
        res = "ESWDLInteraction::Ignition_Pre_Start";
        break;
    case ESWDLInteraction::Ignition_Start:
        res = "ESWDLInteraction::Ignition_Start";
        break;
    case ESWDLInteraction::Ignition_Cranking:
        res = "ESWDLInteraction::Ignition_Cranking";
        break;
    case ESWDLInteraction::Ignition_On_EngOn:
        res = "ESWDLInteraction::Ignition_On_EngOn";
        break;
    case ESWDLInteraction::Ignition_Pre_Acc:
        res = "ESWDLInteraction::Ignition_Pre_Acc";
        break;
    case ESWDLInteraction::Ignition_Pre_Off:
        res = "ESWDLInteraction::Ignition_Pre_Off";
        break;
    case ESWDLInteraction::Automatic_Cranking:
        res = "ESWDLInteraction::Automatic_Cranking";
        break;
    case ESWDLInteraction::Automatic_Stop:
        res = "ESWDLInteraction::Automatic_Stop";
        break;
    case ESWDLInteraction::Key_Authenticated:
        res = "ESWDLInteraction::Key_Authenticated";
        break;
    case ESWDLInteraction::Not_Used:
        res = "ESWDLInteraction::Not_Used";
        break;
    case ESWDLInteraction::SNA:
        res = "ESWDLInteraction::SNA";
        break;
    default:
        res = "ESWDLInteraction::UNKNOWN_VALUE";
        break;
    }

    if (withoutEnumName) {
        res += strlen("ESWDLInteraction::");
    }
    return res;
}

const char* toString(ESWDLIgnition value, bool withoutEnumName)
{
    const char* res = nullptr;

    switch (value) {
    case ESWDLIgnition::Initialization:
        res = "ESWDLIgnition::Initialization";
        break;
    case ESWDLIgnition::IGN_LK:
        res = "ESWDLIgnition::IGN_LK";
        break;
    case ESWDLIgnition::ACC:
        res = "ESWDLIgnition::ACC";
        break;
    case ESWDLIgnition::RUN:
        res = "ESWDLIgnition::RUN";
        break;
    case ESWDLIgnition::START:
        res = "ESWDLIgnition::START";
        break;
    case ESWDLIgnition::SNA:
        res = "ESWDLIgnition::SNA";
        break;
    default:
        res = "ESWDLIgnition::UNKNOWN_VALUE";
        break;
    }

    if (withoutEnumName) {
        res += strlen("ESWDLIgnition::");
    }
    return res;
}

const char* toString(EIgnition value, bool withoutEnumName)
{
    const char* res = nullptr;

    switch (value) {
    case EIgnition::INITIALIZATION:
        res = "EIgnition::INITIALIZATION";
        break;
    case EIgnition::IGN_LK:
        res = "EIgnition::IGN_LK";
        break;
    case EIgnition::ACC:
        res = "EIgnition::ACC";
        break;
    case EIgnition::RUN:
        res = "EIgnition::RUN";
        break;
    case EIgnition::START:
        res = "EIgnition::START";
        break;
    case EIgnition::SNA:
        res = "EIgnition::SNA";
        break;
    default:
        res = "EIgnition::UNKNOWN_VALUE";
        break;
    }

    if (withoutEnumName) {
        res += strlen("EIgnition::");
    }
    return res;
}

const char* toString(EIgnitionSR22 value, bool withoutEnumName)
{
    const char* res = nullptr;

    switch (value) {
    case EIgnitionSR22::IGN_LK:
        res = "EIgnitionSR22::IGN_LK";
        break;
    case EIgnitionSR22::OFF_ACC:
        res = "EIgnitionSR22::OFF_ACC";
        break;
    case EIgnitionSR22::RUN:
        res = "EIgnitionSR22::RUN";
        break;
    case EIgnitionSR22::START:
        res = "EIgnitionSR22::START";
        break;
    case EIgnitionSR22::SNA:
        res = "EIgnitionSR22::SNA";
        break;
    default:
        res = "EIgnitionSR22::UNKNOWN_VALUE";
        break;
    }

    if (withoutEnumName) {
        res += strlen("EIgnitionSR22::");
    }
    return res;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
