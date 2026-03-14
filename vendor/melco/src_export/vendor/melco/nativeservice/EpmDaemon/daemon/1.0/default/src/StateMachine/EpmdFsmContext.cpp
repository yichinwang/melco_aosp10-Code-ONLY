/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EpmdFsmContext.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

void EpmdFsmContext::setUpdateFilesPath(const std::string& updateFilesPath)
{
    mUpdateFilesPath = updateFilesPath;
}

std::string EpmdFsmContext::getUpdateFilesPath() { return mUpdateFilesPath; }

void EpmdFsmContext::setCfgUpdateState(EFileUpdateState cfgUpdateState)
{
    mCfgUpdateState = cfgUpdateState;
}

EFileUpdateState EpmdFsmContext::getCfgUpdateState() { return mCfgUpdateState; }

void EpmdFsmContext::setFwUpdateState(EFileUpdateState fwUpdateState)
{
    mFwUpdateState = fwUpdateState;
}

EFileUpdateState EpmdFsmContext::getFwUpdateState() { return mFwUpdateState; }

void EpmdFsmContext::setCurrentFileHandle(uint16_t handle) { mCurrentFileHandle = handle; }

uint16_t EpmdFsmContext::getCurrentFileHandle() { return mCurrentFileHandle; }

void EpmdFsmContext::setNextState(EpmdStateId nextState) { mNextState = nextState; }

EpmdStateId EpmdFsmContext::getNextState() { return mNextState; }

void EpmdFsmContext::setRetry(bool retry) { mRetry = retry; }

bool EpmdFsmContext::getRetry() { return mRetry; }

void EpmdFsmContext::setUpdateResult(EUpdateResult updateResult) { mUpdateResult = updateResult; }

EUpdateResult EpmdFsmContext::getUpdateResult() { return mUpdateResult; }

void EpmdFsmContext::setStartupResult(ECheckStartupResult startupResult)
{
    mStartupResult = startupResult;
}

ECheckStartupResult EpmdFsmContext::getStartupResult() { return mStartupResult; }

void EpmdFsmContext::clearContext()
{
    mUpdateFilesPath.clear();
    mCfgUpdateState = EFileUpdateState::UP_TO_DATE;
    mFwUpdateState = EFileUpdateState::UP_TO_DATE;
    mCurrentFileHandle = 0;
    mNextState = EpmdStateId::NormalOperation;
    mRetry = false;
    mUpdateResult = EUpdateResult::NO_ERROR;
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
