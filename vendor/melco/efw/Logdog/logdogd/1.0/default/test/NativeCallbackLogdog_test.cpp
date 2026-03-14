/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#ifdef private
#undef private
#endif
#include "gmock/gmock.h"
#include <gtest/gtest.h>
#define private public

#include "NativeCallbackLogdog.h"

namespace
{

using mitsubishielectric::ahu::logdogdaemon::EVpdState;
using mitsubishielectric::ahu::logdogdaemon::NativeCallbackLogdog;

NativeCallbackLogdog* obj = nullptr;

TEST(NativeCallbackLogdogTest, test)
{
    std::cerr << "NativeCallbackLogdogTest_0" << std::endl;
    obj = new NativeCallbackLogdog();

    EVpdState state;
    state = EVpdState::APP_STOP;
    obj->onSystemStateChange(state);

    state = EVpdState::APP_RESUME;
    obj->onSystemStateChange(state);

    state = EVpdState::APP_RESTART;
    obj->onSystemStateChange(state);

    delete obj;
    std::cerr << "NativeCallbackLogdogTest_1" << std::endl;
}

} // namespace
