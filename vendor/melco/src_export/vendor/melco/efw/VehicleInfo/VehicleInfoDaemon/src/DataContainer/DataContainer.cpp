/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DataContainer.h"
#include "VehicleInfoDaemonLog.h"
#include <stdexcept>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

bool DataContainer::update(const std::string& name, const std::vector<uint8_t>& value)
{
    std::lock_guard<std::mutex> lock(mMutex);
    // Return pair: first - iterator, second - result
    auto pair = mDataBase.emplace(name, value);
    bool isUpdateSuccessful{false};

    if (pair.second) {
        isUpdateSuccessful = true;
    }
    else {
        // Data exist, try to update it. If size different, return negative result
        if (pair.first->second.size() == value.size()) {
            // Size equal, compare contents
            if (pair.first->second != value) {
                pair.first->second = value;
                pair.second = true;  // New data different
                isUpdateSuccessful = true;
            }
        }
        else {
            MLOGE(LogFuncId::VID_ERROR, LogId::DataContainer_update_different_data_size);
            MLOGE(LogFuncId::VID, LogId::DataContainer_update_different_data_size);
        }
    }

    return isUpdateSuccessful;
}

void DataContainer::replace(const std::string& name, const std::vector<uint8_t>& value)
{
    std::lock_guard<std::mutex> lock(mMutex);
    mDataBase[name] = value;
}

bool DataContainer::isKeyExist(const std::string& name) const
{
    std::lock_guard<std::mutex> lock(mMutex);
    return mDataBase.count(name) != 0;
}

std::vector<uint8_t> DataContainer::getValue(const std::string& name) const
{
    std::lock_guard<std::mutex> lock(mMutex);
    auto iterator = mDataBase.find(name);
    std::vector<uint8_t> value;

    if (iterator != mDataBase.end()) {
        value = iterator->second;
    }
    else {
        MLOGE(LogFuncId::VID_ERROR, LogId::DataContainer_getValue_key_not_found, name);
        MLOGE(LogFuncId::VID, LogId::DataContainer_getValue_key_not_found, name);
    }

    return value;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
