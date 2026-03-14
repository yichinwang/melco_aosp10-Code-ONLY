/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EarlyMain.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

EarlyMain::EarlyMain(IEventReceiver& eventReceiver,
                     IEventSource& eventSource,
                     IClientIdProvider& clientIdProvider,
                     IDisconnectListener& disconnectListener,
                     IMessageServer& messageServer,
                     IMessageReceiver& messageReceiver,
                     std::shared_ptr<ISysfsNode> shiftPositionNode,
                     std::shared_ptr<ISysfsNode> userStatusNode,
                     IScreenHandler& screenHandler,
                     IDisplayResourceReleaser& displayResourceReleazer,
                     ITimer& earlyCameraFinishedTimer)
    : mSocketServer{messageServer, messageReceiver, disconnectListener}
    , mStateMachine{mStateFactory}
    , mScreenHandler{screenHandler}
    , mIpcSender(mSocketServer, clientIdProvider)
    , mStateMachineDecorator(mStateMachine,
                             mIpcSender.getEarlyCameraNotificationSender(),
                             mStateMachine.context())
    , mEventHandler{eventSource, mStateMachineDecorator}
    , mEventHandlerConfig{mEventHandler}
    , mVcpuInfoController{eventReceiver, shiftPositionNode, userStatusNode, mSysfsNodeValueChecker}
    , mEarlyCameraFinishedTimer{earlyCameraFinishedTimer}
    , mFactoryConfig{
          mStateFactory, mEventHandler,       mScreenHandler,           displayResourceReleazer,
          mIpcSender,    mVcpuInfoController, mEarlyCameraFinishedTimer}
{
    mFactoryConfig.doConfig();
    mEventHandlerConfig.doConfig();

    mStateMachine.setState(EarlyMainStateId::InitialState);
}

EarlyMain::~EarlyMain() { stop(); }

void EarlyMain::start()
{
    mVcpuInfoController.start();

    mSocketServer.start();

    mEventHandler.start();
}

void EarlyMain::stop()
{
    mSocketServer.stop();
    mVcpuInfoController.stop();
    mEventHandler.stop();
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
