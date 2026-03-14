/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// LCOV_EXCL_START
// This is excluded from a unit test coverage report because this needed solely for logging purposes
// and has no logic.

#include "libVehicleInfoLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {

void InitializeLibVehicleInfoLogMessages()
{
    using namespace ::com::mitsubishielectric::ahu::common;

    const LogMessageFormats libVehicleInfoLogMessages = {
        //{LogId::debug_str, "VIL: [DEBUG] '%s'", {DisplayTypeString{1024, "debug string"}}},

        {LogId::ChangeNotificationProcessor_operatorCall_notificatorNotSet,
         "VIL: ChangeNotificationProcessor::operator(): notificator for requested type not found: "
         "%d",
         {DisplayTypeDecInt32{"Type"}}},

        {LogId::ChangeNotificatorRaw_invalidListener,
         "VIL: ChangeNotificatorRaw::notifyChange: Attempt to notify nonexistent listener"},

        {LogId::ChangeNotificatorRaw_notifyChange_invalid_name,
         "VIL: ChangeNotificatorRaw::notifyChange: invalid signal name '%s'",
         {DisplayTypeString{1024, "Signal name"}}},

        {LogId::ChangeNotificatorRaw_notifyChange_notify_change,
         "VIL: ChangeNotificatorRaw::notifyChange: notify change paramNameValue '%s'",
         {DisplayTypeString{1024, "paramNameValue"}}},

        {LogId::ChangeNotificatorInt_invalidListener,
         "VIL: ChangeNotificatorInt::notifyChange: Attempt to notify nonexistent listener"},

        {LogId::ChangeNotificatorInt_notifyChange_dataConversionFailed,
         "VIL: ChangeNotificatorInt::notifyChange: Failed to convert data to int value"},

        {LogId::ChangeNotificatorInt_notifyChange_invalid_name,
         "VIL: ChangeNotificatorInt::notifyChange: invalid signal name '%s'",
         {DisplayTypeString{1024, "Signal name"}}},

        {LogId::ChangeNotificatorInt_notifyChange_notify_change,
         "VIL: ChangeNotificatorInt::notifyChange: notify change paramNameValue '%s'",
         {DisplayTypeString{1024, "paramNameValue"}}},

        {LogId::ChangeNotificatorInt64_invalidListener,
         "VIL: ChangeNotificatorInt64::notifyChange: Attempt to notify nonexistent listener"},

        {LogId::ChangeNotificatorInt64_notifyChange_dataConversionFailed,
         "VIL: ChangeNotificatorInt64::notifyChange: Failed to convert data to 64 bit int value"},

        {LogId::ChangeNotificatorInt64_notifyChange_invalid_name,
         "VIL: ChangeNotificatorInt64::notifyChange: invalid signal name '%s'",
         {DisplayTypeString{1024, "Signal name"}}},

        {LogId::ChangeNotificatorInt64_notifyChange_notify_change,
         "VIL: ChangeNotificatorInt64::notifyChange: notify change paramNameValue '%s'",
         {DisplayTypeString{1024, "paramNameValue"}}},

        {LogId::ChangeNotificatorFloat_invalidListener,
         "VIL: ChangeNotificatorFloat::notifyChange: Attempt to notify nonexistent listener"},

        {LogId::ChangeNotificatorFloat_notifyChange_dataConversionFailed,
         "VIL: ChangeNotificatorFloat::notifyChange: Failed to convert data to float value"},

        {LogId::ChangeNotificatorFloat_notifyChange_invalid_name,
         "VIL: ChangeNotificatorFloat::notifyChange: invalid signal name '%s'",
         {DisplayTypeString{1024, "Signal name"}}},

        {LogId::ChangeNotificatorFloat_notifyChange_notify_change,
         "VIL: ChangeNotificatorFloat::notifyChange: notify change paramNameValue '%s'",
         {DisplayTypeString{1024, "paramNameValue"}}},

        {LogId::ChangeNotificationReceiver_invalidMessageType,
         "VIL: ChangeNotificationReceiver::onReceive: invalid message type: %d",
         {DisplayTypeDecInt32{"Type"}}},

        {LogId::GetResponseReceiver_invalidMessageType,
         "VIL: GetResponseReceiver::onReceive: Invalid message type: %d",
         {DisplayTypeDecInt32{"Type"}}},

        {LogId::GetResponseReceiver_requestIdNotFound,
         "VIL: GetResponseReceiver::handleResponse: Request id not found: %d",
         {DisplayTypeDecInt32{"Type"}}},

        {LogId::GetResponseReceiver_daemonResponseTimeout,
         "VIL: GetResponseReceiver::getResult: Daemon response timeout"},

        {LogId::SetResponseReceiver_invalidMessageType,
         "VIL: SetResponseReceiver::onReceive: Invalid message type: %d",
         {DisplayTypeDecInt32{"Type"}}},

        {LogId::SetResponseReceiver_requestIdNotFound,
         "VIL: SetResponseReceiver::handleResponse: Request id not found: %d",
         {DisplayTypeDecInt32{"Type"}}},

        {LogId::SetResponseReceiver_daemonResponseTimeout,
         "VIL: SetResponseReceiver::getResult: Daemon response timeout"},

        {LogId::IVehicleInfoClient_create, "VIL: IVehicleInfoClient::create"},

        {LogId::VehicleInfoClient_get_As_byte_array,
         "VIL: VehicleInfoClient::get: As byte array, Name: '%s'",
         {DisplayTypeString{1024, "Name"}}},

        {LogId::VehicleInfoClient_get_As_int32_t,
         "VIL: VehicleInfoClient::get: As int32_t, Name: '%s'",
         {DisplayTypeString{1024, "Name"}}},

        {LogId::VehicleInfoClient_get_As_int64_t,
         "VIL: VehicleInfoClient::get: As int64_t, Name: '%s'",
         {DisplayTypeString{1024, "Name"}}},

        {LogId::VehicleInfoClient_get_As_float,
         "VIL: VehicleInfoClient::get: As float, Name: '%s'",
         {DisplayTypeString{1024, "Name"}}},

        {LogId::VehicleInfoClient_registerNotificationListener,
         "VIL: VehicleInfoClient::registerNotificationListener"},

        {LogId::VehicleInfoClient_set_As_byte_array,
         "VIL: VehicleInfoClient::set: As byte array, Name: '%s'",
         {DisplayTypeString{1024, "Name"}}},

        {LogId::VehicleInfoClient_set_As_int32_t,
         "VIL: VehicleInfoClient::set: As int32_t, Name: '%s'",
         {DisplayTypeString{1024, "Name"}}},

        {LogId::VehicleInfoClient_set_As_int64_t,
         "VIL: VehicleInfoClient::set: As int64_t, Name: '%s'",
         {DisplayTypeString{1024, "Name"}}},

        {LogId::VehicleInfoClient_set_As_float,
         "VIL: VehicleInfoClient::set: As float, Name: '%s'",
         {DisplayTypeString{1024, "Name"}}},

        {LogId::VehicleInfoClient_subscribe_As_byte_array,
         "VIL: VehicleInfoClient::subscribe: As byte array, Name: '%s'",
         {DisplayTypeString{1024, "Name"}}},

        {LogId::VehicleInfoClient_subscribe_As_int32_t,
         "VIL: VehicleInfoClient::subscribe: As int32_t, Name: '%s'",
         {DisplayTypeString{1024, "Name"}}},

        {LogId::VehicleInfoClient_subscribe_As_int64_t,
         "VIL: VehicleInfoClient::subscribe: As int64_t, Name: '%s'",
         {DisplayTypeString{1024, "Name"}}},

        {LogId::VehicleInfoClient_subscribe_As_float,
         "VIL: VehicleInfoClient::subscribe: As float, Name: '%s'",
         {DisplayTypeString{1024, "Name"}}},

        {LogId::VehicleInfoClient_unsubscribe_As_byte_array,
         "VIL: VehicleInfoClient::unsubscribe: As byte array, Name: '%s'",
         {DisplayTypeString{1024, "Name"}}},

        {LogId::VehicleInfoClient_unsubscribe_As_int32_t,
         "VIL: VehicleInfoClient::unsubscribe: As int32_t, Name: '%s'",
         {DisplayTypeString{1024, "Name"}}},

        {LogId::VehicleInfoClient_unsubscribe_As_int64_t,
         "VIL: VehicleInfoClient::unsubscribe: As int64_t, Name: '%s'",
         {DisplayTypeString{1024, "Name"}}},

        {LogId::VehicleInfoClient_unsubscribe_As_float,
         "VIL: VehicleInfoClient::unsubscribe: As float, Name: '%s'",
         {DisplayTypeString{1024, "Name"}}},

        {LogId::SubscriptionHandler_subscribe,
         "VIL: SubscriptionHandler::subscribe: Name: %s",
         {DisplayTypeString{1024, "Name"}}},

        {LogId::SubscriptionHandler_subscribeInt,
         "VIL: SubscriptionHandler::subscribeInt: Name: %s",
         {DisplayTypeString{1024, "Name"}}},

        {LogId::SubscriptionHandler_subscribeInt64,
         "VIL: SubscriptionHandler::subscribeInt64: Name: '%s'",
         {DisplayTypeString{1024, "Name"}}},

        {LogId::SubscriptionHandler_subscribeFloat,
         "VIL: SubscriptionHandler::subscribeFloat: Name: %s",
         {DisplayTypeString{1024, "Name"}}},

        {LogId::SubscriptionHandler_unsubscribe,
         "VIL: SubscriptionHandler::unsubscribe: Name: %s",
         {DisplayTypeString{1024, "Name"}}},

        {LogId::SubscriptionHandler_unsubscribeInt,
         "VIL: SubscriptionHandler::unsubscribeInt: Name: %s",
         {DisplayTypeString{1024, "Name"}}},

        {LogId::SubscriptionHandler_unsubscribeInt64,
         "VIL: SubscriptionHandler::unsubscribeInt64: Name: '%s'",
         {DisplayTypeString{1024, "Name"}}},

        {LogId::SubscriptionHandler_unsubscribeFloat,
         "VIL: SubscriptionHandler::unsubscribeFloat: Name: %s",
         {DisplayTypeString{1024, "Name"}}},

        {LogId::SubscriptionHandler_validateKey_invalidKey,
         "VIL: SubscriptionHandler::validateKey: Invalid key. Key size: %d",
         {DisplayTypeDecInt32{"Size"}}},

        {LogId::GetRequestHandler_validateKeySize_invalidKey,
         "VIL: GetRequestHandler::validateKey: Invalid key size: %d",
         {DisplayTypeDecInt32{"Size"}}},

        {LogId::SetRequestHandler_validateKeySize_invalidKey,
         "VIL: SetRequestHandler::validateKey: Invalid key size: %d",
         {DisplayTypeDecInt32{"Size"}}},

        {LogId::SetRequestHandler_validateDataSize_invalidKey,
         "VIL: SetRequestHandler::validateData: Invalid data size: %d",
         {DisplayTypeDecInt32{"Size"}}},

        {LogId::RequestSender_send,
         "VIL: RequestSender::send: Data: %s",
         {DisplayTypeString{1024, "Data"}}},

        {LogId::RequestSender_send_invalidSocket,
         "VIL: RequestSender::send: Invalid socket connection"},

        {LogId::MessageReceiver_registerReceiver,
         "VIL: MessageReceiver::registerReceiver: Message type: %d, receiver: %d",
         {DisplayTypeDecInt32{"MessageType"}, DisplayTypeDecInt32{"Receiver"}}},

        {LogId::MessageReceiver_registerReceiver_invalidReceiver_null,
         "VIL: MessageReceiver::registerReceiver: Message receiver is invalid {Nullptr}"},

        {LogId::MessageReceiver_registerReceiver_invalidRegistration_alreadyExist,
         "VIL: MessageReceiver::registerReceiver: Registartion faild. This receiver already exist"},

        {LogId::MessageReceiver_onReadyRead,
         "VIL: MessageReceiver::onReadyRead: Message type: %d, Data: %s",
         {DisplayTypeDecInt32{"MessageType"}, DisplayTypeString{1024, "Name"}}},

        {LogId::MessageReceiver_onReadyRead_receiverIsAbsent,
         "VIL: MessageReceiver::onReadyRead: Receiver for this message type is absent."},

        {LogId::SocketClient_threadProc_start,
         "VIL: SocketClient::threadProc: Start SocketClient thread."},

        {LogId::SocketClient_threadProc_stop,
         "VIL: SocketClient::threadProc: Stop SocketClient thread."},

        {LogId::SocketClient_threadProc_socketError,
         "VIL: SocketClient::threadProc: Socket error while reading."},

        {LogId::SocketClient_start_cantConnectToSocket,
         "VIL: SocketClient::start: Can't connect to socket: %s",
         {DisplayTypeString{1024, "SocketName"}}},

        {LogId::GetResponseReceiver_future_requestIdNotFound,
         "VIL: GetResponseReceiver::getResult: Future request id not found: %d",
         {DisplayTypeDecInt32{"Type"}}},

        {LogId::SetResponseReceiver_future_requestIdNotFound,
         "VIL: SetResponseReceiver::getResult: Future request id not found: %d",
         {DisplayTypeDecInt32{"Type"}}},

        {LogId::SubscribeResponseReceiver_future_requestIdNotFound,
         "VIL: SubscribeResponseReceiver::getResult: Future request id not found: %d",
         {DisplayTypeDecInt32{"Type"}}},

        {LogId::SubscribeResponseReceiver_daemonResponseTimeout,
         "VIL: SubscribeResponseReceiver::getResult: Daemon response timeout"},

        {LogId::IVehicleInfoListener_notifyChange_unhandled_notification_for_raw_data,
         "VIL: IVehicleInfoListener::notifyChange: unhandled notification for raw data"},

        {LogId::IVehicleInfoListener_notifyChange_unhandled_notification_for_int32_t_data,
         "VIL: IVehicleInfoListener::_notifyChange: unhandled notification for int32_t data"},

        {LogId::IVehicleInfoListener_notifyChange_unhandled_notification_for_int64_t_data,
         "VIL: IVehicleInfoListener::_notifyChange: unhandled notification for int64_t data"},

        {LogId::IVehicleInfoListener_notifyChange_unhandled_notification_for_float_data,
         "VIL: IVehicleInfoListener::notifyChange: unhandled notification for float data"},
    };

    InitializeFunctionID(LogFuncId::VIL, libVehicleInfoLogMessages);
}

void TerminateLibVehicleInfoLogMessages()
{
    using ::com::mitsubishielectric::ahu::common::TerminateFunctionID;
    TerminateFunctionID(LogFuncId::VIL);
}

}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

// LCOV_EXCL_STOP
