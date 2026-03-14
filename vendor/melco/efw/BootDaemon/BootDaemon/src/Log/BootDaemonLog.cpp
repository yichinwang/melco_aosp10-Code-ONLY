/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "BootDaemonLog.h"

// LCOV_EXCL_START
// This is excluded from a unit test coverage report because this needed solely for logging purposes
// and has no logic.

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

void InitializeLogMessages()
{
    using namespace ::com::mitsubishielectric::ahu::common;

    const LogMessageFormats logMessages = {
        //{LogId::Debug_message, "BOOTD: DEBUG: %s", {DisplayTypeString{124, "message"}}},
        {LogId::Main_Daemon_started, "BOOTD: main: Daemon started"},
        {LogId::SocketServer_start_Failed_to_start, "BOOTD: SocketServer::start: Failed to start"},
        {LogId::SocketServer_send_Attempt_to_send_to_nonexistent_client,
         "BOOTD: SocketServer::send: Attempt to send to nonexistent client '%d'",
         {DisplayTypeDecInt32{"client"}}},
        {LogId::SocketServer_send_Error_writing_to_socket,
         "BOOTD: SocketServer::send: Error writing to socket '%d'",
         {DisplayTypeDecInt32{"socket"}}},
        {LogId::SocketServer_onNewConnection,
         "BOOTD: SocketServer::onNewConnection: New client '%s'",
         {DisplayTypeString{128, "clientId"}}},
        {LogId::SocketServer_onNewConnection_Already_registered,
         "BOOTD: SocketServer::onNewConnection: '%d' already registered",
         {DisplayTypeDecInt32{"client"}}},
        {LogId::SocketServer_onConnectionClosed,
         "BOOTD: SocketServer::onConnectionClosed: Client '%s' disconnected",
         {DisplayTypeString{128, "clientId"}}},
        {LogId::SocketServer_onConnectionClosed_Attempt_to_remove_nonexistent,
         "BOOTD: SocketServer::onConnectionClosed: Attempt to remove nonexistent client '%d'",
         {DisplayTypeDecInt32{"client"}}},
        {LogId::MessageReceiver_onMessageReady,
         "BOOTD: MessageReceiver::onMessageReady: Received message %s",
         {DisplayTypeString{128, "msg"}}},
        {LogId::MessageReceiver_eventReceivedFrom,
         "BOOTD_EVENT_LOG[%s",
         {DisplayTypeString{1024, "message"}}},
        {LogId::EarlyServicesReceiver_receivedEvent,
         "BOOTD_EVENT_LOG[EARLYMAIN->BOOTD]: received %s",
         {DisplayTypeString{124, "message"}}},
        {LogId::EarlyServicesSender_sendBootdReady,
         "BOOTD_EVENT_LOG[BOOTD->EARLYMAIN]: sending bootDaemonReady."},
        {LogId::EarlyServicesSender_sendTerminationRequest,
         "BOOTD_EVENT_LOG[BOOTD->EARLYMAIN]: sending terminationRequest."},
        {LogId::EarlyServicesSender_disconnect,
         "BOOTD_EVENT_LOG[BOOTD->EARLYMAIN]: sending disconnect."},
        {LogId::EarlyServicesSender_bootdReadyNullClient,
         "BOOTD: EarlyServicesSender: cannot send bootDaemonReady: client is null."},
        {LogId::EarlyServicesSender_terminationRequestNullClient,
         "BOOTD: EarlyServicesSender: cannot send terminationRequest: client is null."},
        {LogId::EarlyServicesSender_endEarlyPhaseNullClient,
         "BOOTD: EarlyServicesSender: cannot send endEarlyPhase: client is null."},
        {LogId::EarlyServicesSender_disconnectNullClient,
         "BOOTD: EarlyServicesSender: cannot send disconnect: client is null."},
        {LogId::EarlyCameraReceiver_receivedEvent,
         "BOOTD_EVENT_LOG[EARLYCAMERA->BOOTD]: received %s",
         {DisplayTypeString{128, "event"}}},
        {LogId::EarlyCameraClient_Cannot_create_Native_Client,
         "BOOTD: Cannot create Native Client, the pointer is null."},
        {LogId::SubscriptionManager_onSubscribe,
         "BOOTD: SubscriptionManager::onSubscibe: Client %s",
         {DisplayTypeString{128, "msg"}}},
        {LogId::SubscriptionManager_onDisconnect,
         "BOOTD: SubscriptionManager::onSubscibe: Client %s",
         {DisplayTypeString{128, "msg"}}},
        {LogId::CpuComListener_onReceiveCommand,
         "BOOTD: CpuComListener::onReceiveCommand: Received [%02x,%02x] %s",
         {DisplayTypeHexUInt8{"command"}, DisplayTypeHexUInt8{"subcommand"},
          DisplayTypeString{1024, "data"}}},
        {LogId::CpuComListener_subscribedToCommand,
         "BOOTD: CpuComListener::onReceiveCommand: Listener has subscribed to command [%02x,%02x]",
         {DisplayTypeHexUInt8{"command"}, DisplayTypeHexUInt8{"subcommand"}}},
        {LogId::CpuComListener_onError,
         "BOOTD: CpuComListener::onError: Received error for [%02x,%02x] with code %d",
         {DisplayTypeHexUInt8{"command"}, DisplayTypeHexUInt8{"subcommand"},
          DisplayTypeDecInt32{"errorCode"}}},
        {LogId::CpuComListener_already_subscribed,
         "BOOTD: CpuComListener::onSubscribe: Listener for command [%02x,%02x] has already "
         "subscribed",
         {DisplayTypeHexUInt8{"command"}, DisplayTypeHexUInt8{"subcommand"}}},
        {LogId::DispStatusSender_normalMode, "BOOTD: [BOOTD -> VCPU]: send normalMode."},
        {LogId::DispStatusSender_splashscreenDisplay,
         "BOOTD_EVENT_LOG[BOOTD->VCPU]: send splashscreenDisplay."},
        {LogId::DispStatusSender_sendDisplayOff, "BOOTD_EVENT_LOG[BOOTD->VCPU]: send DisplayOff."},
        {LogId::EarlyStartCompleteSender_sendEarlyStartComplete,
         "BOOTD_EVENT_LOG[BOOTD->VCPU]: send earlyStartComplete."},
        {LogId::ShutdownAnimationStatusSender_shutdownAnimationShow,
         "BOOTD_EVENT_LOG[BOOTD->VCPU]: send shutdownAnimationShow."},
        {LogId::ShutdownAnimationStatusSender_shutdownAnimationHide,
         "BOOTD_EVENT_LOG[BOOTD->VCPU]: send shutdownAnimationHide."},
        {LogId::ShutdownAnimationRequestReceiver_displayShutdownAnimationRequest,
         "BOOTD_EVENT_LOG[VCPU->BOOTD]: displayShutdownAnimationRequest received."},
        {LogId::ShutdownAnimationRequestReceiver_hideShutdownAnimationRequest,
         "BOOTD_EVENT_LOG[VCPU->BOOTD]: hideShutdownAnimationRequest received."},
        {LogId::ShutdownAnimationRequestReceiver_invalid_command,
         "BOOTD: ShutdownAnimationRequestReceiver: Received invalid comamnd [%02x,%02x]",
         {DisplayTypeHexUInt8{"command"}, DisplayTypeHexUInt8{"subcommand"}}},
        {LogId::UserStatusHandler_unrecognized_value,
         "BOOTD: UserStatusHandler: Unrecognized value read '%s'",
         {DisplayTypeString{128, "value"}}},
        {LogId::SysfsNode_Cannot_open_node,
         "BOOTD: SysfsNode: Cannot open node: errno - '%d', msg - '%s'",
         {DisplayTypeDecInt32{"errno"}, {DisplayTypeString{1024, "msg"}}}},
        {LogId::SysfsNode_Error_writing_to_node,
         "BOOTD: SysfsNode: Error writing to node: errno - '%d', msg - '%s'",
         {DisplayTypeDecInt32{"errno"}, {DisplayTypeString{1024, "msg"}}}},
        {LogId::SysfsNode_Error_writing_to_node_type_overflow,
         "BOOTD: SysfsNode: Error writing to node: type overflow, node path - '%s'",
         {DisplayTypeString{1024, "path"}}},
        {LogId::NodeSubscriber_valueChanged,
         "BOOTD: NodeSubscriber: Value of node '%s'",
         {DisplayTypeString{1024, "text"}}},
        {LogId::UserStatusHandler_off, "BOOTD_EVENT_LOG[LK->BOOTD]: user status OFF"},
        {LogId::UserStatusHandler_on, "BOOTD_EVENT_LOG[LK->BOOTD]: user status ON"},
        {LogId::SurfaceflingerDetector_surfaceflingerAvaiable,
         "BOOTD: SurfaceflingerDetector: Surfaceflinger available"},
        {LogId::BootdStateMachine_setState,
         "BOOTD: BootdStateMachine: State changed from %s",
         {DisplayTypeString{1024, "state"}}},
        {LogId::BootdStateMachine_receivedEventInState,
         "BOOTD: BootdStateMachine: Received event %s",
         {DisplayTypeString{1024, "event"}}},
        {LogId::EarlyHmiNotificationSender_sendEvent,
         "BOOTD_EVENT_LOG[BOOTD->EHMI]: sending %s",
         {DisplayTypeString{256, "event"}}},
        {LogId::VpsNotificationSender_sendEvent,
         "BOOTD_EVENT_LOG[BOOTD->VPS]: sending %s",
         {DisplayTypeString{256, "event"}}},
        {LogId::CameraDaemonNotificationSender_sendEvent,
         "BOOTD_EVENT_LOG[BOOTD->CAMERADAEMON]: sending %s",
         {DisplayTypeString{256, "event"}}},
        {LogId::VpdClient_Cannot_create_Native_Client,
         "BOOTD: VpdClient: Cannot create Native Client, the pointer is null"},
        {LogId::SysfsNodeValueChecker_node_doesnt_exist,
         "BOOTD: SysfsNodeValueChecker: Could not subscribe, following node does not exist: %s",
         {DisplayTypeString{128, "node"}}},
        {LogId::SwitchOnStatusNotificationReceiver_switchOnStatus_false,
         "BOOTD_EVENT_LOG[VCPU->BOOTD]: SwitchOnStatus FALSE received."},
        {LogId::SwitchOnStatusNotificationReceiver_switchOnStatus_true,
         "BOOTD_EVENT_LOG[VCPU->BOOTD]: SwitchOnStatus TRUE received."},
        {LogId::SwitchOnStatusNotificationReceiver_outOfRangeData,
         "BOOTD: SwitchOnStatusNotificationReceiver.onReceive(): Receive out "
         "of range (0, 1) SwitchOnStatus data [%d]",
         {DisplayTypeDecInt8{"SwitchOnStatus data"}}},
        {LogId::SwitchOnStatusNotificationReceiver_emptyData,
         "BOOTD: SwitchOnStatusNotificationReceiver.onReceive(): Receive "
         "empty SwitchOnStatus data."},
        {LogId::SwitchOnStatusNotificationReceiver_invalid_command,
         "BOOTD: SwitchOnStatusNotificationReceiver.onReceive(): Received invalid command "
         "[%02x,%02x]",
         {DisplayTypeHexUInt8{"command"}, DisplayTypeHexUInt8{"subcommand"}}},
        {LogId::SwitchOnStatusRequestSender_send_switchOnStatusRequest,
         "BOOTD_EVENT_LOG[BOOTD->VCPU]: Send SwitchOn status request."},
        {LogId::VpdHmiClient_Cannot_create_Bootd_Client,
         "BOOTD: VpdHmiClient: Cannot create BootDaemon Client, the pointer is null"},
        {LogId::VpdHmiClient_handOffResp,
         "BOOTD_EVENT_LOG[BOOTD->VPD]: send handOffResponsibility."},
        {LogId::VpdHmiClient_handOffResp_Bootd_Client_is_null,
         "BOOTD: VpdHmiClient: Cannot send handOffResponsibility: client is null."},
        {LogId::VpdHmiClient_handOffRespStartupAnim,
         "BOOTD_EVENT_LOG[BOOTD->VPD]: send handOffResponsibilityStartupAnimDisplayed."},
        {LogId::VpdHmiClient_handOffRespStartupAnim_Bootd_Client_is_null,
         "BOOTD: VpdHmiClient: Cannot send handOffResponsibilityStartupAnimDisplayed: client is "
         "null."},
        {LogId::VpdHmiClient_handOffRespStartupAnimDiDisplayed,
         "BOOTD_EVENT_LOG[BOOTD->VPD]: send handOffResponsibilityStartupAnimDiDisplayed."},
        {LogId::VpdHmiClient_handOffRespStartupAnimDiDisplayed_Bootd_Client_is_null,
         "BOOTD: VpdHmiClient: Cannot send handOffResponsibilityStartupAnimDiDisplayed: client is "
         "null."},
        {LogId::VpdHmiSubscription_vpsReady_sent,
         "BOOTD: VpdHmiSubscription: State VpsReady was sent to event queue"},
        {LogId::VpdHmiSubscription_endEarlyHmi_sent,
         "BOOTD: VpdHmiSubscription: endEarlyHmi was sent to event queue"},
        {LogId::VpdHmiSubscription_forcedCompletionEarlyServices_sent,
         "BOOTD: VpdHmiSubscription: forcedCompletionEarlyServices was sent to event queue"},
        {LogId::VpdHmiSubscription_Unknown_EHmiEvent_received,
         "BOOTD: VpdHmiSubscription: unknown EHmiEvent received"},
        {LogId::EarlyCameraNotificationSender_sendDisconnect,
         "BOOTD_EVENT_LOG[BOOTD->EARYCAMERA]: sending disconnect."},
        {LogId::EarlyCameraNotificationSender_disconnect_NullClient,
         "BOOTD: EarlyCameraNotificationSender: cannot send disconnect: client is null."},
        {LogId::MessageServerWrapper_initialize_failed,
         "BOOTD: MessageServerWrapper: MessageServer initialization failed."},
        {LogId::MessageServerWrapper_start_failed,
         "BOOTD: MessageServerWrapper: MessageServer start failed."},
        {LogId::HwComposerSwitcher_enableDisplaying,
         "BOOTD: HwComposerSwitcher: enable displaying."},
        {LogId::HwComposerSwitcher_disableDisplaying,
         "BOOTD: HwComposerSwitcher: disable displaying."}};

    InitializeFunctionID(LogFuncId::BOOTD, logMessages);
}

void TerminateLogMessages()
{
    using ::com::mitsubishielectric::ahu::common::TerminateFunctionID;
    TerminateFunctionID(LogFuncId::BOOTD);
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

// LCOV_EXCL_STOP
