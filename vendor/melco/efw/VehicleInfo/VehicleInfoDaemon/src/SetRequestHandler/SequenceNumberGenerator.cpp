/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SequenceNumberGenerator.h"
#include "VehicleInfoDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

SequenceNumberGenerator::SequenceNumberGenerator()
    : mNumbersPool(mNumbersTotal, NumberStatus::Free)
{
}

auto SequenceNumberGenerator::allocateNumber() -> SequenceNumber
{
    std::lock_guard<std::mutex> lock(mModifyNumbersPool);

    SequenceNumber number;
    for (int i = 0; i < mNumbersTotal; i++) {
        if (mNumbersPool[i] == NumberStatus::Free) {
            mNumbersPool[i] = NumberStatus::InUse;
            number = SequenceNumber(static_cast<uint8_t>(i));
            break;
        }
    }

    return number;
}

auto SequenceNumberGenerator::releaseNumber(const SequenceNumber& sequenceNumber) -> void
{
    if (!sequenceNumber.isValid()) {
        MLOGW(LogFuncId::VID, LogId::SeqenceNumberGenerator_releaseNumber_Incorrect_number);
        return;
    }

    std::lock_guard<std::mutex> lock(mModifyNumbersPool);

    uint8_t num = sequenceNumber.getValue();
    if (num >= mNumbersPool.size()) {
        MLOGW(LogFuncId::VID, LogId::SeqenceNumberGenerator_releaseNumber_Number_is_out_of_range,
              num);
        return;
    }
    mNumbersPool[num] = NumberStatus::Free;
}

auto SequenceNumberGenerator::isThereFreeNumber() -> bool
{
    std::lock_guard<std::mutex> lock(mModifyNumbersPool);

    bool available = false;
    for (auto item : mNumbersPool) {
        if (item == NumberStatus::Free) {
            available = true;
            break;
        }
    }

    return available;
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
