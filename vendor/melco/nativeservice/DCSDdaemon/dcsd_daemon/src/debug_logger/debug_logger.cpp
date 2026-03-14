/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "debug_logger.h"
#include "Log.h"
#include "libMelcoCommon.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsd_daemon {
namespace log {

void initializeCommonLogdog()
{
    using namespace common;
    InitializeCommonLogMessages();
    const LogMessageFormats logMessages = {
        // clang-format off
        {DcsdDaemonDied,
         "DcsdDaemon stopped"},

        {DcsdDaemonStarted,
         "DcsdDaemon successfully started"},

        {DcsdDaemonWasForcedToDie,
         "DcsdDaemon -> '%s'",
         {DisplayTypeString{128, "errorMsg"}}},

        {ExtCtrlHandlerKnobThinoutThreadDeatched,
         "Thread checkUnsendedKnobs started"},

        {ExtCtrlHandlerKnobThinoutThreadStop,
         "Thread checkUnsendedKnobs stopped"},

        {ExtCtrlHandlerKnobThinoutNotifyListeners,
         "DcsdKnobThinout.notifyListeners(value='%d' direction='%d')",
         {DisplayTypeDecInt8{"value"}, DisplayTypeDecInt8{"direction"}}},

        {VcpuInformerNotifyFail,
         "CpuCommand ['%d' '%d'] was not sent VCpu does not respond",
         {DisplayTypeDecUInt8{"command"}, DisplayTypeDecUInt8{"subcommand"}}},

        {VcpuInformerCheckCmdIdInvalid,
         "CpuCommand id = '%d'. Expected '%d'.",
         {DisplayTypeDecUInt8{"actual"}, DisplayTypeDecUInt8{"expected"}}},

        {VcpuInformerCheckVcpuStateUnexpected,
         "VCpu state '%d'. Expected '%d'",
         {DisplayTypeDecUInt8{"actual"}, DisplayTypeDecUInt8{"expected"}}},

        {VcpuInformerReceiveCpuResultUnexpected,
         "CpuCommand ['%d' '%d'] was sent to VCpu but respond is unexpected",
         {DisplayTypeDecUInt8{"command"}, DisplayTypeDecUInt8{"subcommand"}}},

        {DcsdProtocolReaderInterruptHandlerReaderInitFail,
         "Failed to init serializer link status reader"},

        {DcsdProtocolReaderInterruptHandlerReaderCableLinkStatus,
         "Cable link is '%s'",
         {DisplayTypeString{13, "status"}}},

        {DcsdProtocolReaderInterruptHandlerReaderCableLinkStatusFail,
         "Failed to read serializer cable link detect status '%d'",
         {DisplayTypeDecInt8{"status"}}},

        {DcsdProtocolReaderInterruptHandlerReaderPollFail,
         "IntHandler -> Failed to poll '%d'",
         {DisplayTypeDecInt8{"status"}}},

        {TouchEventsWriterInputTouchDeviceFailedRead5MT11Bit,
         "Failed to read MT5 11bit XY coordinates error status '%u'",
         {DisplayTypeDecUInt32{"status"}}},

        {TouchEventsWriterInputTouchDeviceUnsupportedEventType,
         "Unsupported touch event type"},

        {TouchEventsWriterInputTouchDeviceFailedToWriteTouchMsg,
         "Touch message not sent! eventId = '%d' status = '%d'",
         {DisplayTypeDecUInt8{"eventId"}, DisplayTypeDecUInt8{"status"}}},

        {TouchEventsWriterInputTouchDeviceFailedToDestroyTouchDevice,
         "Failed to destroy uinput device"},

        {TouchEventsWriterInputTouchDeviceFailedToSendInputEvent,
         "Failed to send input event type='%d' code='%d' value='%d' ret='%ld'",
         {DisplayTypeDecUInt16{"type"}, DisplayTypeDecUInt16{"code"},
          DisplayTypeDecInt32{"value"}, DisplayTypeDecInt64{"ret"}}},

        {LvdsSerializerFailedToFillRegister,
         "Failed to fill register: '%s'",
         {DisplayTypeString{128, "errorMsg"}}},

        {LvdsSerializerLinkStatusChanged,
         "Link status changed: '%d'",
         {DisplayTypeBool{"status"}}},

        {LvdsSerializerGeneralRegisterChanged,
         "General Status register changed: '%d'",
         {DisplayTypeDecUInt8{"General Status"}}},

        {DcsdParserFailedToParseEvent,
         "Failed to parse DCSD event: '%s'",
         {DisplayTypeString{128, "message"}}},

        {DcsdEventReaderRetrieveInvalidEvent,
         "EventReader -> Invalid event"},

        {ExtCtrlHandlerDevinfoUpdaterOpenError,
         "DevinfoUpdater: open failed retry in 15 ms"},

        {ExtCtrlHandlerDevinfoUpdaterReadError,
         "DevinfoUpdater: file read failed"},

        {ExtCtrlHandlerDevinfoUpdaterWriteError,
         "DevinfoUpdater: file write failed"},

        {ExtCtrlHandlerDevinfoUpdaterWriteSuccess,
         "DevinfoUpdater: Write success"},

        {ExtCtrlHandlerDevinfoUpdaterSameInfoInPartition,
         "DevinfoUpdater: Same info in the partition"},

        {HalInformerDcsdHalWrapperFailedToParseEvent,
         "DcsdHalWrapper failed to parse recieved event"},

        {DcsdEventReaderProtocolHandlerIncorrectCrc,
         "CRC is incorrect '%X' != '%X'",
         {DisplayTypeHexUInt16{"payloadCrc"}, DisplayTypeHexUInt16{"evaluatedCrc"}}},

        {DcsdEventReaderProtocolHandlerInvalidCrcForMessageType,
         "Invalid CRC for message type '%d'",
         {DisplayTypeDecUInt8{"messageType"}}},

        {DcsdEventReaderProtocolHandlerFailedToReadVersion,
         "Failed to read version data"},

        {DcsdEventReaderProtocolHandlerInvalidCrcForVersion,
         "Invalid CRC for version message"},

        {DcsdEventReaderProtocolHandlerFailedToReadEventType,
         "Failed to read EventType"},

        {DcsdEventReaderProtocolHandlerFailedToGetMessageType,
         "Failed to get message type"},

        {DcsdEventReaderProtocolHandlerInvalidCrcForEventType,
         "Invalid CRC for EventType message"},

        {DcsdEventReaderProtocolHandlerFailedToReadMessageType,
         "Failed to read message type '%d'",
         {DisplayTypeDecUInt8{"messageType"}}},

        {DcsdEventReaderProtocolHandlerDetectVersionDataSuccess,
         "Detected: '%s' type: '%u' version (hex): '%x'.'%x'.'%x' touch points: '%u'",
         {DisplayTypeString{40, "name"}, DisplayTypeDecUInt8{"type"},
          DisplayTypeHexUInt8{"major"}, DisplayTypeHexUInt8{"minor"},
          DisplayTypeHexUInt8{"versionPatch"}, DisplayTypeDecUInt8{"touchPoints"}}},

        {DcsdEventReaderProtocolHandlerWaitBeforeNextVersionPoll,
         "Waiting one second before next poll for version data"},

        {DcsdNotificationServerStarted,
         "DCSD Server started"},

        {DcsdNotificationServerStopped,
         "DCSD Server stopped"},

        {DcsdNotificationServerClientConnected,
         "Client connected uuid %s",
        {DisplayTypeString{36, "UUID"}}},

        {DcsdNotificationServerClientDisconnected,
         "Client disconnected uuid %s",
        {DisplayTypeString{36, "UUID"}}},

        {DcsdNotificationServerStartFail,
         "Dcsd Notification Server start fail"},

        {TouchesWatchDogScreenLockRequested,
        "Screen delay notified"},

        {TouchesWatchDogScreenReleaseNotified,
        "Screen Release after lock notified"},

        {DcsdEventReaderProtocolHandlerMaxRetriesExceeded,
         "Failed to read version data. Max retries exceeded."},

        {DcsdEventReaderProtocolHandlerIncorrectCrcFullMsg,
            "CRC error, msg: %s",
            {DisplayTypeString{1024, "msg"}}},

        {DcsdEventReaderProtocolHandlerDelayAfterResume,
            "ProtocolHandler: waiting 1200ms after resume..."},

        {VpdReceiverOnSystemStateChange,
            "VpdReceiver::onSystemStateChange: %d",
            {DisplayTypeDecUInt32{"vpdState"}}},

        {VpdReceiverCannotSubscribe,
            "VpdReceiver: Cannot subscribe to VPD - client is NULL!"},

        {I2cHandlerReadError,
         "I2cHandler: read error: return code '%d', errno '%d'",
        {DisplayTypeDecInt32{"ret"}, DisplayTypeDecInt32{"errno"}}},

        {DevinfoPartitionConfigValidBlockSize,
            "DevinfoPartitionConfig: Read valid block size %d, subpartition offset %d, subpartition size %d",
        {DisplayTypeDecUInt32{"blockSize"}, DisplayTypeDecUInt32{"errno"}, DisplayTypeDecUInt32{"errno"}}},

        {DevinfoPartitionConfigCannotGetBlockSize,
            "DevinfoPartitionConfig: Cannot read block size."},

        {DevinfoPartitionConfigValidateBlockSizeEmmc,
            "DevinfoPartitionConfig: Memory size is eMMC."},

        {DevinfoPartitionConfigValidateBlockSizeUfs,
            "DevinfoPartitionConfig: Memory size is UFS."},

        {DevinfoPartitionConfigValidateBlockSizeInvalid,
            "DevinfoPartitionConfig: Unknown block size %d",
        {DisplayTypeDecUInt32{"blockSize"}}},

        {DevinfoPartitionConfigReadBlockSizeCannotIoctl,
            "DevinfoPartitionConfig: Cannot ioctl BLKPBSZGET, return code %d, errno %d",
        {DisplayTypeDecInt32{"returnCode"}, DisplayTypeDecInt32{"errno"}}},

        {DevinfoPartitionConfigReadBlockSizeCannotOpen,
            "DevinfoPartitionConfig: Cannot open block device, errno %d",
        {DisplayTypeDecInt32{"errno"}}},

        {LvdsSerializerDelayAfterResume,
            "LvdsSerializer: waiting 1200ms after resume..."},
        {InterruptHandlerDelayAfterResume,
            "InterruptHandler: waiting 1200ms after resume..."},
        {DcsdEventReaderProtocolHandlerSetResolutionFor,
         "Setting display resolution and angle for HWID %d %s",
            {DisplayTypeDecInt32{"ret"},
            DisplayTypeString{1024, "msg"}}},
        {DcsdEventReaderProtocolHandlerClearDevinfo,
            "Clearing me-devinfo"},
        {DcsdVersionIncorrectMsg,
            "DscdVersion status byte error, equals : %s",
            {DisplayTypeString{1024, "msg"}}},
        {DcsdVersionIncorrectMsgProtoHandler,
            "DscdVersion status byte error, equals : %s",
            {DisplayTypeString{1024, "msg"}}},
        {DcsdVersionIncorrectMsgProtoHandlerRetriesExc,
         "Failed to get correct version data. Max retries exceeded."},
        {DcsdTouchLiteCtorShiftIndexOOB,
         "DcsdTouchLite constructor. Shift index is OOB."},
        {DcsdTwoMultiTouchCtorShiftIndexOOB,
         "DcsdTwoMultiTouch constructor. Shift index is OOB."},
        {DcsdFiveMultiTouchCtorShiftIndexOOB,
         "DcsdFiveMultiTouch constructor. Shift index is OOB."},
        {DcsdTwoMultiTouchElevenBitsCtorShiftIndexOOB,
         "DcsdTwoMultiTouchElevenBits constructor. Shift index is OOB."},
        {DcsdFiveMultiTouchElevenBitsCtorShiftIndexOOB,
         "DcsdFiveMultiTouchElevenBits constructor. Shift index is OOB."},
        {DcsdDataTypeTouchTenBitsSetShiftIndexOOB,
         "DcsdDataTypeTouchTenBits set. Shift index is OOB."},
        {DcsdDataTypeTouchElevenBitsSetShiftIndexOOB,
         "DcsdDataTypeTouchElevenBits set. Shift index is OOB."},
        {DcsdEventAdapterIntOverflow,
         "EventAdapter: Unsigned integer overflow."},
        {DcsdTwoMultiTouchCtorTouchShiftIndexOOB,
         "DcsdTwoMultiTouch constructor. Touch shift index is OOB."},
        {DcsdFiveMultiTouchCtorTouchShiftIndexOOB,
         "DcsdFiveMultiTouch constructor. Touch shift index is OOB."},
        {DcsdTwoMultiTouchElevenBitsCtorTouchShiftIndexOOB,
         "DcsdTwoMultiTouchElevenBits constructor. Touch shift index is OOB."},
        {DcsdFiveMultiTouchElevenBitsCtorTouchShiftIndexOOB,
         "DcsdFiveMultiTouchElevenBits constructor. Touch shift index is OOB."},
        {DcsdEventReaderProtocolHandlerSkipWriteMeDevinfo,
         "Skipping writing me-devinfo"},

        // clang-format on
    };
    InitializeFunctionID(id, logMessages);
}

void terminateCommonLogdog()
{
    using namespace common;
    TerminateFunctionID(id);
    TerminateCommonLogMessages();
}

}  // namespace log
}  // namespace dcsd_daemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
