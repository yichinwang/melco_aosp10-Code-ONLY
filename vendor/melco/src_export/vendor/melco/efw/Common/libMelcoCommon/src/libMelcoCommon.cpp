/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "libMelcoCommon.h"

#include "Log.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace common {

void InitializeCommonLogMessages()
{
    // clang-format off
    const LogMessageFormats logMessages = {
        {LogID::CantGetSocket,                          "[ServerSocket]: Can't get socket. Exiting...\n"},
        {LogID::Listening,                              "[ServerSocket]: See %lu sockets. Listening...\n", {DisplayTypeDecUInt64("Number of sockets connected")}},
        {LogID::AcceptedNewClient,                      "[ServerSocket]: Accepted new socket - %d, security_context - '%s'.\n", {DisplayTypeDecInt32("FileDescriptor"), DisplayTypeString(128, "security_context")}},
        {LogID::ClosingConnection,                      "[ServerSocket]: Closing connection with %d, security context - '%s'.\n", {DisplayTypeDecInt32("FileDescriptor"), DisplayTypeString(128, "security_context")}},
        {LogID::CanReadFromClient,                      "[ServerSocket]: Can read from %d.\n", {DisplayTypeDecInt32("FileDescriptor")}},
        {LogID::Exiting,                                "[ServerSocket]: Exiting...\n"},
        {LogID::CantSetListenSocketToNonBlockingMode,   "[ServerSocket]: Can not set listening socket to non-blocking mode.\n"},
        {LogID::CantSetSocketToBlockingMode,            "[ServerSocket]: Can not set socket %d to blocking mode.\n", {DisplayTypeDecInt32("FileDescriptor")}},
        {LogID::PollError,                              "[ServerSocket]: poll() returned -1, errno = %d. retrying...\n", {DisplayTypeDecInt32("errno")}},
        {LogID::StopRequest,                            "[ServerSocket]: Stop request received.\n"},

        {LogID::MessengerCreated,                       "[Messenger][%p]: Created.\n", {DisplayTypeHexUInt64("this")}},
        {LogID::MessengerDestroyed,                     "[Messenger][%p]: Destroyed.\n", {DisplayTypeHexUInt64("this")}},
       // {LogID::MessengerSocketConnected,               "[Messenger][%p]: Socket connected to %s\n", {DisplayTypeHexUInt64("this"), DisplayTypeString(16, "Daemon socket name")}},
        {LogID::MessengerSocketConnected,               "[Messenger]: Socket connected to %s\n", {DisplayTypeString(16, "Daemon socket name")}},
        {LogID::MessengerSocketCantConnect,             "[Messenger][%p]: Can't connect socket to %s. errno = %d\n", {DisplayTypeHexUInt64("this"), DisplayTypeString(16, "Daemon socket name"), DisplayTypeDecInt32("errno")}},
        {LogID::MessengerCommunicationThreadStarted,    "[Messenger][%p]: Communication thread started.\n", {DisplayTypeHexUInt64("this")}},
        {LogID::MessengerCommunicationThreadStopped,    "[Messenger][%p]: Communication thread stopped \n", {DisplayTypeHexUInt64("this")}},
        {LogID::MessengerResumeIncomingExecutor,        "[Messenger][%p]: Resume incoming executor.\n", {DisplayTypeHexUInt64("this")}},
        {LogID::MessengerDisconnected,                  "[Messenger][%p]: Disconnected.\n", {DisplayTypeHexUInt64("this")}},
        // {LogID::MessengerSendMessage,                   "[Messenger][%p]: Send message %d.\n", {DisplayTypeHexUInt64("this"), DisplayTypeDecInt32("MessageID")}},
        {LogID::MessengerSendMessage,                   "[Messenger]: Send message %d.\n", {DisplayTypeDecInt32("MessageID")}},
        {LogID::MessengerInvokeMessageHandler,          "[Messenger][%p]: Invoke messageHandler for message %d.\n", {DisplayTypeHexUInt64("this"), DisplayTypeDecInt32("MessageID")}},
        {LogID::MessengerConnectionClosed,              "[Messenger][%p]: Connection with daemon has been closed unexpectedly.\n", {DisplayTypeHexUInt64("this")}},
        {LogID::MessengerPauseIncomingExecutor,         "[Messenger][%p]: Pause incoming executor.\n", {DisplayTypeHexUInt64("this")}},
        {LogID::MessengerInvokeOnConnectionClosed,      "[Messenger][%p]: Call onConnectionClosed handler.\n", {DisplayTypeHexUInt64("this")}},
        {LogID::MessengerInvokeOnConnectionResumed,     "[Messenger][%p]: Call onConnectionResumed handler.\n", {DisplayTypeHexUInt64("this")}},

        {LogID::MessageServerClientConnected,           "[MessageServer][%p]: Client connected - %d.\n", {DisplayTypeHexUInt64("this"), DisplayTypeDecInt32("client")}},
        {LogID::MessageServerClientDisconnected,        "[MessageServer][%p]: Client disconnected - %d.\n", {DisplayTypeHexUInt64("this"), DisplayTypeDecInt32("client")}},
        {LogID::MessageServerInvokeMessageHandler,      "[MessageServer][%p]: Invoke messageHandler for message %d from %d.\n", {DisplayTypeHexUInt64("this"), DisplayTypeDecInt32("MessageID"), DisplayTypeDecInt32("ConnectionID")}},
        // {LogID::MessageServerSendMessage,               "[MessageServer][%p]: Send message %d to %d.\n", {DisplayTypeHexUInt64("this"), DisplayTypeDecInt32("MessageID"), DisplayTypeDecInt32("ConnectionID")}},
        {LogID::MessageServerSendMessage,               "[MessageServer]: Send message %d to %d.\n", {DisplayTypeDecInt32("MessageID"), DisplayTypeDecInt32("ConnectionID")}},
        {LogID::MessageServerClosedSocket,              "[MessageServer][%p]: Could not send message %d to %d. Socket has been closed.\n", {DisplayTypeHexUInt64("this"), DisplayTypeDecInt32("MessageID"), DisplayTypeDecInt32("ConnectionID")}},

        {LogID::CantGetSocketSecurityContext,           "[ServerSocket]: Can not get security context socket %d.\n", {DisplayTypeDecInt32("FileDescriptor")}},
        {LogID::SocketSecurityContextIsPresent,         "[ServerSocket]: Security context for socket %d is already present '%s'.\n", {DisplayTypeDecInt32("FileDescriptor"), DisplayTypeString(128, "security_context")}},

        {LogID::MessengerReconnectingTo,                "[Messenger]: PID %d: reconnecting to '%s'", {DisplayTypeDecInt32{"pid"}, DisplayTypeString{128, "socket"}}},
        {LogID::MessengerSendError,                     "[Messenger]: PID %d: Send error! errno = %d", {DisplayTypeDecInt32{"pid"}, DisplayTypeDecInt32("errno")}},
    };
    // clang-format on
    common::InitializeFunctionID(common::FunctionID::common_lib, logMessages);
    common::InitializeFunctionID(common::FunctionID::common_lib_error, logMessages);
}

void TerminateCommonLogMessages()
{
    common::TerminateFunctionID(common::FunctionID::common_lib);
    common::TerminateFunctionID(common::FunctionID::common_lib_error);
}

}  // namespace common
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
