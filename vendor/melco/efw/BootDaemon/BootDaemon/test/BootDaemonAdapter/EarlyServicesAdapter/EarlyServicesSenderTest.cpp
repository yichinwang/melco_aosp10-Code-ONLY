/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EarlyServicesSender.h"
#include "MockIBootdClient.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

using ::testing::StrictMock;
using ::testing::Test;

class EarlyServicesSenderTest : public Test {
public:
    EarlyServicesSenderTest()
        : mEarlyServicesSender{&mMockBootdClient}
    {
    }

protected:
    ~EarlyServicesSenderTest() override;

    StrictMock<MockIBootdClient> mMockBootdClient;
    EarlyServicesSender mEarlyServicesSender;
};

EarlyServicesSenderTest::~EarlyServicesSenderTest() {}

TEST_F(EarlyServicesSenderTest, trigger_all_destructors)
{
    auto earlyServicesSender{std::make_unique<EarlyServicesSender>(&mMockBootdClient)};
}

TEST_F(EarlyServicesSenderTest,
       EarlyServicesSender_must_delegate_bootDaemonReady_call_to_the_native_client)
{
    EXPECT_CALL(mMockBootdClient, bootDaemonReady()).Times(1);

    mEarlyServicesSender.bootDaemonReady();
}

TEST_F(EarlyServicesSenderTest,
       EarlyServicesSender_must_not_delegate_bootDaemonReady_call_to_the_native_client)
{
    EarlyServicesSender mEarlySender{nullptr};
    mEarlySender.bootDaemonReady();
}

TEST_F(EarlyServicesSenderTest,
       EarlyServicesSender_must_delegate_terminationRequest_call_to_the_native_client)
{
    EXPECT_CALL(mMockBootdClient, terminationRequest()).Times(1);

    mEarlyServicesSender.terminationRequest();
}

TEST_F(EarlyServicesSenderTest,
       EarlyServicesSender_must_not_delegate_terminationRequest_call_to_the_native_client)
{
    EarlyServicesSender mEarlySender{nullptr};
    mEarlySender.terminationRequest();
}

TEST_F(EarlyServicesSenderTest,
       EarlyServicesSender_must_delegate_disconnect_call_to_the_native_client)
{
    EXPECT_CALL(mMockBootdClient, disconnect()).Times(1);

    mEarlyServicesSender.disconnect();
}

TEST_F(EarlyServicesSenderTest,
       EarlyServicesSender_must_not_delegate_disconnect_call_to_the_native_client)
{
    EarlyServicesSender mEarlySender{nullptr};
    mEarlySender.disconnect();
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
