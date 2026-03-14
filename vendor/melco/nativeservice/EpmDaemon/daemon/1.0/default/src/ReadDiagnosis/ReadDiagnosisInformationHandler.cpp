/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ReadDiagnosisInformationHandler.h"

#include "EErrorCode.h"
#include "EGetCountersError.h"
#include "IAvnuCountersLogger.h"
#include "IGetCountersRequestSender.h"
#include "ISystemLogReader.h"

#include "EpmdLog.h"

#include <limits>
#include <unordered_map>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

static constexpr uint32_t LOWER_LIMIT_LOG_FILE_SIZE{0};
static constexpr uint32_t UPPER_LIMIT_LOG_FILE_SIZE{4080};

static const std::vector<uint8_t> AVB_INTERFACE_INDEXES{0, 1, 4};
static const std::vector<uint8_t> CLOCK_DOMAINE_INDEXES{0, 1};
static const std::vector<uint8_t> STREAM_INPUT_INDEXES{0, 1, 3, 5, 6, 7, 8, 9, 10, 11, 12};

static const std::unordered_map<ECounterGroup, std::vector<uint8_t>> INDEXES_MAP{
    {ECounterGroup::AVB_INTERFACE, AVB_INTERFACE_INDEXES},
    {ECounterGroup::CLOCK_DOMAIN, CLOCK_DOMAINE_INDEXES},
    {ECounterGroup::STREAM_INPUT, STREAM_INPUT_INDEXES},
};

static constexpr uint32_t INITIAL_BITMASK_VALUE{std::numeric_limits<uint32_t>::max()};

ReadDiagnosisInformationHandler::ReadDiagnosisInformationHandler(
    IGetCountersRequestSender& getCountersRequestSender,
    IAvnuCountersLogger& avnuCountersLogger,
    ISystemLogReader& systemLogReader)
    : mGetCountersRequestSender{getCountersRequestSender}
    , mAvnuCountersLogger{avnuCountersLogger}
    , mSystemLogReader{systemLogReader}
    , mReceivedAvnuCounters{
          {ECounterGroup::AVB_INTERFACE,
           std::vector<uint32_t>(AVNU_COUNTERS_INPUT_VECTOR_SIZE,
                                 INITIAL_BITMASK_VALUE)},
          {ECounterGroup::CLOCK_DOMAIN,
           std::vector<uint32_t>(AVNU_COUNTERS_INPUT_VECTOR_SIZE,
                                 INITIAL_BITMASK_VALUE)},
          {ECounterGroup::STREAM_INPUT,
           std::vector<uint32_t>(AVNU_COUNTERS_INPUT_VECTOR_SIZE,
                                 INITIAL_BITMASK_VALUE)},
      }
    , mFramesTxCounter{INITIAL_BITMASK_VALUE}
{
}

void setBit(uint32_t& number, uint8_t index) { number |= 1UL << index; }

uint32_t getDifferentCounters(const AvnuCounters& first,
                              const AvnuCounters& second,
                              const std::vector<uint8_t>& indexes)
{
    uint32_t result{0};

    for (size_t i = 0; i < indexes.size(); i++) {
        const auto idx = indexes[i];
        const auto firstCounter = first.value(idx);
        const auto secondCounter = second.value(idx);

        if (firstCounter != secondCounter) {
            setBit(result, i);
        }
    }

    return result;
}

void ReadDiagnosisInformationHandler::onReceive(
    const std::map<ECounterGroup, AvnuCounters>& counters)
{
    for (const auto& group : INDEXES_MAP) {
        const auto counterGroup = group.first;
        // update only received groups of the counters, if counter
        // group was not received - consider it unchanged
        if (counters.count(counterGroup)) {
            mDifferReceivedAvnuCounters[counterGroup] = getDifferentCounters(
                counters.at(counterGroup), mReceivedAvnuCounters.at(counterGroup), group.second);
            mReceivedAvnuCounters.at(counterGroup) = counters.at(counterGroup);
        }
        else {
            mDifferReceivedAvnuCounters[counterGroup] = 0;
        }
    }

    mGetCountersRequestSender.sendGetCountersRequest(shared_from_this());
}

void ReadDiagnosisInformationHandler::onGetCountersResponse(uint16_t,
                                                            uint16_t,
                                                            uint16_t,
                                                            std::vector<uint32_t> counters)
{
    MLOGI(LogId::ReadDiagnosisInformationHandler_onGetCountersResponse);
    const auto framesTxCounter = counters.back();
    static constexpr uint32_t framesTxCounterAssociatedBit = 0x400;
    // Clear bit related to FramesTxCounter
    mDifferReceivedAvnuCounters.at(ECounterGroup::STREAM_INPUT) &= ~framesTxCounterAssociatedBit;

    if (mFramesTxCounter != framesTxCounter) {
        // Set bit related to FramesTxCounter
        mDifferReceivedAvnuCounters.at(ECounterGroup::STREAM_INPUT) |= framesTxCounterAssociatedBit;
        mReceivedAvnuCounters.at(ECounterGroup::STREAM_INPUT)
            .setValue(STREAM_INPUT_INDEXES.back(), framesTxCounter);
    }

    mFramesTxCounter = framesTxCounter;

    logCountersAndReadSystemLog();
}

void ReadDiagnosisInformationHandler::onGetCountersError(uint16_t, EGetCountersError _error)
{
    MLOGW(LogId::ReadDiagnosisInformationHandler_onGetCountersError, toString(_error).c_str());

    logCountersAndReadSystemLog();
}

void ReadDiagnosisInformationHandler::onGetCountersTimeout(uint16_t)
{
    MLOGW(LogId::ReadDiagnosisInformationHandler_onGetCountersTimeout);

    logCountersAndReadSystemLog();
}

void ReadDiagnosisInformationHandler::updateCurrentLogFileSize(uint32_t newSize)
{
    mCurrentLogFileSize = newSize;
}

void ReadDiagnosisInformationHandler::logCountersAndReadSystemLog()
{
    for (const auto& i : mDifferReceivedAvnuCounters) {
        if (i.second) {
            mAvnuCountersLogger.logCounters(i.first, mReceivedAvnuCounters.at(i.first),
                                            INDEXES_MAP.at(i.first), i.second);
        }
    }

    const uint32_t currentLogFileSize = mCurrentLogFileSize.load();

    if (currentLogFileSize > LOWER_LIMIT_LOG_FILE_SIZE &&
        currentLogFileSize <= UPPER_LIMIT_LOG_FILE_SIZE) {
        // Reset flag, so next time when a file with incorrect size is received,
        // the error log will be printed again.
        mErrorLogPrinted = false;
        mSystemLogReader.readSystemLog(currentLogFileSize);
    }
    else {
        if (!mErrorLogPrinted) {
            MLOGI(LogId::ReadDiagnosisInformationHandler_invalid_size, currentLogFileSize);
            mErrorLogPrinted = true;
        }
    }
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
