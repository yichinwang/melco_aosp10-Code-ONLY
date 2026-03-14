/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CyclicDataUpdater.h"
#include "ByteOrder.h"
#include "CyclicParamExtractor.h"
#include "ICyclicDataLogger.h"
#include "IDataUpdate.h"
#include "IDataValidatorUpdate.h"
#include "ISubscriptionNotificationSender.h"
#include "VehicleInfoDaemonLog.h"

#include <Formater.h>
#include <SignalNameConverter.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

CyclicDataUpdater::CyclicDataUpdater(IDataUpdate& dataUpdate,
                                     IDataValidatorUpdate& dataValidatorUpdate,
                                     ICyclicConfigProvider& cyclicConfigProvider,
                                     ISubscriptionNotificationSender& notificationSender,
                                     ICyclicDataLogger& cyclicDataLogger,
                                     std::shared_ptr<IConfigStatusListener> listener)
    : mDataUpdate(dataUpdate)
    , mDataValidatorUpdate(dataValidatorUpdate)
    , mCyclicConfigProvider(cyclicConfigProvider)
    , mNotificationSender(notificationSender)
    , mCyclicDataLogger(cyclicDataLogger)
    , mConfigStatusListener{listener}
    , mConfig{std::make_shared<CyclicDataConfig>()}
{
    onConfigUpdated();
}

bool isFrameValid(const CyclicDataFrame& frame, const std::vector<uint8_t>& data)
{
    // Check Valid Byte according to CACAQ-5607
    unsigned long frameOffset = static_cast<unsigned long>(frame.mFrameOffset);
    return (frameOffset + frame.mSize <= data.size() && data[frameOffset]);
}

bool CyclicDataUpdater::isValidFramesExist(const std::vector<uint8_t>& data)
{
    bool result = false;

    const std::lock_guard<std::mutex> lock(mConfigMutex);
    for (auto& frame : mConfig->mFrames) {
        if (isFrameValid(frame, data)) {
            result = true;
            break;
        }
    }

    return result;
}

void CyclicDataUpdater::stateChangeNotification(const std::vector<uint8_t>& data)
{
    mCyclicDataLogger.logData(data);

    if (isValidFramesExist(data)) {
        CyclicParamExtractor cyclicParamExtractor(data);

        cyclicParamExtractor.addExtractor(ByteOrder::BigEndian,
                                          new (std::nothrow) BigEndianExtractor(mCyclicParamExtractorCommon));
        cyclicParamExtractor.addExtractor(ByteOrder::LittleEndian,
                                          new (std::nothrow) LittleEndianExtractor(mCyclicParamExtractorCommon));

        const std::lock_guard<std::mutex> lock(mConfigMutex);
        for (auto& frame : mConfig->mFrames) {
            if (isFrameValid(frame, data)) {
                for (auto& param : frame.mParameters) {
                    auto paramData = cyclicParamExtractor.extract(param);

                    if (paramData.empty()) {
                        MLOGW(LogFuncId::VID,
                              CyclicDataUpdater_unsupportedByteOrderForSignalWithName, param.mName);
                        continue;
                    }

                    const auto signalName{common::SignalNameConverter::assembleFullName(
                        frame.mChannelName, frame.mName, param.mName)};
                    bool retVal = mDataUpdate.update(signalName, paramData);

                    if (retVal) {
                        mNotificationSender.sendChange(signalName, paramData);
                    }
                }  // LCOV_EXCL_LINE - exclude compiler specific generated stuff
                mDataValidatorUpdate.setFrameValid(frame);
            }
            else {
                mDataValidatorUpdate.setFrameInvalid(frame);
            }
        }
    }
    else {
        const std::lock_guard<std::mutex> lock(mConfigMutex);
        for (auto& frame : mConfig->mFrames) {
            mDataValidatorUpdate.setFrameInvalid(frame);
        }
    }
}

void CyclicDataUpdater::onConfigUpdated()
{
    const std::lock_guard<std::mutex> lock(mConfigMutex);
    mConfig = std::make_shared<CyclicDataConfig>(mCyclicConfigProvider.getCyclicConfig());

    mConfigStatusListener->onConfigUpdated();

    for (auto& frame : mConfig->mFrames) {
        for (auto& param : frame.mParameters) {
            const std::vector<uint8_t> data(param.sizeInBytes(), 0U);
            const auto signalName{common::SignalNameConverter::assembleFullName(
                frame.mChannelName, frame.mName, param.mName)};
            mDataUpdate.replace(signalName, data);
        }
    }
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
