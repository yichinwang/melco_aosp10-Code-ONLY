/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <chrono>
#include <iostream>
#include <thread>

#include "Error.h"

#include "Action.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleconfig {
namespace tools {

using common::ERR_FAILED;
using common::ERR_SUCCESS;

Action::Action(size_t repeat, uint32_t delay)
    : mRepeat(repeat)
    , mDelay(delay)
{
}

common::Error Action::execute()
{
    size_t failures = 0;
    if (mRepeat == 1) {
        failures = executeOnce() == ERR_SUCCESS ? 0 : 1;
    }
    else {
        for (size_t i = 0; i < mRepeat; ++i) {
            std::cout << "repeat:   " << i + 1 << std::endl;
            auto result = executeOnce();
            if (result != ERR_SUCCESS)
                ++failures;
            std::cout << "failures: " << failures << std::endl << "----------" << std::endl;
            std::this_thread::sleep_for(mDelay);
        }
    }

    return failures == 0 ? ERR_SUCCESS : ERR_FAILED;
}

}  // namespace tools
}  // namespace vehicleconfig
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
