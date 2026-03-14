/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DAuthDaemonLog.h"
#include <string>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dauth {

using com::mitsubishielectric::ahu::common::DisplayTypeDecInt32;
using com::mitsubishielectric::ahu::common::DisplayTypeDecUInt64;
using com::mitsubishielectric::ahu::common::DisplayTypeDecUInt32;
using com::mitsubishielectric::ahu::common::DisplayTypeDecUInt16;
using com::mitsubishielectric::ahu::common::DisplayTypeHexUInt32;
using com::mitsubishielectric::ahu::common::DisplayTypeFloat;
using com::mitsubishielectric::ahu::common::DisplayTypeString;


void InitializeDAuthDaemonLogMessages() {

    const common::LogMessageFormats dAuthLogMessages = {
        {LogId::X509AllocationFailed,            "X509 cert allocation failed"},
        {LogId::BioAllocationFailed,             "BIO_new_mem_buf failed"},
        {LogId::CertVerificationSucceeded,       "Certificate verification succeeded"},
        {LogId::CertVerificationFailed,          "Certificate verification failed"},
        {LogId::SignVerificationSucceeded,       "Signature verification succeeded"},
        {LogId::SignVerificationFailed,          "Signature verification failed"},
        {LogId::ClientAccepted,                  "Client %s accepted", {DisplayTypeString(50, "name")}},
        {LogId::ClientNotAccepted,               "Client %s NOT accepted", {DisplayTypeString(50, "name")}},
        {LogId::SamTypeNotFound,                 "SAMType not found in map"},
        {LogId::ClientOverwrite,                 "Client %s (%d) overwritten with %d", {DisplayTypeString(CLIENT_NAME_LEN, "ClientName"), DisplayTypeDecUInt32("oldDesc"), DisplayTypeDecUInt32("newDesc")}},
        {LogId::ClientsAmount,                   "Clients amount: %u", {DisplayTypeDecUInt32("n")}},
        {LogId::MessageSent,                     "%s (%d) notified with %s, seqId: %u", {DisplayTypeString(CLIENT_NAME_LEN, "ClientName"), DisplayTypeDecInt32("value"), DisplayTypeString(3, "Message"), DisplayTypeDecUInt32("seqId")}},
        {LogId::AuthDataRemovedFromMemory,       "AuthData was removed from notifier"},
        {LogId::SeqIdIncrement,                  "seqId incremented: %u", {DisplayTypeDecUInt32("seqId")}},
        {LogId::MaxSeqId,                        "seqId is max possible: %u", {DisplayTypeDecUInt32("seqId")}},
        {LogId::SeqIdConvertionFail,             "seqId: string convertion to int failed"},
        {LogId::SeqIdLoadFail,                   "seqId: can't load, IOErrorCode: %d", {DisplayTypeDecInt32("errno")}},
        {LogId::SeqIdLoadSuccess,                "seqId loaded: %u", {DisplayTypeDecUInt32("seqId")}},
        {LogId::SeqIdStoreFail,                  "seqId: can't store, IOErrorCode: %d", {DisplayTypeDecInt32("errno")}},
        {LogId::SendFailed,                      "Send failed. Sent: %d, actual len: %u, errno: %d", {DisplayTypeDecInt32("sent"), DisplayTypeDecInt32("actual"), DisplayTypeDecInt32("errno")}},
        {LogId::AuthDataCreated,                 "AuthData successfully created"},
        {LogId::AuthDataNotCreated,              "AuthData NOT created"},
        {LogId::TimestampCheckFailed,            "Timestamp %zu is not valid (current is %zu)", {DisplayTypeDecUInt64("newTs"), DisplayTypeDecUInt64("oldTs")}},
        {LogId::TimeStampStoreFail,              "timeStamp: can't store, IOErrorCode: %d", {DisplayTypeDecInt32("errno")}},
        {LogId::TimeStampLoadFail,               "timeStamp: can't load, IOErrorCode: %d", {DisplayTypeDecInt32("errno")}},
        {LogId::TimeStampLoaded,                 "timeStamp loaded: %zu", {DisplayTypeDecUInt64("ts")}},
        {LogId::InvalidSerialNumber,             "Serial number doesn't match with AuthData"},
        {LogId::InvalidSamType,                  "Invalid SAMType"},
        {LogId::GotAuthData,                     "Got AuthData from %s. cfg: \"%s\", crt: \"%s\", sig: \"%s\"", {DisplayTypeString(FILE_NAME_LEN, "path"), DisplayTypeString(FILE_NAME_LEN, "cfg"),
                                                                                                                    DisplayTypeString(FILE_NAME_LEN, "crt"), DisplayTypeString(FILE_NAME_LEN, "sig")}},
        {LogId::OldAuthDataRemove,               "Old AuthData removed from storage"},
        {LogId::DumpAuthData,                    "AuthData dumped to storage"},
        {LogId::ValidityCounterExpired,          "Expired validity counter: %u (%u are accepted)", {DisplayTypeDecUInt16("n"), DisplayTypeDecUInt16("validityCounter")}},
        {LogId::UpdateInvalidTimestamp,          "Update with invalid timestamp called"},
        {LogId::ExpiredAuthDataRemove,           "Expired AuthData removed from storage"},
        {LogId::ValidityCounterConvertionFail,   "validityCounter: string convertion to int failed"},
        {LogId::ValidityCounterLoadFail,         "validityCounter: can't load, IOErrorCode: %d", {DisplayTypeDecInt32("errno")}},
        {LogId::ValidityCounterLoaded,           "validityCounter loaded: %u", {DisplayTypeDecUInt16("seqId")}},
        {LogId::ValidityCounterStoreSuccess,     "validityCounter stored: %u", {DisplayTypeDecUInt16("errno")}},
        {LogId::ValidityCounterStoreFail,        "validityCounter: can't store, IOErrorCode: %d", {DisplayTypeDecInt32("errno")}},
        {LogId::FilesMgrFileFound,               "AuthDataFilesMgr. file found: %s", {DisplayTypeString(255, "fname")}},
        {LogId::FilesMgrFileFoundNotRelevant,    "AuthDataFilesMgr. file found: %s (not relevant)", {DisplayTypeString(255, "fname")}},
        {LogId::FilesMgrSelectedFile,            "AuthDataFilesMgr. selected %s file: %s", {DisplayTypeString(FILE_EXT_LEN, "ext"), DisplayTypeString(FILE_NAME_LEN, "fname")}},
        {LogId::FilesMgrNoFilesCorrectId,        "AuthDataFilesMgr. no AuthData with correct id: %s", {DisplayTypeString(255, "id")}},
        {LogId::JSONFileParseFailed,             "Cannot parse json file"},
        {LogId::JSONLine,                        "JSON: %s", {DisplayTypeString(255, "ts")}},
        {LogId::ClientConnected,                 "Client %s connected, descriptor: %d", {DisplayTypeString(CLIENT_NAME_LEN, "ClientName"), DisplayTypeDecInt32("value")}},
        {LogId::ClientDisconnected,              "Client %s disconnected, descriptor: %d", {DisplayTypeString(CLIENT_NAME_LEN, "ClientName"), DisplayTypeDecInt32("value")}},
        {LogId::GetPeerConFailed,                "Failed to get peer context"},
        {LogId::SocketOpened,                    "Socket opened"},
        {LogId::SocketClosed,                    "Socket closed"},
        {LogId::VpdStubThreadCreated,            "VPDNativeClientStub thread started"},
        {LogId::VpdStubThreadJoined,             "VPDNativeClientStub thread joined"},
        {LogId::VpdConfigRead,                   "VPD config read: %s", {DisplayTypeString(255, "json")}},
        {LogId::VpdConfigArray,                  "VPD config. Array of %u items", {DisplayTypeDecUInt32("n")}},
        {LogId::VpdConfigItem,                   "VPD config. Item %d. Pause: %f, event: %s", {DisplayTypeDecInt32("n"), DisplayTypeFloat("pause"), {DisplayTypeString(50, "cmd")}}},
        {LogId::VpdConfigUnknownCmd,             "VPD config. Unknown command: %s", {DisplayTypeString(50, "cmd")}},
        {LogId::VpdConfigCallback,               "VPD config. Calling back with %s", {DisplayTypeString(25, "cmd")}},
        {LogId::VpdConfigCmdError,               "VPD config error. Format the command format: {\"pause\": 1.0, \"event\": \"APP_START_COLDBOOT\"}"},
        {LogId::VpdConfigError,                  "VPD config error. Follow the config format: [ {...}, {...}, ... ]"},
        {LogId::VpdConfigParseError,             "VPD config. Json::Reader::parse failed"},
        {LogId::VpdConfigDefaultCallback,        "VPD config wasn't read. Calling back with default APP_START_COLDBOOT"},
        {LogId::VPDOnEvent,                      "System state changed: %s", {DisplayTypeString(50, "State")}},
        {LogId::SubscribedToVPDEvents,           "Successfully subscribed to VPD events"},
        {LogId::ValidityCounterError,            "Validity counter shall be uint16: %s", {DisplayTypeString(255, "vc")}},
        {LogId::TimeStampError,                  "Timestamp shall be uint64: %s", {DisplayTypeString(255, "ts")}},
        {LogId::SamType,                         "SAMType: %s", {DisplayTypeString(50, "type")}},
        {LogId::ErrorReadingContentOf,           "Error while reading content of: %s", {DisplayTypeString(255, "FileName")}},
        {LogId::CannotAccessToFile,              "Cannot access to file: %s", {DisplayTypeString(255, "FileName")}},
        {LogId::FileReadIsToBig,                 "File %s is too big Max len: %d", {DisplayTypeString(255, "FileName"), DisplayTypeDecInt32("value")}},
        {LogId::FileOpenFailed,                  "File: '%s' open failed", {DisplayTypeString(255, "FileName")}},
        {LogId::BytesWrittenNotEqualToSize,      "Bytes written is not equal to file size"},
        {LogId::UnlinkError,                     "File %s unlink failed", {DisplayTypeString(255, "FileName")}},
        {LogId::PutFileContentError,             "File %s wasn't created", {DisplayTypeString(255, "FileName")}},
        {LogId::DirectoryOpenFailed,             "Can't open directory: %s", {DisplayTypeString(255, "directory")}},
        {LogId::InotifyInitFailed,               "inotify_init() failed"},
        {LogId::InotifyAndWatchFailed,           "inotify_add_watch() failed"},
        {LogId::PollThreadStarted,               "Poll thread started (%d)", {DisplayTypeDecInt32("thread_id")}},
        {LogId::PollOperationFailed,             "poll() operation failed"},
        {LogId::MediaMounted,                    "Mounted media: %s", {DisplayTypeString(255, "media")}},
        {LogId::GetDeviceIDFailed,               "Cannot retrieve the Device Unique ID!"},
        {LogId::GotDeviceID,                     "Running on device: %s", {DisplayTypeString(255, "id")}},
        {LogId::SigFilenameConstructFailed,      "Failed to construct signature filename. Manifest filename is %s", {DisplayTypeString(255, "man")}},
        {LogId::CertFilenameInvalid,             "Certificate filename mismatch. Filename: %s, in json: %s", {DisplayTypeString(FILE_NAME_LEN, "name"), DisplayTypeString(FILE_NAME_LEN, "json")}},
        {LogId::SigFilenameInvalid,              "Signature filename mismatch. Filename: %s, in json: %s", {DisplayTypeString(FILE_NAME_LEN, "name"), DisplayTypeString(FILE_NAME_LEN, "json")}},
    };

    InitializeFunctionID(LogFuncId::DAUTH, dAuthLogMessages);
}

void TerminateDAuthDaemonLogMessages() {
    using ::com::mitsubishielectric::ahu::common::TerminateFunctionID;
    TerminateFunctionID(LogFuncId::DAUTH);
}

} /* namespace dauth */
} /* namespace ahu */
} /* namespace mitsubishielectric */
} /* namespace com */
