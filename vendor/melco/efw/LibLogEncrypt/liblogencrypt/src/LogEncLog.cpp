/**
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 *
 * @file LogEncLog.cpp
 */
#include "LogEncLog.h"

using namespace com::mitsubishielectric::ahu::common;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace logenc {

void InitializeLogEncLogMessages()
{
    const LogMessageFormats LogEncLogMessages =
    {
        {LogID::EncryptAes,                "EncryptAes failed."},
        {LogID::WriteFileOutput,           "WriteFile Output failed."},
        {LogID::EncryptRsa,                "EncryptRsa failed."},
        {LogID::WriteFileKey,              "WriteFile Key failed."},
        {LogID::EncStart,                  "Encrypting..."},
        {LogID::EncFinish,                 "Encrypted."},
        {LogID::EncFailed,                 "Failed to encrypt."},
        {LogID::FailedToUseKeys,           "Failed to use available installed and factory keys."},
        {LogID::Info_UsedFactoryKey,       "Encrypting with factory key."},
        {LogID::Info_UsedKeyInstallKey,    "Encrypting with installed key."},
        {LogID::Info_KeyIsNotInstalled,    "Key is not installed."},
        {LogID::RandKeyFailed,             "RAND_bytes failed for key."},
        {LogID::RandIVFailed,              "RAND_bytes failed for init vector."},
        {LogID::FileOpenFailed,            "Could not open file: %s",
            {DisplayTypeString{150, "param1"}}},
        {LogID::InitFailed,                "init failed."},
        {LogID::EncryptFailed,             "update failed."},
        {LogID::FinalFailed,               "final failed."},
        {LogID::DecryptFailed,             "Decrypt failed."},
        {LogID::DecryptRsa,                "DecryptRsa failed."},
        {LogID::ReadFileKey,               "ReadFile Key failed."},
    };

    InitializeFunctionID(FunctionID::sec_log_enc, LogEncLogMessages);
}
void TerminateLogEncLogMessages()
{
    TerminateFunctionID(FunctionID::sec_log_enc);
}

} /* logenc */
} /* ahu */
} /* mitsubishielectric */
} /* com */
