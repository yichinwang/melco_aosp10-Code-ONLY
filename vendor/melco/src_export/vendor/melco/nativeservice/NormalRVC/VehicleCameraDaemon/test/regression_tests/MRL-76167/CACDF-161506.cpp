/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AutomaticMode/AutomaticTimerHandler.h"
#include "Base/Dispatcher/Dispatcher.h"

using namespace com::mitsubishielectric::ahu::normalrvc;
using namespace std::chrono_literals;

#include <gmock/gmock.h>

class CACDF_161506 : public ::testing::Test {
public:
    std::shared_ptr<IDispatcher> mDispatcher{std::make_shared<Dispatcher>()};
    AutomaticTimerHandler mAutomaticTimerHandler{mDispatcher};
};

TEST_F(CACDF_161506, test)
{
    std::function<void(void)> func{};
    std::chrono::microseconds delay{750ms};

    mAutomaticTimerHandler.runTimer(delay, func);
    mAutomaticTimerHandler.timerReset();
    ASSERT_FALSE(mAutomaticTimerHandler.isDelayOn());
}
