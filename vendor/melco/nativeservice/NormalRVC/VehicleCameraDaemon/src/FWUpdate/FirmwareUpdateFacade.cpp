/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FirmwareUpdateFacade.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

FirmwareUpdateFacade::FirmwareUpdateFacade(
    ICmdStorage<common::CpuCommand, ICpuComHandler>& cmdStorage,
    ICpuComClient& cpuComClient,
    IQCarCamAdapter& qCarCamAdapter,
    IDispatcherFactory& dispatcherFactory)
    : mCmdStorage{cmdStorage}
    , mFirmwareUpdateHandler{cpuComClient}
    , mFirmwareResponseMsgHandler{}
    , mLvdsMsgSender{qCarCamAdapter}
    , mLvdsMsgReceiver{qCarCamAdapter}
    , mFirwareRequestMsgListGenerator{mLvdsMsgSender}
    , mFirmwareMsgHolder{mFirwareRequestMsgListGenerator, mLvdsMsgSender, mLvdsMsgReceiver,
                         cpuComClient}
    , mFirmwareMsgManager{dispatcherFactory, mFirmwareMsgHolder, mFirmwareMsgHolder}
    , mFirmwareUpdateMsgScheduler{mFirmwareMsgHolder}
{
}

void FirmwareUpdateFacade::activate(IFirmwareLoopStateListener& firmwareLoopStateListener)
{
    std::list<std::reference_wrapper<ICpuComHandler>> cmdStorageListeners{
        mFirmwareUpdateHandler, mFirmwareResponseMsgHandler};
    mListenersStack.registerVCpuListeners(mCmdStorage, std::move(cmdStorageListeners));

    mListenersStack.registerListener(mFirmwareUpdateHandler, mFirmwareMsgManager);
    mListenersStack.registerListener(mFirmwareResponseMsgHandler, mFirmwareMsgManager);
    mListenersStack.registerListener(mFirmwareMsgManager, firmwareLoopStateListener);
}

ILVDSMsgScheduler& FirmwareUpdateFacade::provideFirmwareMsgScheduler()
{
    return mFirmwareUpdateMsgScheduler;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com