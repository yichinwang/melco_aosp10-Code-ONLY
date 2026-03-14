/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "BootdListenerMock.h"

#include <BootdClientImpl.h>
#include <IpcSenderMock.h>

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace lib {

using ::testing::_;
using ::testing::NiceMock;
using ::testing::StrictMock;

const std::vector<common::OutEarlyMainEvent> Events{
    common::OutEarlyMainEvent::rvcOn,
    common::OutEarlyMainEvent::rvcOff,
    common::OutEarlyMainEvent::terminateEarlyCamera,
    common::OutEarlyMainEvent::earlyServicesFinished,
    common::OutEarlyMainEvent::earlyServicesFinishedStartupAndSplash,
    common::OutEarlyMainEvent::earlyServicesFinishedStartupAnimDisplayed};

const std::vector<common::OutEarlyMainEvent> WrongEvents{
    common::OutEarlyMainEvent::rvcOn,
    common::OutEarlyMainEvent::rvcOff,
    common::OutEarlyMainEvent::terminateEarlyCamera,
};

class BootdClientImplTest : public ::testing::Test {
protected:
    BootdClientImplTest()
        : mBootdListenerMockPtr{std::make_shared<StrictMock<BootdListenerMock>>()}
        , mBootdClientImpl{mBootdListenerMockPtr, mIpcSenderMock} {};

    std::shared_ptr<StrictMock<BootdListenerMock>> mBootdListenerMockPtr;
    NiceMock<IpcSenderMock> mIpcSenderMock;

    BootdClientImpl mBootdClientImpl;
};

TEST_F(BootdClientImplTest, trigger_all_destructors_for_different_memory_types)
{
    auto bootdClientImpl{std::make_unique<BootdClientImpl>(mBootdListenerMockPtr, mIpcSenderMock)};
}

TEST_F(BootdClientImplTest, must_send_event_on_bootDaemonReady)
{
    EXPECT_CALL(mIpcSenderMock, send(common::InEarlyMainEvent::bootDaemonReady)).Times(1);

    mBootdClientImpl.bootDaemonReady();
}

TEST_F(BootdClientImplTest, must_send_event_on_terminationRequest)
{
    EXPECT_CALL(mIpcSenderMock, send(common::InEarlyMainEvent::terminationRequest)).Times(1);

    mBootdClientImpl.terminationRequest();
}

TEST_F(BootdClientImplTest, must_call_earlyServicesFinished_in_onEventReceived_method)
{
    EXPECT_CALL(*mBootdListenerMockPtr.get(), earlyServicesFinished()).Times(1);

    mBootdClientImpl.onEventReceived(common::OutEarlyMainEvent::earlyServicesFinished);
}

TEST_F(BootdClientImplTest,
       must_call_earlyServicesFinishedStartupAnimDisplayed_in_onEventReceived_method)
{
    EXPECT_CALL(*mBootdListenerMockPtr.get(), earlyServicesFinishedStartupAnimDisplayed()).Times(1);

    mBootdClientImpl.onEventReceived(
        common::OutEarlyMainEvent::earlyServicesFinishedStartupAnimDisplayed);
}

TEST_F(BootdClientImplTest,
       must_call_earlyServicesFinishedStartupAndSplash_in_onEventReceived_method)
{
    EXPECT_CALL(*mBootdListenerMockPtr.get(), earlyServicesFinishedStartupAndSplash()).Times(1);

    mBootdClientImpl.onEventReceived(
        common::OutEarlyMainEvent::earlyServicesFinishedStartupAndSplash);
}

TEST_F(BootdClientImplTest, must_not_send_wrong_event)
{
    for (const auto& event : WrongEvents) {
        mBootdClientImpl.onEventReceived(event);
    }
}

TEST_F(BootdClientImplTest, must_do_nothing_on_invalid_listener)
{
    std::shared_ptr<StrictMock<BootdListenerMock>> nullBootdListenerMock;
    BootdClientImpl bootdClientImpl{nullBootdListenerMock, mIpcSenderMock};

    for (const auto& event : Events) {
        bootdClientImpl.onEventReceived(event);
    }
}

}  // namespace lib
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
