/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EarlyServicesReceiver.h"
#include "MockIEventReceiver.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

using ::testing::StrictMock;
using ::testing::Test;

class EarlyServicesReceiverTest : public Test {
public:
    EarlyServicesReceiverTest()
        : mEarlyServicesReceiver{mMockEventReceiver}
    {
    }

protected:
    ~EarlyServicesReceiverTest() override;

    StrictMock<MockIEventReceiver> mMockEventReceiver;
    EarlyServicesReceiver mEarlyServicesReceiver;
};

EarlyServicesReceiverTest::~EarlyServicesReceiverTest() {}

TEST_F(EarlyServicesReceiverTest, trigger_all_destructors)
{
    auto earlyServicesReceiver{std::make_unique<EarlyServicesReceiver>(mMockEventReceiver)};
}

TEST_F(EarlyServicesReceiverTest, earlyServicesFinished)
{
    const auto testEvent = common::InBootdEvent::earlyServicesFinished;
    EXPECT_CALL(mMockEventReceiver, onEventReceived(testEvent)).Times(1);

    mEarlyServicesReceiver.earlyServicesFinished();
}

TEST_F(EarlyServicesReceiverTest, earlyServicesFinishedStartupAndSplash)
{
    const auto testEvent = common::InBootdEvent::earlyServicesFinishedStartupAndSplash;
    EXPECT_CALL(mMockEventReceiver, onEventReceived(testEvent)).Times(1);

    mEarlyServicesReceiver.earlyServicesFinishedStartupAndSplash();
}

TEST_F(EarlyServicesReceiverTest, earlyServicesFinishedStartupAnimDisplayed)
{
    const auto testEvent = common::InBootdEvent::earlyServicesFinishedStartupAnimDisplayed;
    EXPECT_CALL(mMockEventReceiver, onEventReceived(testEvent)).Times(1);

    mEarlyServicesReceiver.earlyServicesFinishedStartupAnimDisplayed();
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
