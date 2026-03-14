/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "fca_car_service_init_log.h"
#include "fca_car_service_log_constants.h"

#include "Log.h"

namespace com::mitsubishielectric::ahu::fcacarservice::FCSInitLog {

using namespace com::mitsubishielectric::ahu::common;

void InitializeFcaCarServiceInitLogMessages() {
    // clang-format off
    const LogMessageFormats logMessages {
        {FCSInitLog::LOG_ID_LOAD,
            "_OnLoad()"},
        {FCSInitLog::LOG_ID_CLASS_NOT_FOUND,
            "FcaCarService java class not found"},
        {FCSInitLog::LOG_ID_GET_ENV_FAILED,
            "get JNIEnv failed"},
        {FCSInitLog::LOG_ID_THREAD_ATTACH_FAILED,
            "attach thread failed"},
        {FCSInitLog::LOG_ID_CREATE_VEHICLE_INFO_CLIENT_FAILED,
            "create vehicle info client failed"},
        {FCSInitLog::LOG_ID_CREATE_VEHICLE_CONFIG_CLIENT_FAILED,
            "create vehicle config client failed"},
        {FCSInitLog::LOG_ID_GET_VEHICLE_MODEL_FAILED,
            "get VEHICLE_MODEL(car line) from config failed"},
        {FCSInitLog::LOG_ID_UNSUPPORTED_VEHICLE_MODEL,
            "unsupported VEHICLE_MODEL: %s",
            {DisplayTypeString(FCSLogConst::TAG_SIZE_16_CHARS, "VEHICLE_MODEL")}},
        {FCSInitLog::LOG_ID_CHOSEN_VEHICLE_MODEL,
            "Determined VEHICLE_MODEL: %s",
            {DisplayTypeString(FCSLogConst::TAG_SIZE_16_CHARS, "VEHICLE_MODEL")}},
        {FCSInitLog::LOG_ID_GET_CAN_ARCHI_FAILED,
            "Getting CAN_ARCHI failed"},
        {FCSInitLog::LOG_ID_CHOSEN_CAN_ARCHI,
            "Determined CAN-ARCHI index: %d",
            {DisplayTypeDecInt8("CAN_ARCHI index")}},
        {FCSInitLog::LOG_ID_UNSUPPORTED_CAN_ARCHI_BYTE,
            "Unsupported CAN_ARCHI byte: %d",
            {DisplayTypeDecUInt8("CAN_ARCHI byte")}},
        // The below log duplicates one from FCSLog. It is intentional and for JNI onLoad.
        {FCSInitLog::LOG_ID_INVALID_CONFIG,
            "The configuration is invalid (check CAN archi/Veh model)"},
        {FCSInitLog::LOG_ID_GET_CONSUMPTION_AND_DISTANCE_UNITS,
            "get units: Consumption %d, Distance %d",
            {DisplayTypeDecInt32("Consumption"), DisplayTypeDecInt32("Distance")}},
        {FCSInitLog::LOG_ID_SUBSCRIBE_FAILED,
            "subscribe on load failed: signal %s",
            {DisplayTypeString(FCSLogConst::TAG_SIZE_16_CHARS, "signal name")}},
        {FCSInitLog::LOG_ID_LOAD_OK,
            "_OnLoad() ok"},
        {FCSInitLog::LOG_ID_UNLOAD,
            "_OnUnload()"},
        {FCSInitLog::LOG_ID_CAN_SIGNAL_UNAVAILABLE,
            "No signal available for %d",
            {DisplayTypeDecInt32("lid")}},
        {FCSInitLog::LOG_ID_CAN_SIGNAL_NOT_SUBSCRIBED,
            "Signal is not subscribed for %d",
            {DisplayTypeDecInt32("lid")}},
    };
    // clang-format on

    InitializeFunctionID(FunctionID::fca_car_service_jni_init, logMessages);
}

void TerminateFcaCarServiceInitLogMessages() {
    TerminateFunctionID(FunctionID::fca_car_service_jni_init);
}

}
