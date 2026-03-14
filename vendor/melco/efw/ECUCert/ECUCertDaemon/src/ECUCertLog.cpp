/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ECUCertLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace ecucert {

using namespace com::mitsubishielectric::ahu::common;

void InitializeECUCertLogMessages()
{
    const LogMessageFormats ECUCertLogMessages =
    {
        {LogID::Start, "start"},
        {LogID::Stop, "stop"},
        {LogID::OnClientConnected, "onClientConnected"},
        {LogID::OnClientDisconnected, "onClientDisconnected"},
        {LogID::Received, "Received %s", {DisplayTypeString{150, "param1"}}},
        {LogID::DefaultCase, "default"},
        {LogID::SocketWriteError, "Msg was not written to socket"},
        {LogID::EmptyFileName, "File name is empty"},
        {LogID::IfError, "Input file was not open or does not exist, result: %s", {DisplayTypeString{150, "param1"}}},
        {LogID::OfError, "Output file was not open or does not exist, result: %s", {DisplayTypeString{150, "param1"}}},
        {LogID::RWError, "read/write, error: %s", {DisplayTypeString{150, "param1"}}},
        {LogID::CopyKey, "copyKey: %d, %d, %s", {DisplayTypeDecInt32{"param1"},
            DisplayTypeDecInt32{"param2"}, DisplayTypeString{150, "param3"}}},
        {LogID::StoreKey, "storeKey: %d, %s", {DisplayTypeDecInt32{"param1"},
            DisplayTypeString{150, "param2"}}},
        {LogID::CopyKey, "CopyKey: %d, %s", {DisplayTypeDecInt32{"param1"},
            DisplayTypeString{150, "param2"}}},
        {LogID::RestoreKey, "restoreKey: %d, %s", {DisplayTypeDecInt32{"param1"},
            DisplayTypeString{150, "param2"}}},
        {LogID::RmError, "File was not deleted or does not exist, result: %s", {DisplayTypeString{150, "param1"}}},
        {LogID::RemoveKey, "removeKey: %d, %s", {DisplayTypeDecInt32{"param1"},
                                                 DisplayTypeString{150, "param2"}}},
        {LogID::FileName, "FileName: %s", {DisplayTypeString{150, "param2"}}},
        {LogID::RemoveBackupKey, "Remove backup keystore"},
        {LogID::CopyKeyRes, "copyKey operation result: %d", {DisplayTypeBool{"param1"}}},
        {LogID::StoreKeyRes, "storeKey operation result: %d", {DisplayTypeBool{"param1"}}},
        {LogID::RestoreKeyRes, "restoreKey operation result: %d", {DisplayTypeBool{"param1"}}},
        {LogID::RemoveKeyRes, "removeKey operation finished successfully" },
    };
    InitializeFunctionID(ecucert_daemon, ECUCertLogMessages);
}

void TerminateECUCertLogMessages()
{
    TerminateFunctionID(ecucert_daemon);
}

} // ecucert
} // ahu
} // mitsubishielectric
} // com
