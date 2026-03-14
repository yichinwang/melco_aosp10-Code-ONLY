/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FirmwareUpdateManager.h"

#include "FirmwareMsg.h"
#include "FirmwareResponseMsg.h"
#include "Log/VehicleCameraDaemonLog.h"

#include <chrono>

using std::chrono_literals::operator""ms;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const uint8_t END_OF_SINGLE_FRAME{0x7f};
const uint8_t END_OF_MULTIPLE_FRAME{0xff};
const uint8_t END_OF_FRAME_POSITION{1};
const uint8_t UDS_REQUEST_SERVICE_ID_INDEX{2};
}  // namespace

FirmwareUpdateManager::FirmwareUpdateManager(
    IDispatcherFactory& dispatcherFactory,
    IFirmwareMsgStorageWriter<std::vector<uint8_t>&&>& requestMsgWriter,
    IFirmwareMsgStorageWriter<IFirmwareResponseMsgHandler&, IFirmwareUpdateStateHandler&, uint8_t>&
        responseMsgWriter)
    : mRequestMsgWriter{requestMsgWriter}
    , mResponseMsgWriter{responseMsgWriter}
    , mDispatcherPtr{dispatcherFactory.createDispatcher()}
    , mIsFirstMessage{true}
    , mRequestServiceId{0}
{
}

FirmwareUpdateManager::~FirmwareUpdateManager()
{
    if (mDispatcherPtr) {
        mDispatcherPtr->Stop();
        mDispatcherPtr.reset();
    }
}

void FirmwareUpdateManager::onFirmwareUpdateRequest(std::vector<uint8_t> payload)
{
    if (payload.size() > END_OF_FRAME_POSITION) {
        uint8_t payloadItem = payload.at(END_OF_FRAME_POSITION);

        if (mIsFirstMessage) {
            mIsFirstMessage = false;
            mRequestServiceId = payload.at(UDS_REQUEST_SERVICE_ID_INDEX);
        }

        bool isNeedToStartFirmwareUpdate =
            (payloadItem == END_OF_SINGLE_FRAME || payloadItem == END_OF_MULTIPLE_FRAME);

        mRequestMsgWriter.addMsg(std::move(payload));

        if (isNeedToStartFirmwareUpdate) {
            mResponseMsgWriter.addMsg(*this, *this, mRequestServiceId);

            if (mDispatcherPtr) {
                mDispatcherPtr->RunAsync(0ms, [this]() {
                    notifyListeners<&IFirmwareLoopStateListener::onFirmwareLoopStateChanged>(true);
                });
            }
            else {
                MLOGW(LogFuncId::NRVC,
                      LogId::FirmwareUpdateManager_onFirmwareUpdateRequest_nullPtr);
            }
        }
    }
}

void FirmwareUpdateManager::resendFirmwareResponseMessage()
{
    mResponseMsgWriter.addMsg(*this, *this, mRequestServiceId);
}

void FirmwareUpdateManager::onFirmwareUpdateCompleted()
{
    if (mDispatcherPtr) {
        mDispatcherPtr->RunAsync(0ms, [this]() {
            notifyListeners<&IFirmwareLoopStateListener::onFirmwareLoopStateChanged>(false);
            mIsFirstMessage = true;
            mRequestServiceId = 0;
        });
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::FirmwareUpdateManager_onFirmwareUpdateCompleted_nullPtr);
    }
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
