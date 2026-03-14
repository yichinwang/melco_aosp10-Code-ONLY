/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "WriteFile.h"

#include "Defs.h"

#include "IAecpLogger.h"
#include "IEndpointFileService.h"
#include "IEpmdFsmContext.h"
#include "IUpdateFileReader.h"

#include "EpmdLog.h"

#include <sstream>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

WriteFile::WriteFile(IEpmdStateMachine& stateMachine,
                     IEndpointFileService& fileService,
                     IUpdateFileReader& updateFileReader,
                     IAecpLogger& aecpLogger)
    : EpmdAbstractState{stateMachine}
    , mFileService{fileService}
    , mUpdateFileReader{updateFileReader}
    , mAecpLogger{aecpLogger}
{
}

void WriteFile::onEnter()
{
    if (context().getFwUpdateState() == EFileUpdateState::UPDATE_REQUIRED) {
        mData = mUpdateFileReader.readFwUpdateFile();
    }
    else if (context().getCfgUpdateState() == EFileUpdateState::UPDATE_REQUIRED) {
        mData = mUpdateFileReader.readCfgUpdateFile();
    }
    else {
        // we should never get here
    }
    std::vector<uint8_t>::const_iterator _end =
        mData.size() >= 4 ? std::cbegin(mData) + 4 : std::cend(mData);
    mAecpLogger.writeCommandLogging(true, std::vector<uint8_t>(std::cbegin(mData), _end));
    write();
}

bool WriteFile::write()
{
    if (mCurrentOffset >= mData.size()) {
        mCurrentOffset = mData.size();
        return true;
    }

    auto dataToWriteBegin = std::begin(mData) + mCurrentOffset;
    std::vector<uint8_t>::iterator dataToWriteEnd;
    if (std::distance(dataToWriteBegin, std::end(mData)) > MAX_WRITE_SIZE) {
        dataToWriteEnd = dataToWriteBegin + MAX_WRITE_SIZE;
    }
    else {
        dataToWriteEnd = std::end(mData);
    }
    const std::vector<uint8_t> dataToWrite(dataToWriteBegin, dataToWriteEnd);

    mFileService.write(context().getCurrentFileHandle(), mCurrentOffset, dataToWrite,
                       mIsFirstWriteRequest);
    mIsFirstWriteRequest &= 0;
    mCurrentOffset += MAX_WRITE_SIZE;

    return false;
}

void WriteFile::writeEof()
{
    mFileService.write(context().getCurrentFileHandle(), mCurrentOffset, {}, true);
    mWriteComplete = true;
}

void WriteFile::onWrite(uint16_t, EFileOperationStatus status)
{
    if (status == EFileOperationStatus::OK) {
        if (mWriteComplete) {
            transitionTo(EpmdStateId::SignFile);
            return;
        }

        if (write()) {
            std::vector<uint8_t>::const_iterator _begin =
                mData.size() >= 4 ? std::cend(mData) - 4 : std::begin(mData);
            mAecpLogger.writeCommandLogging(true, std::vector<uint8_t>(_begin, std::cend(mData)));
            writeEof();
            return;
        }
    }
    else {
        MLOGW(LogId::WriteFile_onWrite_writeError, toString(status).c_str());
        transitionTo(EpmdStateId::WriteOperationFailed);
    }
}

void WriteFile::onTimeout(uint16_t) { transitionTo(EpmdStateId::WriteOperationTimeout); }

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
