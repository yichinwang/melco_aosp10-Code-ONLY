/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <InEarlyMainEvent.h>
#include <IpcSender.h>
#include <Message.h>
#include <mock/EarlySocketMock.h>

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace lib {

using SocketMock = EarlySocketMock;
using InEarlyMainMessage = com::mitsubishielectric::ahu::common::Message<common::InEarlyMainEvent>;
using ::testing::_;
using ::testing::NiceMock;
using ::testing::Return;

const std::vector<common::InEarlyMainEvent> EVENTS = {
    common::InEarlyMainEvent::bootDaemonSubscribed,
    common::InEarlyMainEvent::bootDaemonReady,
    common::InEarlyMainEvent::terminationRequest,
    common::InEarlyMainEvent::earlyCameraSubscribed,
    common::InEarlyMainEvent::earlyCameraReady,
    common::InEarlyMainEvent::userStatus_On,
    common::InEarlyMainEvent::userStatus_Off,
    common::InEarlyMainEvent::reverseGear_On,
    common::InEarlyMainEvent::reverseGear_Off,
    common::InEarlyMainEvent::splashTimeout,
    common::InEarlyMainEvent::startupAnimationDisplayed};

class IpcSenderTest : public ::testing::Test {
protected:
    IpcSenderTest()
        : mIpcSender{mSocketMock}
    {
    }
    ~IpcSenderTest() override;

    NiceMock<SocketMock> mSocketMock;
    IpcSender mIpcSender;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
IpcSenderTest::~IpcSenderTest() {}

TEST_F(IpcSenderTest, trigger_all_destructors_for_different_memory_types)
{
    auto ipcSender{std::make_unique<IpcSender>(mSocketMock)};
}

/**
 * This test verifies that send() method calls write() method from Socket for any event, if socket
 * is valid
 */
TEST_F(IpcSenderTest, should_try_to_write_event_to_socket_if_socket_is_valid)
{
    ON_CALL(mSocketMock, valid()).WillByDefault(Return(true));
    EXPECT_CALL(mSocketMock, write(_))
        .Times(EVENTS.size())
        .WillOnce(Return(-1))
        .WillOnce(Return(1))
        .WillRepeatedly(Return(0));

    for (const auto& event : EVENTS) {
        InEarlyMainMessage mess{event};
        mIpcSender.send(event);
    }
}

/**
 * This test verifies that send() method does not call write() method from Socket for any event, if
 * socket is invalid
 */
TEST_F(IpcSenderTest, should_not_write_event_to_socket_if_socket_is_NOT_valid)
{
    ON_CALL(mSocketMock, valid()).WillByDefault(Return(false));

    for (const auto& event : EVENTS) {
        EXPECT_CALL(mSocketMock, write(_)).Times(0);
        mIpcSender.send(event);
    }
}

}  // namespace lib
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
