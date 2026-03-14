/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// LCOV_EXCL_START
// This is excluded from a unit test coverage report because this class has no logic inside and is
// used as a holder for other objects.

#include "VehicleInfoProcessor.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

VehicleInfoProcessor::VehicleInfoProcessor(IConfigStateMachine& configStateMachine,
                                           ConfigProvider& configProvider,
                                           SocketServer& socketServer,
                                           MessageReceiver& messageReceiver,
                                           ICyclicDataSubscription& cyclicDataSubscription,
                                           SetRequestHandling& setRequestHandling,
                                           IVidDataConvertor& vidDataConvertor,
                                           IAndroidPropertySystem& androidPropertySystem,
                                           IConfigStatusSubscription& configStatusSubscription)
    : mConfigStateMachine{configStateMachine}
    , mGetResponseSender{socketServer}
    , mSetResponseSender{socketServer}
    , mSubscriptionResponseSender{socketServer}
    , mNotificationSender{socketServer}
    , mSubscriptionManager{mSubscriptionResponseSender}
    , mRxDataConvertor{vidDataConvertor}
    , mGetRequestHandlerHolder{mDataContainer, mGetResponseSender, mRxDataConvertor, mDataValidator}
    , mNotificationHandler{mDataContainer, mNotificationSender,
                           mSubscriptionManager.getClientSubscription(), mRxDataConvertor}
    , mCyclicDataHandler{configProvider.getCyclicConfigProvider(), mDataContainer, mDataValidator,
                         mNotificationHandler.getSubscriptionSender(), androidPropertySystem}
    , mSubscribeRequestReceiver{std::make_shared<SubscribeRequestReceiver>(
          mSubscriptionManager.getSubscriptionControl())}
    , mGetRequestReceiver{
          std::make_shared<GetRequestReceiver>(mGetRequestHandlerHolder.getGetRequestHandler())}
{
    socketServer.registerDisconnectHandler(&mSubscriptionManager.getDisconnectListener());

    // Subscription order matters. The config state machine must receive cyclic data before the data
    // handler
    cyclicDataSubscription.subscribeCyclicHandler(&mConfigStateMachine);
    cyclicDataSubscription.subscribeCyclicHandler(&mCyclicDataHandler.getCyclicDataReceiver());

    mSubscriptionManager.registerSubscriptionListener(
        mNotificationHandler.getSubscriptionListener());

    setRequestHandling.setSetResponseSender(mSetResponseSender);

    messageReceiver.registerReceiver(common::MessageType::SUBSCRIBE_REQUEST,
                                     mSubscribeRequestReceiver);
    messageReceiver.registerReceiver(common::MessageType::UNSUBSCRIBE_REQUEST,
                                     mSubscribeRequestReceiver);
    messageReceiver.registerReceiver(common::MessageType::GET_REQUEST, mGetRequestReceiver);
    messageReceiver.registerReceiver(common::MessageType::SET_REQUEST,
                                     setRequestHandling.getSetRequestReceiver());

    configStatusSubscription.registerConfigStatusListener(
        mCyclicDataHandler.getConfigStatusListener());
}

VehicleInfoProcessor::~VehicleInfoProcessor()
{
    // Add necessary unsubscribes when its needed.
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

// LCOV_EXCL_STOP
