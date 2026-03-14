/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EventProcessor/EarlyMainEventReceiver.h"
#include "EventProcessor/MockIEarlyMainEventListener.h"

#include <gtest/gtest.h>
#include <memory>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

class EarlyMainEventReceiverTest : public ::testing::Test {
public:
    EarlyMainEventReceiverTest()
        : mEarlyMainEventReceiver{}
    {
    }

    void SetUp() override
    {
        mListener = std::make_shared<MockIEarlyMainEventListener>();
        ASSERT_NE(mListener, nullptr);
        ASSERT_TRUE(mEarlyMainEventReceiver.addListener(*mListener));
    }

    void TearDown() override
    {
        ASSERT_TRUE(mEarlyMainEventReceiver.removeListener(*mListener));
        mListener.reset();
    }

protected:
    std::shared_ptr<MockIEarlyMainEventListener> mListener;
    EarlyMainEventReceiver mEarlyMainEventReceiver;
};

TEST_F(EarlyMainEventReceiverTest, rvcOff_received)
{
    EXPECT_CALL(*mListener, onEarlyMainEvent(EEarlyMainEvent::RvcOff));
    mEarlyMainEventReceiver.rvcOff();
}

TEST_F(EarlyMainEventReceiverTest, rvcOn_received)
{
    EXPECT_CALL(*mListener, onEarlyMainEvent(EEarlyMainEvent::RvcOn));
    mEarlyMainEventReceiver.rvcOn();
}

TEST_F(EarlyMainEventReceiverTest, terminateEarlyCamera_received)
{
    EXPECT_CALL(*mListener, onEarlyMainEvent(EEarlyMainEvent::Terminate));
    mEarlyMainEventReceiver.terminateEarlyCamera();
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
