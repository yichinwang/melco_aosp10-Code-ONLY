/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// LCOV_EXCL_START
// This is excluded from a unit test coverage report because this needed solely for logging purposes
// and has no logic.

#include "VehicleInfoDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

void InitializeVehicleInfoDaemonLogMessages()
{
    using namespace ::com::mitsubishielectric::ahu::common;

    const LogMessageFormats vehicleInfoDaemonLogMessages = {
        //{LogId::debug_str, "VID: DEBUG: '%s'", {DisplayTypeString{1024, "debug string"}}},

        {LogId::SubscriptionManager_register_Subscription_Listener,
         "VID: SubscriptionManager::registerSubscriptionListener"},

        {LogId::SubscriptionHandler_on_Disconnect,
         "VID: SubscriptionHandler::onDisconnect: clientId '%d'",
         {DisplayTypeDecInt32{"clientId"}}},

        {LogId::SubscriptionHandler_subscribe,
         "VID: SubscriptionHandler::subscribe: clientId '%d', key '%s'",
         {DisplayTypeDecInt32{"clientId"}, DisplayTypeString{1024, "Key"}}},

        {LogId::SubscriptionHandler_subscribe_not_found,
         "VID: SubscriptionHandler::subscribe, key not found: clientId '%d', key '%s'",
         {DisplayTypeDecInt32{"clientId"}, DisplayTypeString{1024, "Key"}}},

        {LogId::SubscriptionHandler_unsubscribe,
         "VID: SubscriptionHandler::unsubscribe: clientId '%d', key '%s'",
         {DisplayTypeDecInt32{"clientId"}, DisplayTypeString{1024, "Key"}}},

        {LogId::SubscriptionHandler_unsubscribe_not_found,
         "VID: SubscriptionHandler::unsubscribe, key not found: clientId '%d', key '%s'",
         {DisplayTypeDecInt32{"clientId"}, DisplayTypeString{1024, "Key"}}},

        {LogId::SubscriberRegistry_clean_All_Subscription,
         "VID: SubscriberRegistry::cleanAllSubscription: clientId '%d'",
         {DisplayTypeDecInt32{"clientId"}}},

        {LogId::SubscriberRegistry_subscribe,
         "VID: SubscriberRegistry::subscribe: clientId: '%d', paramType: '%d', key: '%s'",
         {DisplayTypeDecInt32{"clientId"}, DisplayTypeDecInt32{"paramType"},
          DisplayTypeString{1024, "key"}}},
        {LogId::SubscriberRegistry_unsubscribe,
         "VID: SubscriberRegistry::unsubscribe: clientId: '%d', paramType: '%d' key: '%s'",
         {DisplayTypeDecInt32{"clientId"}, DisplayTypeDecInt32{"paramType"},
          DisplayTypeString{1024, "key"}}},
        {LogId::GetRequestReceiver_onReceive_Wrong_message_type,
         "VID: GetRequestReceiver::onReceive: Message with wrong type '%d' received",
         {DisplayTypeDecUInt8{"messageType"}}},

        {LogId::SubscribeRequestReceiver_onReceive_Wrong_message_type,
         "VID: SubscribeRequestReceiver::onReceive: Message with wrong type '%d' received",
         {DisplayTypeDecUInt8{"messageType"}}},

        {LogId::SetRequestReceiver_onReceive_Wrong_message_type,
         "VID: SetRequestReceiver::onReceive: Message with wrong type '%d' received",
         {DisplayTypeDecUInt8{"messageType"}}},

        {LogId::MessageReceiver_onMessageReady_No_such_listener,
         "VID: MessageReceiver::onMessageReady: No listener is received for '%d' message type",
         {DisplayTypeDecUInt8{"messageType"}}},

        {LogId::MessageReceiver_registerReceiver_Already_registered,
         "VID: MessageReceiver::registerReceiver: Receiver for '%d' message type is registered "
         "already",
         {DisplayTypeDecUInt8{"messageType"}}},

        {LogId::MessageReceiver_registerReceiver_Invalid_receiver,
         "VID: MessageReceiver::registerReceiver: Attempt to register invalid receiver for '%d' "
         "message type",
         {DisplayTypeDecUInt8{"messageType"}}},

        {LogId::SocketServer_start_Failed_to_start, "VID: SocketServer::start: Failed to start"},

        {LogId::SocketServer_send_Attempt_to_send_to_nonexistent_client,
         "VID: SocketServer::send: Attempt to send to nonexistent client '%d'",
         {DisplayTypeDecInt32{"clientId"}}},

        {LogId::SocketServer_send_Error_writing_to_socket,
         "VID: SocketServer::send: Error writing to socket '%d'",
         {DisplayTypeDecInt32{"socketId"}}},

        {LogId::SocketServer_onNewConnection,
         "SocketServer::onNewConnection: New client '%d'",
         {DisplayTypeDecInt32{"clientId"}}},

        {LogId::SocketServer_onNewConnection_Already_registered,
         "VID: SocketServer::onNewConnection: '%d' already registered",
         {DisplayTypeDecInt32{"socketId"}}},

        {LogId::SocketServer_onConnectionClosed,
         "VID: SocketServer::onConnectionClosed: Client '%d' disconnected",
         {DisplayTypeDecInt32{"clientId"}}},

        {LogId::SocketServer_onConnectionClosed_Attempt_to_remove_nonexistent,
         "VID: SocketServer::onConnectionClosed: Attempt to remove nonexistent client '%d'",
         {DisplayTypeDecInt32{"clientId"}}},

        {LogId::VpdClient_Cannot_create_Native_Client,
         "VID: VpdClient: Cannot create Native Client, the pointer is null"},

        {LogId::VpdClient_Dtor_Cannot_unsubscribe,
         "VID: VpdClient: Dtor: Cannot unsubscribe, the pointer is null"},

        {LogId::VpdClient_unsubscribe,
         "VID: VpdClient: unsubscribe: the list of listeners is empty"},

        {LogId::VpdClient_Cannot_stopProcessingComplete,
         "VID: VpdClient: Cannot stopProcessingComplete, pointer is null"},

        {LogId::VpdClient_Unknown_EVpdState_received, "VID: VpdClient: unknown EVpdState received"},

        {LogId::VpdClient_List_of_listeners_is_empty,
         "VID: VpdClient: the list of listeners is empty"},

        {LogId::VpdClient_Listener_Subscribed, "VID: VpdClient: listener subscribed"},

        {LogId::VpdClient_Listener_Unsubscribed, "VID: VpdClient: listener unsubscribed"},

        {LogId::VpdClient_New_State_Received,
         "VID: VpdClient: New state received from VPD: previous state %s",
         {DisplayTypeString{1024, "State"}}},

        {LogId::VpdClient_StartNA_sent,
         "VID: VpdClient: VPD State APP_START_NA was sent to listener"},

        {LogId::VpdClient_StartColdboot_sent,
         "VID: VpdClient: VPD State APP_START_COLDBOOT was sent to listener"},

        {LogId::VpdClient_Stop_sent, "VID: VpdClient: VPD State APP_STOP was sent to listener"},

        {LogId::VpdClient_Resume_sent, "VID: VpdClient: VPD State APP_RESUME was sent to listener"},

        {LogId::VpdClient_Restart_sent,
         "VID: VpdClient: VPD State APP_RESTART was sent to listener"},

        {LogId::StartupStateMachine_setState_Invalid_new_state,
         "VID: StartupStateMachine::setState: Invalid new state"},

        {LogId::StartupStateMachine_setState_Exit_state,
         "VID: StartupStateMachine::setState: Exit state '%s'",
         {DisplayTypeString{150, "state"}}},

        {LogId::StartupStateMachine_setState_Enter_state,
         "VID: StartupStateMachine::setState: Enter state '%s'",
         {DisplayTypeString{150, "state"}}},

        {LogId::StartupStateMachine_onAppRestart_current_state,
         "VID: StartupStateMachine::onAppRestart: current state '%s'",
         {DisplayTypeString{150, "current state"}}},

        {LogId::StartupStateMachine_onAppResume_current_state,
         "VID: StartupStateMachine::onAppResume: current state '%s'",
         {DisplayTypeString{150, "current state"}}},

        {LogId::StartupStateMachine_onAppStartColdboot_current_state,
         "VID: StartupStateMachine::onAppStartColdboot: current state '%s'",
         {DisplayTypeString{150, "current state"}}},

        {LogId::StartupStateMachine_onAppStartNa_current_state,
         "VID: StartupStateMachine::onAppStartNa: current state '%s'",
         {DisplayTypeString{150, "current state"}}},

        {LogId::StartupStateMachine_onAppStop_current_state,
         "VID: StartupStateMachine::onAppStop: current state '%s'",
         {DisplayTypeString{150, "current state"}}},

        {LogId::StartupStateMachine_onCancelEvent_current_state,
         "VID: StartupStateMachine::onCancelEvent: current state '%s'",
         {DisplayTypeString{150, "current state"}}},

        {LogId::StartupStateMachine_onFailEvent_current_state,
         "VID: StartupStateMachine::onFailEvent: current state '%s'",
         {DisplayTypeString{150, "current state"}}},

        {LogId::StartupStateMachine_vehicleInfoStateDataResponse_requestResult_current_state,
         "VID: StartupStateMachine::vehicleInfoStateDataResponse: requestResult '%u', current "
         "state '%s'",
         {DisplayTypeDecUInt8{"requestResult"}, DisplayTypeString{150, "current state"}}},

        {LogId::StartupStateMachine_onTimeout_current_state,
         "VID: StartupStateMachine::onTimeout: timerId %u, current state '%s'",
         {DisplayTypeDecUInt32{"timerId"}, DisplayTypeString{150, "current state"}}},

        {LogId::VehicleInfoStateChangeHandler_process_corruptedData,
         "VID: VehicleInfoStateChangeHandler: Corrupted data received: expected frame end %d, "
         "actual data end %d",
         {DisplayTypeDecUInt32{"expected"}, DisplayTypeDecUInt32{"actual"}}},

        {LogId::VehicleInfoStateChangeHandler_process_framesCountMismatch,
         "VID: VehicleInfoStateChangeHandler: Frames count mismatch: expected %d, actual %d",
         {DisplayTypeDecUInt32{"expected"}, DisplayTypeDecUInt32{"actual"}}},

        {LogId::CpuComListener_onError_reciveErrorFromCpuComm,
         "VID: CpuComListener: ERROR: recive from CpuComm error with code: %d. Command: %02x:%02x",
         {DisplayTypeDecInt32{"ErrorCode"}, DisplayTypeHexUInt8{"Command"},
          DisplayTypeHexUInt8{"SubCommand"}}},

        {LogId::StateChangeNotificationReceiver_subscribe,
         "VID: StateChangeNotificationReceiver: subscribed new listener: 0x%lx",
         {DisplayTypeHexUInt64{"Address"}}},

        {LogId::StateChangeNotificationReceiver_unsubscribe,
         "VID: StateChangeNotificationReceiver: unsubscribe listener: 0x%lx",
         {DisplayTypeHexUInt64{"Address"}}},

        {LogId::StateChangeNotificationReceiver_onReceiveCmd,
         "VID: StateChangeNotificationReceiver: Receive command: %02x:%02x; Data: %s.",
         {DisplayTypeHexUInt8{"Command"}, DisplayTypeHexUInt8{"SubCommand"},
          DisplayTypeString{1024, "Data"}}},

        {LogId::VehicleInfoResponseReceiver_subscribe,
         "VID: VehicleInfoResponseReceiver: subscribed new listener: 0x%lx",
         {DisplayTypeHexUInt64{"Address"}}},

        {LogId::VehicleInfoResponseReceiver_unsubscribe,
         "VID: VehicleInfoResponseReceiver: unsubscribe listener: 0x%lx",
         {DisplayTypeHexUInt64{"Address"}}},

        {LogId::VehicleInfoResponseReceiver_onReceiveCmd,
         "VID: VehicleInfoResponseReceiver: Receive command: %02x:%02x Data: %s.",
         {DisplayTypeHexUInt8{"Command"}, DisplayTypeHexUInt8{"SubCommand"},
          DisplayTypeString{1024, "Data"}}},

        {LogId::VehicleInfoCpuComRequest_vehicleInfoStateDataRequest,
         "VID: VehicleInfoCpuComRequest: Send vehicleInfo_STATE_DATA_Request (Command: %02x:%02x).",
         {DisplayTypeHexUInt8{"Command"}, DisplayTypeHexUInt8{"SubCommand"}}},

        {LogId::VehicleInfoCpuComRequest_vehicleInfoCurrentStateRequest,
         "VID: VehicleInfoCpuComRequest: Send vehicleInfo_CURRENT_STATE_Request (Command: "
         "%02x:%02x) [Data: %s].",
         {DisplayTypeHexUInt8{"Command"}, DisplayTypeHexUInt8{"SubCommand"},
          DisplayTypeString{1024, "Data"}}},

        {LogId::CyclicReceiveCallback_operatorCall_receiverIsNull,
         "VID: CyclicReceiveCallback::operator(): Data can't be transmitted to receiver. Receiver "
         "is "
         "null"},

        {LogId::CyclicReceiveCallback_operatorCall_receiverStatusFailed,
         "VID: CyclicReceiveCallback::operator(): Receive data with status: Failed"},

        {LogId::CyclicReceiveCallback_operatorCall_receiverStatusStopped,
         "VID: CyclicReceiveCallback::operator(): Receive status: Stopped"},

        {LogId::CyclicReceiveCallback_operatorCall_dataSizeInvalid,
         "VID: CyclicReceiveCallback::operator(): Receive data with invalid size. "
         "Expected size: %ld, Actual size: %ld",
         {DisplayTypeDecUInt64{"ExpectedSize"}, DisplayTypeDecUInt64{"ActualSize"}}},

        {LogId::CyclicReceiveCallback_operatorCall_zeroOnlyIncomingData,
         "VID: CyclicReceiveCallback::operator(): Ignoring received data containing zero bytes "
         "only"},

        {LogId::CyclicReceiveCallback_subscribe_cantSubscribe_receiverIsNull,
         "VID: CyclicReceiveCallback::subscribe: Can't subscribe nullptr receiver."},

        {LogId::CyclicReceiveCallback_subscribe,
         "VID: CyclicReceiveCallback::subscribe: Receiver : 0x%lx",
         {DisplayTypeHexUInt64{"Address"}}},

        {LogId::CyclicReceiveCallback_unsubscribe, "VID: CyclicReceiveCallback::unsubscribe"},

        {LogId::LdtControl_cyclicDataReceiveRequest, "VID: LdtControl::cyclicDataReceiveRequest"},

        {LogId::LdtControl_cyclicDataReceiveRequest_result,
         "VID: LdtControl::cyclicDataReceiveRequest: Result: %s",
         {DisplayTypeString{1024, "Result"}}},

        {LogId::LdtControl_cyclicDataReceiveStopNotify,
         "VID: LdtControl::cyclicDataReceiveStopNotify: Cmd: %x, SubCmd: %x",
         {DisplayTypeHexUInt8{"Cmd"}, DisplayTypeHexUInt8{"SubCmd"}}},

        {LogId::CyclicReceiveCallback_subscribeEventListener,
         "VID: CyclicReceiveCallback::subscribeILdtEventListener: Subscribed"},

        {LogId::CyclicReceiveCallback_unsubscribeEventListener,
         "VID: CyclicReceiveCallback::unsubscribeILdtEventListener"},

        {LogId::CyclicDataLogger_logCyclicData,
         "VID: RawCyclicData:: %s",
         {DisplayTypeString{128, "data"}}},

        {LogId::CyclicDataLogger_logCyclicDataFail,
         "VID: RawCyclicData::Can not process next lines."},

        {LogId::CyclicDataUpdater_stateChangeNotification,
         "VID: CyclicDataUpdater::stateChangeNotification: %s",
         {DisplayTypeString{1024, "state"}}},

        {LogId::CyclicDataUpdater_unsupportedByteOrderForSignalWithName,
         "VID: CyclicDataUpdater::stateChangeNotification: Unsupported byte order for signal with "
         "name: '%s'",
         {DisplayTypeString{128, "SignalName"}}},

        {LogId::DosMeasurementDecorator_process_requestKeyNotInConfig,
         "VID: DosMeasurementDecorator::process: Request from client: %d. Request key not present "
         "in dosConfig. Key: %s",
         {DisplayTypeDecInt32{"ClientId"}, DisplayTypeString{1024, "Key"}}},

        {LogId::DosMeasurementDecorator_process_maxCounterReached,
         "VID: DosMeasurementDecorator::process: ClientId: %d; DosMeasurement  "
         "counter is "
         "overflow. all next SetRequests will not be processed until receive AppRestart. Key: %s",
         {DisplayTypeDecInt32{"ClientId"}, DisplayTypeDecInt32{"FrameId"},
          DisplayTypeString{1024, "Key"}}},

        {LogId::DosMeasurementDecorator_onAppRestart, "VID: DosMeasurementDecorator::onAppRestart"},

        {LogId::DosMeasurementDecorator_onAppResume, "VID: DosMeasurementDecorator::onAppResume"},

        {LogId::DosMeasurementDecorator_onAppStartColdboot_method_is_not_implemented,
         "VID: DosMeasurementDecorator::onAppStartColdboot: method is not implemented"},

        {LogId::DosMeasurementDecorator_onAppStartNa_method_is_not_implemented,
         "VID: DosMeasurementDecorator::onAppStartNa: method is not implemented"},

        {LogId::DosMeasurementDecorator_onAppStop_method_is_not_implemented,
         "VID: DosMeasurementDecorator::onAppStop: method is not implemented"},

        {LogId::ChangeMessageSender_getMessage_ChangeMessageProvider_is_not_set,
         "VID: ChangeMessageSender::getMessage: ChangeMessageProvider is not set"},

        {LogId::ChangeMessageSender_notifyListener_ChangeMessageSenderListener_is_not_set,
         "VID: ChangeMessageSender::notifyListener: ChangeMessageSenderListener is not set"},

        {LogId::CpuComChangeSender_sendDataToCpuCom,
         "VID: CpuComChangeSender: Send to CpuCom command [%x : %x] with data: %s",
         {DisplayTypeHexUInt8{"Command"}, DisplayTypeHexUInt8{"SubCommand"},
          DisplayTypeString{1024, "Data"}}},

        {LogId::CpuComChangeSender_nullptrCpuCom,
         "VID: CpuComChangeSender: CpuCom instance is nullptr"},

        {LogId::LdtConfigProvider_LdtConfigProvider_cantLoadConfig,
         "VID: LdtConfigProvider: Config provider return nullptr config."},

        {LogId::LdtConfigProvider_LdtConfigProvider_configs,
         "VID: LdtConfigProvider: Cyclic data size: %d, Cyclic data period: %d",
         {DisplayTypeDecInt32{"DataSize"}, DisplayTypeDecInt32{"Period"}}},

        {LogId::SCRR_subscribe_success,
         "VID: SettingChangeResponseReceiver: Listener subscribed successfully: 0x%lx",
         {DisplayTypeHexUInt64{"Address"}}},

        {LogId::SCRR_subscribe_fail,
         "VID: SettingChangeResponseReceiver: Listener subscription failed"},

        {LogId::SCRR_unsubscribe_success,
         "VID: SettingChangeResponseReceiver: Listener unsubscribed successfully: 0x%lx",
         {DisplayTypeHexUInt64{"Address"}}},

        {LogId::SCRR_unsubscribe_fail,
         "VID: SettingChangeResponseReceiver: Listener unsubscription failed"},

        {LogId::SCRR_onReceiveCmd_data,
         "VID: SettingChangeResponseReceiver: Receive command: %02x:%02x; Data: %s.",
         {DisplayTypeHexUInt8{"Command"}, DisplayTypeHexUInt8{"SubCommand"},
          DisplayTypeString{1024, "Data"}}},

        {LogId::SCRR_onReceiveCmd_null_ptr,
         "VID: SettingChangeResponseReceiver: Listener is empty"},

        {LogId::SCRR_onReceiveCmd_wrong_status,
         "VID: SettingChangeResponseReceiver: wrong status received"},

        {LogId::SCRR_response_sent, "VID: SettingChangeResponseReceiver: Response sent"},

        {LogId::SCRR_onReceiveCmd_empty_data,
         "VID: SettingChangeResponseReceiver: array with data has size < 2"},

        {LogId::SCRR_onReceiveCmd_data_size_less_4,
         "VID: SettingChangeResponseReceiver: array with data has size < 4"},

        {LogId::SCRR_onReceiveCmd_data_no_pair,
         "VID: SettingChangeResponseReceiver: one of SignalIDs does not have a pair"},

        {LogId::SCRR_onReceiveCmd_SUCCESS_incorrect_data,
         "VID: SettingChangeResponseReceiver: the response with ErrorInfo = SUCCESS has redundant "
         "data"},

        {LogId::SCRR_onReceiveCmd_wrong_command,
         "VID: SettingChangeResponseReceiver: Wrong command received. Rejecting the command."},

        {LogId::ClientSetResponseSender_unknownSequenceId,
         "VID: ClientSetResponseSender: unknown sequence id in onReceiveResponse(): %d",
         {DisplayTypeDecUInt8{"DataSize"}}},

        {LogId::VehicleModelProvider_architecture,
         "VID: ClientSetResponseSender: VEHICLE_MODEL = %s",
         {DisplayTypeString{1024, "VEHICLE_MODEL"}}},

        {LogId::VehicleModelProvider_getVehicleModel_Cannot_read_CAN_Arch,
         "VID: VehicleModelProvider::getVehicleModel: Failed to read CAN architecture from Vehicle "
         "Config"},

        {LogId::RawConfigProvider_load_LoadedConfigsFromInternalStorage,
         "VID: RawConfigProvider: loaded configs from internal storage"},

        {LogId::RawConfigProvider_load_LoadedDefaultConfigs,
         "VID: RawConfigProvider: loaded default configs"},

        {LogId::ConfigProvider_loadDummy_all_configs_fail,
         "VID: ConfigProvider: loading dummy config failed"},

        {LogId::FileLoader_getFileContent_LoadDataFromFile,
         "VID: FileLoader::getFileContent: Load content from file: %s",
         {DisplayTypeString{1024, "FILE_PATH"}}},

        {LogId::FileLoader_getFileContent_Cannot_open_file,
         "VID: FileLoader::getFileContent: Can't open file: %s",
         {DisplayTypeString{1024, "FILE_PATH"}}},

        {LogId::SelfRebootRequester_requestSelfReboot,
         "VID: SelfRebootRequester::requestSelfReboot:"},

        {LogId::SelfRebootRequester_requestSelfReboot_CpuCom_is_not_initialized,
         "VID: SelfRebootRequester::requestSelfReboot: CpuCom is not initialized"},

        {LogId::WaitLdtRecovery_enter_fail_threshold_reached_LdtRecoveryCounter,
         "VID: WaitLdtRecovery::enter: fail threshold reached, LdtRecoveryCounter '%d'",
         {DisplayTypeDecInt32{"LdtRecoveryCounter"}}},

        {LogId::FreeSequenceNumberChecker_cant_process_no_free_sequence_number_request_id,
         "VID: FreeSequenceNumberChecker::process: Can't process, no free sequence number, "
         "request id '%d'",
         {DisplayTypeDecInt32{"requestId"}}},

        {LogId::
             NoResponseTimeoutHandler_operator_call_No_response_for_set_request_msg_sequence_number,
         "VID: NoResponseTimeoutHandler::operator(): No response for set request msg, sequence "
         "number '%d'",
         {DisplayTypeDecInt32{"sequenceNumber"}}},

        {LogId::SeqenceNumberGenerator_releaseNumber_Incorrect_number,
         "VID: SequenceNumberGenerator::releaseNumber: Incorrect number"},

        {LogId::SeqenceNumberGenerator_releaseNumber_Number_is_out_of_range,
         "VID: SequenceNumberGenerator::releaseNumber: Number [%d] is out of range",
         {DisplayTypeDecUInt8{"Number"}}},

        {LogId::
             ChangeRequestMsgResponseProcessor_onReceiveResponse_failed_more_than_requesting_reboot,
         "VID: ChangeRequestMsgResponseProcessor::onReceiveResponse: Msg failed more than '%d' "
         "times, seq number '%d', requesting self reboot",
         {DisplayTypeDecInt32{"mMaxSendingAttempts"}, DisplayTypeDecInt32{"seqNumber"}}},

        {LogId::ChangeRequestMsgResponseProcessor_onReceiveResponse_Cant_get_msg_by_sequence_number,
         "VID: ChangeRequestMsgResponseProcessor::onReceiveResponse: Can't get msg by sequence "
         "number '%d'",
         {DisplayTypeDecInt32{"sequence number"}}},

        {LogId::ChangeRequestMsgResponseProcessor_onReceiveResponse_resp_status_FAILURE_msg_sn,
         "VID: ChangeRequestMsgResponseProcessor::onReceiveResponse: response status FAILURE, msg "
         "sequence number '%d'",
         {DisplayTypeDecInt32{"sequence number"}}},

        {LogId::SentMsgsAwaitingResponse_addChangeRequestMsg_Msg_is_already_present_sequence_number,
         "VID: SentMsgsAwaitingResponse::addChangeRequestMsg: Msg is already present, sequence "
         "number '%d'",
         {DisplayTypeDecInt32{"sequence number"}}},

        {LogId::SentMsgsAwaitingResponse_addChangeRequestMsg_Msg_is_nullptr,
         "VID: SentMsgsAwaitingResponse::addChangeRequestMsg: Msg is nullptr"},

        {LogId::CyclicNotificatorSender_sendChange_converted_data_has_zero_size,
         "VID: CyclicNotificatorSender::sendChange: Converted data has '0' size."},

        {LogId::ReceivedMsgsAwaitingSending_addChangeRequestMsg_Msg_is_nullptr,
         "VID: ReceivedMsgsAwaitingSending::addChangeRequestMsg: Msg is nullptr"},

        {LogId::
             ReceivedMsgsAwaitingSending_addChangeRequestMsg_Msg_is_already_present_sequence_number,
         "VID: ReceivedMsgsAwaitingSending::addChangeRequestMsg: Msg is already present, sequence "
         "number '%d'",
         {DisplayTypeDecInt32{"sequence number"}}},

        {LogId::RxDataToIntConvertor_convert_canSignalConfigDoesNotContainSignalWithName,
         "RxDataToIntConvertor::convert: CanSignalConfig doesn't contain signal with name: %s",
         {DisplayTypeString{1024, "SignalName"}}},

        {LogId::RxDataToIntConvertor_convert_invalidSourceDataSize_ShouldBeInRange1_4ActualIs,
         "RxDataToIntConvertor::convert: Invalid source data size. Data size should be in "
         "range [1..4]. Actual size is: %ld",
         {DisplayTypeDecUInt64{"ActualSize"}}},

        {LogId::TxDataFromIntConvertor_convert_invalid_data_size,
         "VID: TxDataFromIntConvertor::convert: Invalid data size. Must be 4 bytes"},

        {LogId::TxDataFromIntConvertor_convert_Signal_not_found,
         "VID: TxDataFromIntConvertor::convert: Signal not found in CAN signal config file"},

        {LogId::TxDataFromIntConvertor_convert_Incorrect_config_data,
         "VID: TxDataFromIntConvertor::convert: Incorrect config data"},

        {LogId::InfoDataRequestDenied_enter_Receive_Vehicle_Info_State_Data_request_failed_times,
         "VID: InfoDataRequestDenied::enter: Receive Vehicle Info State Data request failed '%d' "
         "times",
         {DisplayTypeDecInt32{"number of fails"}}},

        {LogId::ChangeMessageBuilder_build_Cant_get_a_valid_sequenceNumber,
         "VID: ChangeMessageBuilder::build: Can't get a valid sequenceNumber"},

        {LogId::CanSignalRangeCheckerFloat_wrongType,
         "VID: CanSignalRangeCheckerFloat::validate: Requested validation for non-float type '%s'",
         {DisplayTypeString{128, "type"}}},

        {LogId::CanSignalRangeCheckerFloat_outOfRange,
         "VID: CanSignalRangeCheckerFloat::validate: '%.4f' is out of range [%.4f, %.4f] for key "
         "'%s'",
         {DisplayTypeFloat{"value"}, DisplayTypeFloat{"min"}, DisplayTypeFloat{"max"},
          DisplayTypeString{128, "key"}}},

        {LogId::CanSignalRangeCheckerFloat_cannotUnpack,
         "VID: CanSignalRangeCheckerFloat::validate: Received wrong float value '%s'",
         {DisplayTypeString{128, "msg"}}},

        {LogId::CanSignalRangeCheckerRaw_wrongType,
         "VID: CanSignalRangeCheckerRaw::validate: Requested validation for wrong type '%s'",
         {DisplayTypeString{128, "type"}}},

        {LogId::CanSignalRangeCheckerInt_type_invalid,
         "VID: CanSignalRangeCheckerInt::validate: Instead of TYPE_INT get '%s'",
         {DisplayTypeString{128, "ParamType"}}},

        {LogId::CanSignalRangeCheckerInt_data_invalid_size,
         "VID: CanSignalRangeCheckerInt::validate: Invalid size of data: %d. Need 4. Key is: '%s'",
         {DisplayTypeDecInt32{"Size"}, DisplayTypeString{128, "Key"}}},

        {LogId::CanSignalRangeCheckerInt_invalid_value,
         "VID: CanSignalRangeCheckerInt::validate: Value out of range: %d (Min: %d, Max: %d). Key "
         "is: %s",
         {DisplayTypeDecInt32{"Value"}, DisplayTypeDecInt32{"Min"}, DisplayTypeDecInt32{"Max"},
          DisplayTypeString{128, "Key"}}},

        {LogId::CanSignalRangeCheckerInt64_type_invalid,
         "VID: CanSignalRangeCheckerInt64::validate: Instead of TYPE_INT64 get '%s'",
         {DisplayTypeString{128, "ParamType"}}},

        {LogId::CanSignalRangeCheckerInt64_data_invalid_size,
         "VID: CanSignalRangeCheckerInt64::validate: Invalid size of data: %d. Need 8. Key is: "
         "'%s'",
         {DisplayTypeDecInt32{"Size"}, DisplayTypeString{128, "Key"}}},

        {LogId::CanSignalRangeCheckerInt64_invalid_value,
         "VID: CanSignalRangeCheckerInt64::validate: Value out of range: %d (Min: %d, Max: %d). "
         "Key "
         "is: %s",
         {DisplayTypeDecInt64{"Value"}, DisplayTypeDecInt64{"Min"}, DisplayTypeDecInt64{"Max"},
          DisplayTypeString{128, "Key"}}},

        {LogId::CanSignalRangeChecker_process_Key_not_found_in_config,
         "VID: CanSignalRangeChecker::process: Key not found in config. client id '%d', key: '%s'",
         {DisplayTypeDecInt32{"ClientId"}, DisplayTypeString{1024, "Key"}}},

        {LogId::CanSignalRangeChecker_CanSignalRangeCheckerForType_is_missing,
         "VID: CanSignalRangeChecker::isValueValid: No checker to process type '%s'",
         {DisplayTypeString{1024, "request type"}}},

        {LogId::CyclicConfigProvider_ctor_Config_is_null,
         "VID: CyclicConfigProvider::ctor: Loaded config is null"},

        {LogId::CanSignalConfigProvider_ctor_Signals_not_configured,
         "VID: CanSignalConfigProvider::ctor: Signals not configured"},

        {LogId::RxDataToInt64Converter_isDataSizeValid_Invalid_data_size,
         "VID: RxDataToInt64Converter::isDataSizeValid: Invalid data size, '%u'",
         {DisplayTypeDecUInt32{"dataSize"}}},

        {LogId::RxDataToInt64Converter_getCyclicSignalConfigs_No_cyclic_signal_configs,
         "VID: RxDataToInt64Converter::getCyclicSignalConfigs: No cyclic signal configs"},

        {LogId::RxDataToInt64Converter_getSignalConfig_Signal_config_not_found,
         "VID: RxDataToInt64Converter::getSignalConfig: Cyclic signal config not found"},

        {LogId::RxDataToInt64Converter_unpackFromByteArr_Cant_unpack,
         "VID: RxDataToInt64Converter::unpackFromByteArr: Cant unpack"},

        {LogId::TxDataFromInt64Converter_isDataSizeValid_Invalid_data_size,
         "VID: TxDataFromInt64Converter::isDataSizeValid: Invalid data size, '%u'",
         {DisplayTypeDecUInt32{"dataSize"}}},

        {LogId::TxDataFromInt64Converter_getSignalConfig_Signal_config_not_found,
         "VID: TxDataFromInt64Converter::getSignalConfig: Signal config not found"},

        {LogId::TxDataFromInt64Converter_unpackFromByteArr_Cant_unpack,
         "VID: TxDataFromInt64Converter::unpackFromByteArr: Cant unpack"},

        {LogId::BigEndianExtractor_cant_extract_param_config_error,
         "VID: BigEndianExtractor::extract: Can't extract param: '%s'. Config error.",
         {DisplayTypeString{1024, "Param"}}},

        {LogId::BigEndianExtractor_extract_Index_is_out_of_range,
         "VID: BigEndianExtractor::extract: Index [%d] is out of range",
         {DisplayTypeDecUInt64{"Index"}}},

        {LogId::LittleEndianExtractor_cant_extract_param_config_error,
         "VID: LittleEndianExtractor::extract: Can't extract param: '%s'. Config error.",
         {DisplayTypeString{1024, "Param"}}},

        {LogId::LittleEndianExtractor_extract_Index_is_out_of_range,
         "VID: LittleEndianExtractor::extract: Index [%d] is out of range",
         {DisplayTypeDecUInt64{"Index"}}},

        {LogId::JsonCyclicConfigParser_parseSignals_unknown_byte_order_for_signal,
         "VID: JsonCyclicConfigParser::parseSignals: Unknown byte order '%d' for signal '%s'.",
         {DisplayTypeDecInt32{"ByteOrder"}, DisplayTypeString{1024, "Signal"}}},

        {LogId::JsonCyclicConfigParser_parse_frames_not_found,
         "VID: JsonCyclicConfigParser::parse: Field \"frames\" is not found"},

        {LogId::JsonCyclicConfigParser_parse_parsing_failed,
         "VID: JsonCyclicConfigParser::parse: %s",
         {DisplayTypeString{1024, "Errors"}}},

        {LogId::CyclicParamExtractor_addExtractor_cant_add_nullptr_extractor_for_byteorder,
         "VID: CyclicParamExtractor::addExtractor: Can't add nullptr extractor for '%d' byte "
         "order",
         {DisplayTypeDecInt32{"ByteOrder"}}},

        {LogId::CyclicParamExtractor_extract_cant_find_extractor_for_param_with_byte_order,
         "VID: CyclicParamExtractor::extract: Can't find extractor for param '%s' with '%d' byte "
         "order.",
         {DisplayTypeString{1024, "Signal"}, DisplayTypeDecInt32{"ByteOrder"}}},

        {LogId::CanFrameConfigParser_parseJson_frames_not_found,
         "VID: CanFrameConfigParser::parseJson: Field \"frames\" is not found"},

        {LogId::CanFrameConfigParser_parseJson_parsing_failed,
         "VID: CanFrameConfigParser::parseJson: %s",
         {DisplayTypeString{1024, "Errors"}}},

        {LogId::DataContainer_update_different_data_size,
         "VID: DataContainer::update: Data update size different from contained"},

        {LogId::DataContainer_getValue_key_not_found,
         "VID: DataContainer::getValue: No data for key %s, use isKeyExist() first",
         {DisplayTypeString{1024, "key"}}},

        {LogId::FnumStorage_read_errorOpenFile,
         "VID: FnumStorage::read: error open file. Errno: %d, msg: %s ",
         {DisplayTypeDecInt32{"errno"}, {DisplayTypeString{124, "msg"}}}},

        {LogId::FnumStorage_read_fileIsEmpty, "VID: FnumStorage::read: File is empty."},

        {LogId::FnumStorage_write_errorOpenFile,
         "VID: FnumStorage::write: error open file. Errno: %d, msg: %s ",
         {DisplayTypeDecInt32{"errno"}, {DisplayTypeString{124, "msg"}}}},

        {LogId::ConfigPathProvider_getRxConfigPath,
         "VID: ConfigPathProvider::getRxConfigPath: RX config path: '%s'\n",
         {DisplayTypeString{1024, "path"}}},

        {LogId::ConfigPathProvider_getTxConfigPath,
         "VID: ConfigPathProvider::getTxConfigPath: TX config path: '%s'\n",
         {DisplayTypeString{1024, "path"}}},

        {LogId::FnumConfigPathProvider_getRxConfigPath,
         "VID: FnumConfigPathProvider::getRxConfigPath: RX config path: '%s'\n",
         {DisplayTypeString{1024, "path"}}},

        {LogId::FnumConfigPathProvider_getTxConfigPath,
         "VID: FnumConfigPathProvider::getTxConfigPath: TX config path: '%s'\n",
         {DisplayTypeString{1024, "path"}}},

        {LogId::VehicleModelConfigPathProvider_getRxConfigPath,
         "VID: VehicleModelConfigPathProvider::getRxConfigPath: RX config path: '%s'\n",
         {DisplayTypeString{1024, "path"}}},

        {LogId::VehicleModelConfigPathProvider_getTxConfigPath,
         "VID: VehicleModelConfigPathProvider::getTxConfigPath: TX config path: '%s'\n",
         {DisplayTypeString{1024, "path"}}},

        {LogId::VehicleLineConfigPathProvider_getRxConfigPath,
         "VID: VehicleLineConfigPathProvider::getRxConfigPath: RX config path: '%s'\n",
         {DisplayTypeString{1024, "path"}}},

        {LogId::VehicleLineConfigPathProvider_getTxConfigPath,
         "VID: VehicleLineConfigPathProvider::getTxConfigPath: TX config path: '%s'\n",
         {DisplayTypeString{1024, "path"}}},

        {LogId::PnetVehicleLineConfigPathProvider_getRxConfigPath,
         "VID: PnetVehicleLineConfigPathProvider::getRxConfigPath: RX config path: '%s'\n",
         {DisplayTypeString{1024, "path"}}},

        {LogId::PnetVehicleLineConfigPathProvider_getTxConfigPath,
         "VID: PnetVehicleLineConfigPathProvider::getTxConfigPath: TX config path: '%s'\n",
         {DisplayTypeString{1024, "path"}}},

        {LogId::ConfigPathProviderFactory_makeConfigPathProvider_InvalidId,
         "VID: ConfigPathProviderFactory::makeConfigPathProvider: invalid provider id: '%d'\n",
         {DisplayTypeDecInt32{"id"}}},

        {LogId::VehicleLineProvider_getVehicleLine,
         "VID: VehicleLineProvider::getVehicleLine: Vehicle Line: '%s'\n",
         {DisplayTypeString{1024, "vehicle_line"}}},

        {LogId::VehicleLineProvider_getPnetVehicleLine,
         "VID: VehicleLineProvider::getPnetVehicleLine: PNET Vehicle Line: '%s'\n",
         {DisplayTypeString{1024, "vehicle_line"}}},

        {LogId::VehicleLineConfStateChecker_isValidVehicleLineConfig,
         "VID: VehicleLineConfStateChecker::isValidVehicleLineConfig: '%d'\n",
         {DisplayTypeBool{"valid"}}},

        {LogId::VehicleLineConfStateChecker_isValidPnetVehicleLineConfig,
         "VID: VehicleLineConfStateChecker::isValidPnetVehicleLineConfig: '%d'\n",
         {DisplayTypeBool{"valid"}}},

        {LogId::InitiatingInfoDataReceive_enter_fail_threshold,
         "VID: InitiatingInfoDataReceive::onTimeout: failThreshold '%d' reached, no "
         "vehicleInfoStateDataResponse received.",
         {DisplayTypeDecInt32{"failThreshold"}}},

        {LogId::ConfigStateMachine_enter,
         "VID: ConfigStateMachine::enter: enter in state '%s'\n",
         {DisplayTypeString{1024, "state"}}},

        {LogId::ConfigStateMachine_exit,
         "VID: ConfigStateMachine::exit: exit from state '%s'\n",
         {DisplayTypeString{1024, "state"}}},

        {LogId::ConfigStateMachine_timeout,
         "VID: ConfigStateMachine::onTimeout: timeout in state '%s'\n",
         {DisplayTypeString{1024, "state"}}},

        {LogId::LoadingByCyclicData_enter_NewProxyConfigRequested,
         "VID: LoadingByCyclicData::enter: New proxy config requested '%s'\n",
         {DisplayTypeString{1024, "configId"}}},

        {LogId::LoadingByCyclicData_enter_ProxyConfigIdUpdated,
         "VID: LoadingByCyclicData::enter: proxy config id is updated to '%s'\n",
         {DisplayTypeString{1024, "configId"}}},

        {LogId::LoadingBySavedFnum_enter_LoadedFnum,
         "VID: LoadingBySavedFnum::enter: loaded FNum: '%s'\n",
         {DisplayTypeString{1024, "FNum"}}},

        {LogId::ConfigStatesFactory_makeConfigState_invalidStateRequested,
         "VID: ConfigStatesFactory::makeConfigState: invalid state id requested: '%d'\n",
         {DisplayTypeDecInt32{"id"}}},

        {LogId::ConfigStatusProcessor_notify_listener,
         "VID: ConfigStatusProcessor: onConfigUpdated: notify listener."},

        {LogId::ConfigStatusProcessor_listener_is_null,
         "VID: ConfigStatusProcessor: onConfigUpdated: listener is null."},

        {LogId::ConfigStatusProcessor_listener_exist,
         "VID: ConfigStatusProcessor: register listener failed - listener already exist."},

        {LogId::TimerCtrl_startTimer_already_started,
         "VID: TimerCtrl::startTimer: timer already started: %s",
         {DisplayTypeString{1024, "TimerId"}}},

    };

    InitializeFunctionID(LogFuncId::VID, vehicleInfoDaemonLogMessages);

    const LogMessageFormats vehicleInfoDaemonErrorLogMessages{
        {LogId::StartupStateMachine_setState_Invalid_new_state,
         "VID: StartupStateMachine::setState: Invalid new state"},

        {LogId::InitiatingInfoDataReceive_enter_fail_threshold,
         "VID: InitiatingInfoDataReceive::onTimeout: failThreshold '%d' reached, no "
         "vehicleInfoStateDataResponse received.",
         {DisplayTypeDecInt32{"failThreshold"}}},

        {LogId::JsonCyclicConfigParser_parse_frames_not_found,
         "VID: JsonCyclicConfigParser::parse: Field \"frames\" is not found"},

        {LogId::InfoDataRequestDenied_enter_Receive_Vehicle_Info_State_Data_request_failed_times,
         "VID: InfoDataRequestDenied::enter: Receive Vehicle Info State Data request failed '%d' "
         "times",
         {DisplayTypeDecInt32{"number of fails"}}},

        {LogId::JsonCyclicConfigParser_parse_parsing_failed,
         "VID: JsonCyclicConfigParser::parse: %s",
         {DisplayTypeString{1024, "Errors"}}},

        {LogId::ConfigStatesFactory_makeConfigState_invalidStateRequested,
         "VID: ConfigStatesFactory::makeConfigState: invalid state id requested: '%d'\n",
         {DisplayTypeDecInt32{"id"}}},

        {LogId::ConfigStateMachine_enter,
         "VID: ConfigStateMachine::enter: enter in state '%s'\n",
         {DisplayTypeString{1024, "state"}}},

        {LogId::ConfigStateMachine_config_loading_failed,
         "VID: ConfigStateMachine::failed to load config file."},

        {LogId::CanFrameConfigParser_parseJson_frames_not_found,
         "VID: CanFrameConfigParser::parseJson: Field \"frames\" is not found"},

        {LogId::CanFrameConfigParser_parseJson_parsing_failed,
         "VID: CanFrameConfigParser::parseJson: %s",
         {DisplayTypeString{1024, "Errors"}}},

        {LogId::FileLoader_getFileContent_Cannot_open_file,
         "VID: FileLoader::getFileContent: Can't open file: %s",
         {DisplayTypeString{1024, "FILE_PATH"}}},

        {LogId::ConfigPathProviderFactory_makeConfigPathProvider_InvalidId,
         "VID: ConfigPathProviderFactory::makeConfigPathProvider: invalid provider id: '%d'\n",
         {DisplayTypeDecInt32{"id"}}},

        {LogId::CanSignalConfigProvider_ctor_Signals_not_configured,
         "VID: CanSignalConfigProvider::ctor: Signals not configured"},

        {LogId::CyclicConfigProvider_ctor_Config_is_null,
         "VID: CyclicConfigProvider::ctor: Loaded config is null"},

        {LogId::VehicleModelProvider_getVehicleModel_Cannot_read_CAN_Arch,
         "VID: VehicleModelProvider::getVehicleModel: Failed to read CAN architecture from Vehicle "
         "Config"},

        {LogId::DataContainer_update_different_data_size,
         "VID: DataContainer::update: Data update size different from contained"},

        {LogId::DataContainer_getValue_key_not_found,
         "VID: DataContainer::getValue: No data for key %s, use isKeyExist() first",
         {DisplayTypeString{1024, "key"}}},
    };

    InitializeFunctionID(LogFuncId::VID_ERROR, vehicleInfoDaemonErrorLogMessages);
}

void TerminateVehicleInfoDaemonLogMessages()
{
    using ::com::mitsubishielectric::ahu::common::TerminateFunctionID;
    TerminateFunctionID(LogFuncId::VID);
    TerminateFunctionID(LogFuncId::VID_ERROR);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

// LCOV_EXCL_STOP
