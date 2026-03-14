/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ReadData.h"

#include "FdrStateMachine.h"
#include "IEndpointFileService.h"
#include "IFileDataHandler.h"

#include "EpmdLog.h"

#include <algorithm>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

static constexpr uint32_t READ_OFFSET = std::numeric_limits<uint32_t>::max();
static constexpr uint16_t MAX_READ_COUNT = 477U;
static constexpr uint32_t READ_PROCESS_LIMIT = 10U;

ReadData::ReadData(IFdrStateMachine& sm,
                   IEndpointFileService& fileService,
                   IFileDataHandler& fileDataHandler)
    : FdrAbstractState{sm}
    , mEndpointFileService{fileService}
    , mFileDataHandler{fileDataHandler}
{
}

void ReadData::onEnter()
{
    mExpectedDataSizeToRead = context().getSystemLogSize();
    mEndpointFileService.read(
        context().getCurrentHandle(), READ_OFFSET,
        std::min(static_cast<uint32_t>(MAX_READ_COUNT), mExpectedDataSizeToRead));
}

void ReadData::onExit()
{
    mReadProcessCount = 0U;
    mSystemLogReadSize = 0U;
    mData.clear();
}

void ReadData::onRead(uint16_t, EFileOperationStatus status, const std::vector<uint8_t>& data)
{
    if (status == EFileOperationStatus::OK) {
        processData(data);
    }
    else {
        MLOGW(LogId::ReadData_onRead_Error,
              (context().getCurrentFileName() + ", status: " + toString(status)).c_str());
        mEndpointFileService.close(context().getCurrentHandle());
        transitionTo(FdrStateId::WaitFileClosed);
    }
}

void ReadData::processData(const std::vector<uint8_t>& data)
{
    if (data.size() == 0U) {
        // Empty data means EOF. Call handler, close file and erase all received data.
        MLOGI(LogId::ReadData_onRead, context().getCurrentFileName().c_str());
        mEndpointFileService.close(context().getCurrentHandle());
        mFileDataHandler.onFileData(mData);
        transitionTo(FdrStateId::WaitFileClosed);
    }
    else {
        mData.insert(std::cend(mData), std::cbegin(data), std::cend(data));
        mSystemLogReadSize += static_cast<uint32_t>(data.size());
        ++mReadProcessCount;
        if (mReadProcessCount >= READ_PROCESS_LIMIT ||
            mSystemLogReadSize >= mExpectedDataSizeToRead) {
            MLOGW(LogId::ReadData_processData_exceeds_read_limit, mReadProcessCount,
                  mSystemLogReadSize, mExpectedDataSizeToRead);
            mEndpointFileService.close(context().getCurrentHandle());
            mFileDataHandler.onFileData(mData);
            transitionTo(FdrStateId::WaitFileClosed);
        }
        else {
            mEndpointFileService.read(context().getCurrentHandle(), READ_OFFSET,
                                      std::min(static_cast<uint32_t>(MAX_READ_COUNT),
                                               mExpectedDataSizeToRead - mSystemLogReadSize));
        }
    }
}

void ReadData::onTimeout(uint16_t handle)
{
    MLOGW(LogId::ReadData_onTimeout, handle);
    mEndpointFileService.close(context().getCurrentHandle());
    transitionTo(FdrStateId::WaitFileClosed);
}

void ReadData::stopReading() { transitionTo(FdrStateId::ReadDataImmediateClose); }

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
