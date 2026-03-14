/**
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ECUCertConnectorLog.h"
#include "libMelcoCommon.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace libecucertconnector {

using common::MLOGD;
using common::MLOGW;

void InitializeECUCertLibLogMessages() {
    using namespace com::mitsubishielectric::ahu::common;

    const LogMessageFormats ECUCertLibLogMessages = {
        {LogId::ConnectionEstablished,         "Connection with EcuKeyManagerDaemon was established success"},
        {LogId::ConnectionNotEstablished,      "Connection with EcuKeyManagerDaemon was not established"},
        {LogId::InvalidSocket,                 "Invalid socket"},
        {LogId::ReqNotSent,                    "Req: %s was not sent", {DisplayTypeString(50, "msg")}},
        {LogId::ReplyNotReceived,              "Reply: %s was not received", {DisplayTypeString(50, "msg")}},
        {LogId::RequestToDaemonNotSent,        "Request to EcuKeymanagerDaemon was not sent"},
        {LogId::OperationResultNotReceived,    "Operation result was not received"},
        {LogId::CSRNotReceived,                "CSR was not received"},
        {LogId::UnknownReply,                  "Unknown reply type"},
        {LogId::WrongReply,                    "Wrong reply type"},
        {LogId::WrongPackageSize,              "Wrong package size"},
    };

    InitializeCommonLogMessages();
    InitializeFunctionID(LogFuncId::ECUCERT_LIB, ECUCertLibLogMessages);
}

void TerminateECUCertLibLogMessages() {
    using namespace com::mitsubishielectric::ahu::common;

    TerminateFunctionID(LogFuncId::ECUCERT_LIB);
    TerminateCommonLogMessages();
}

} // namespace libecucertconnector
} // namespace ahu
} // namespace mitsubishielectric
} // namespace com
