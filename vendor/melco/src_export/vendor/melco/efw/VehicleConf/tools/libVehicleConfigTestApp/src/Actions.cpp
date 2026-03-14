/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <chrono>
#include <iostream>
#include <map>
#include <thread>

#include "IVehicleConfigReader.h"
#include "IVehicleConfigWriter.h"

#include "Error.h"

#include "Actions.h"
#include "AutoTest.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleconfig {
namespace tools {

using common::ERR_FAILED;
using common::ERR_SUCCESS;

common::Error GetAction::executeOnce() { return mGetter->getKey(mKey); }

common::Error SetAction::executeOnce() { return mSetter->setKey(mKey, mValue); }

common::Error GetAllKeysAction::executeOnce()
{
    std::vector<KeyInfo> keys;
    auto result = static_cast<common::Error>(IVehicleConfigReader::create()->getAllKeys(keys));
    for (auto&& key : keys) {
        mGetters[key.second]->getKey(key.first);
        std::cout << "----------" << std::endl;
    }
    printInfo("get all keys", KeyType::Undefined, std::to_string(keys.size()), "", result);
    return result;
}

common::Error InitToDefaultAction::executeOnce()
{
    auto result = static_cast<common::Error>(IVehicleConfigWriter::create()->initializeAllConfig());
    printInfo("init to default", KeyType::Undefined, "", "", result);
    return result;
}

common::Error AutoTestAction::executeOnce()
{
    auto result = autoTestDeadreckoning();
    printInfo("run autotest", KeyType::Undefined, "", "", result);
    return result;
}

}  // namespace tools
}  // namespace vehicleconfig
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
