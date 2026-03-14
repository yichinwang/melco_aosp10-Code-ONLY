/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LargeDataTransDaemonLogs.h"
#include "Log.h"
#include "LogFormat.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace largedatatrans {
namespace daemon {

using common::DisplayTypeDecInt32;
using common::DisplayTypeDecInt64;
using common::DisplayTypeDecInt8;
using common::DisplayTypeDecUInt16;
using common::DisplayTypeDecUInt32;
using common::DisplayTypeDecUInt64;
using common::DisplayTypeDecUInt8;
using common::DisplayTypeHexUInt8;
using common::DisplayTypeString;

void InitializeLargeDataTransLogMessages()
{
    // LCOV_EXCL_START - lcov shows here some not covered branches
    const common::LogMessageFormats messages = {
        // LCOV_EXCL_STOP
        {LogID::DaemonClientConnected,
         "[Daemon] client connected: sessionID = %s\n",
         {DisplayTypeString(36, "sessionID")}},
        {LogID::DaemonClientDisconnected,
         "[Daemon] client disconnected: sessionID = %s\n",
         {DisplayTypeString(36, "sessionID")}},
        {LogID::DaemonStarted, "[Daemon] started\n"},
        {LogID::DaemonStopped, "[Daemon] stopped\n"},
        {LogID::DaemonSendRequest,
         "[Daemon] send request: transferID = [%02x, %02x, %s], splitSize = %d\n",
         {DisplayTypeDecUInt8("transferID.command"), DisplayTypeDecUInt8("transferID.subcommand"),
          DisplayTypeString(36, "transferID.id"), DisplayTypeDecUInt16("splitSize")}},
        {LogID::DaemonCancelSendRequest,
         "[Daemon] cancel send request: transferID = [%02x, %02x, %s]\n",
         {DisplayTypeDecUInt8("transferID.command"), DisplayTypeDecUInt8("transferID.subcommand"),
          DisplayTypeString(36, "transferID.id")}},
        {LogID::DaemonCyclRecvStartRequest,
         "[Daemon] cyclic receive start request: transferID = [%02x, %02x, %s], dataSize = %d, "
         "interval = %d\n",
         {DisplayTypeDecUInt8("transferID.command"), DisplayTypeDecUInt8("transferID.subcommand"),
          DisplayTypeString(36, "transferID.id"), DisplayTypeDecUInt32("dataSize"),
          DisplayTypeDecUInt16("interval")}},
        {LogID::DaemonCyclRecvStopRequest,
         "[Daemon] cyclic receive stop request: transferID = [%02x, %02x, %s]\n",
         {DisplayTypeDecUInt8("transferID.command"), DisplayTypeDecUInt8("transferID.subcommand"),
          DisplayTypeString(36, "transferID.id")}},
        {LogID::DaemonCyclRecvData,
         "[Daemon] cyclic receive data: transferID = [%02x, %02x, %s], status = %d\n",
         {DisplayTypeDecUInt8("transferID.command"), DisplayTypeDecUInt8("transferID.subcommand"),
          DisplayTypeString(36, "transferID.id"), DisplayTypeDecInt8("status")}},
        {LogID::DaemonRequestResult,
         "[Daemon] request result: transferID = [%02x, %02x, %s], result = %d\n",
         {DisplayTypeDecUInt8("transferID.command"), DisplayTypeDecUInt8("transferID.subcommand"),
          DisplayTypeString(36, "transferID.id"), DisplayTypeDecInt8("result")}},

        {LogID::GPIOOpenSuccess, "[GPIO] open succeeded\n"},
        {LogID::GPIOOpenFailure,
         "[GPIO] open failed: errno = %d\n",
         {DisplayTypeDecInt32("errno")}},
        {LogID::GPIOWaitFailure,
         "[GPIO] wait failed: result = %d\n",
         {DisplayTypeDecInt32("result")}},
        {LogID::GPIOReadResult, "[GPIO] read: state = %c\n", {DisplayTypeDecUInt8("state")}},
        {LogID::GPIOPollResult, "[GPIO] poll: result = %d\n", {DisplayTypeDecInt32("result")}},

        {LogID::SPIOpenSuccess, "[SPI] open succeeded\n"},
        {LogID::SPIOpenFailure, "[SPI] open failed: errno = %d\n", {DisplayTypeDecInt32("errno")}},
        {LogID::SPIConfigLSBFailure,
         "[SPI] config SPI_IOC_WR_LSB_FIRST failed: errno = %d\n",
         {DisplayTypeDecInt32("errno")}},
        {LogID::SPIConfigSpeedFailure,
         "[SPI] config SPI_IOC_WR_MAX_SPEED_HZ failed: errno = %d\n",
         {DisplayTypeDecInt32("errno")}},
        {LogID::SPISendSuccess,
         "[SPI] send succeeded: %zu/%zu bytes\n",
         {DisplayTypeDecUInt64("sentSize"), DisplayTypeDecUInt64("totalSize")}},
        {LogID::SPISendFailure, "[SPI] send failed: errno = %d\n", {DisplayTypeDecInt32("errno")}},
        {LogID::SPIRecvSuccess,
         "[SPI] receive succeeded: %zu/%zu bytes\n",
         {DisplayTypeDecUInt64("recvSize"), DisplayTypeDecUInt64("totalSize")}},
        {LogID::SPIRecvFailure,
         "[SPI] receive failed: result = %d, errno = %d\n",
         {DisplayTypeDecInt32("result"), DisplayTypeDecInt32("errno")}},

        {LogID::CpuComInitSuccess, "[CpuCom] initialize succeeded\n"},
        {LogID::CpuComInitFailure, "[CpuCom] initialize failed\n"},
        {LogID::CpuComConnectSuccess, "[CpuCom] connect succeeded\n"},
        {LogID::CpuComConnectFailure, "[CpuCom] connect failed\n"},
        {LogID::CpuComCommandError,
         "[CpuCom] command error: command = [%02x,%02x], "
         "errorCode = %d\n",
         {DisplayTypeHexUInt8("command"), DisplayTypeHexUInt8("subcommand"),
          DisplayTypeDecInt32("errorCode")}},
        {LogID::CpuComRequest,
         "[CpuCom] request: command = [%02x,%02x]\n",
         {DisplayTypeHexUInt8("command"), DisplayTypeHexUInt8("subcommand")}},
        {LogID::CpuComResponse,
         "[CpuCom] response: result = %02x\n",
         {DisplayTypeHexUInt8("result")}},
        {LogID::CpuComResponseEmpty, "[CpuCom] response: empty data received."},

        {LogID::ProtocolSendStart,
         "[Protocol] send started: size = %zu, splitSize = %zu\n",
         {DisplayTypeDecUInt64("size"), DisplayTypeDecUInt64("splitSize")}},
        {LogID::ProtocolSendFinish, "[Protocol] send finished\n"},
        {LogID::ProtocolCyclRecvStart,
         "[Protocol] cyclic receive started: dataSize = %zu, interval = %d\n",
         {DisplayTypeDecUInt64("dataSize"), DisplayTypeDecUInt16("interval")}},
        {LogID::ProtocolCyclRecvFinish, "[Protocol] cyclic receive finished\n"},
        {LogID::ProtocolCyclRecvStartResult,
         "[Protocol] cyclic receive started: result = %d\n",
         {DisplayTypeDecInt8("result")}},
        {LogID::ProtocolCyclRecvStatus,
         "[Protocol] cyclic receive: status = %d\n",
         {DisplayTypeDecInt8("status")}},
        {LogID::ProtocolCyclRecvInvalidChecksum,
         "[Protocol] cyclic receive failed, invalid checksum: expected = %d, actual = %d\n",
         {DisplayTypeDecInt8("expected"), DisplayTypeDecInt8("actual")}},
    };
    common::InitializeFunctionID(common::FunctionID::largedatatrans_daemon, messages);
}
void TerminateLargeDataTransLogMessages()
{
    common::TerminateFunctionID(common::FunctionID::largedatatrans_daemon);
}

}  // namespace daemon
}  // namespace largedatatrans
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
