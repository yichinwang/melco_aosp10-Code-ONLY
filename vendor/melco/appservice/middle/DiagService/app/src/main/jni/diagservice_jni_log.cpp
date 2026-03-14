/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "diagservice_jni_log.h"

void InitializeDiagServiceJNILogMessages()
{
    using com::mitsubishielectric::ahu::common::LogMessageFormats;

    const LogMessageFormats diagServiceJNILogMessages = {
        {diagservice_JNI_OnLoad_JNI_version_missmatch_error,
         "JNI: DiagService: OnLoad JNI version missmatch error\n"},
        {diagservice_JNI_register_diag_service_jni,
         "JNI: DiagService: In register_diag_service_jni function\n"},
        {diagservice_JNI_OnLoad,
         "JNI: DiagService: In OnLoad function\n"},
        {diagservice_JNI_initNative,
         "JNI: DiagService: In initNative function\n"},
        {diagservice_JNI_cleanupNative,
         "JNI: DiagService: In cleanupNative function\n"},
        {diagservice_JNI_sendMessage,
         "JNI: DiagService: In sendMessage function\n"},
        {diagservice_JNI_OnLoad_vehicle_power_service_jni_registration_failure,
         "JNI: DiagService: Native methods registration FAILED!\n"},
        {diagservice_JNI_CommandIsNull,
         "JNI: DiagService: CommandIsNull\n"},
        {diagservice_JNI_CommandIsNotNull,
         "JNI: DiagService: CommandIsNotNull: %s\n"},
        {diagservice_JNI_WriteIsOK,
         "JNI: DiagService: Write operation successful\n"},
        {diagservice_JNI_WriteIsFail,
         "JNI: DiagService: Write operation failed\n"},
        {diagservice_JNI_SocketIsUnreachable,
         "JNI: DiagService: Socket is unreachable\n"},
        {diagservice_JNI_SocketIsConnected,
         "JNI: DiagService: Socket is connected\n"},
        {diagservice_JNI_ServerResponse_OK,
         "JNI: DiagService: DiagDaemon response: OK\n"},
        {diagservice_JNI_ServerResponse_FAIL,
            "JNI: DiagService: DiagDaemon response: FAIL\n"},
        {diagservice_JNI_ServerResponse_ERROR,
            "JNI: DiagService: DiagDaemon response: ERROR\n"},
        {diagservice_JNI_getCurrentFileName,
         "JNI: DiagService: In getCurrentFileName function\n"},
        {diagservice_JNI_ServerResponse_FUSES_NOT_BLOWN,
            "JNI: DiagService: DiagDaemon response: Fuses not blown\n"},
        {diagservice_JNI_ServerResponse_PRODUCT,
            "JNI: DiagService: DiagDaemon response: Hash of product cert is blown\n"},
        {diagservice_JNI_ServerResponse_DEVELOPMENT,
            "JNI: DiagService: DiagDaemon response: Hash of devel cert is blown\n"},
    };

    using com::mitsubishielectric::ahu::common::InitializeFunctionID;
    InitializeFunctionID(LogFuncId::DIAG_SRV, diagServiceJNILogMessages);
}

void TerminateDiagServiceJNILogMessages()
{
    using com::mitsubishielectric::ahu::common::TerminateFunctionID;
    TerminateFunctionID(LogFuncId::DIAG_SRV);
}
