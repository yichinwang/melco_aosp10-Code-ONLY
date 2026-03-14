/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EarlyCameraListenerMock.h"

#include <EarlyCameraClientImpl.h>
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
    common::OutEarlyMainEvent::earlyServicesFinished,
    common::OutEarlyMainEvent::earlyServicesFinishedStartupAndSplash,
    common::OutEarlyMainEvent::earlyServicesFinishedStartupAnimDisplayed};

class EarlyCameraClientImplTest : public ::testing::Test {
protected:
    EarlyCameraClientImplTest()
        : mEarlyCameraListenerMockPtr{std::make_shared<StrictMock<EarlyCameraListenerMock>>()}
        , mEarlyCameraClientImpl{mEarlyCameraListenerMockPtr, mIpcSenderMock} {};

    std::shared_ptr<StrictMock<EarlyCameraListenerMock>> mEarlyCameraListenerMockPtr;
    NiceMock<IpcSenderMock> mIpcSenderMock;

    EarlyCameraClientImpl mEarlyCameraClientImpl;
};

TEST_F(EarlyCameraClientImplTest, trigger_all_destructors_for_different_memory_types)
{
    auto earlyCameraClientImpl{
        std::make_unique<EarlyCameraClientImpl>(mEarlyCameraListenerMockPtr, mIpcSenderMock)};
}

TEST_F(EarlyCameraClientImplTest, must_send_event_on_earlyCameraReady)
{
    EXPECT_CALL(mIpcSenderMock, send(common::InEarlyMainEvent::earlyCameraReady)).Times(1);

    mEarlyCameraClientImpl.earlyCameraReady();
}

TEST_F(EarlyCameraClientImplTest, must_send_earlyCameraFinished)
{
    EXPECT_CALL(mIpcSenderMock, send(common::InEarlyMainEvent::earlyCameraFinished)).Times(1);

    mEarlyCameraClientImpl.earlyCameraFinished();
}

TEST_F(EarlyCameraClientImplTest, must_call_rvcOn_in_onEventReceived_method)
{
    EXPECT_CALL(*mEarlyCameraListenerMockPtr.get(), rvcOn()).Times(1);

    mEarlyCameraClientImpl.onEventReceived(common::OutEarlyMainEvent::rvcOn);
}

TEST_F(EarlyCameraClientImplTest, must_call_rvcOff_in_onEventReceived_method)
{
    EXPECT_CALL(*mEarlyCameraListenerMockPtr.get(), rvcOff()).Times(1);

    mEarlyCameraClientImpl.onEventReceived(common::OutEarlyMainEvent::rvcOff);
}

TEST_F(EarlyCameraClientImplTest, must_call_terminateEarlyCamera_in_onEventReceived_method)
{
    EXPECT_CALL(*mEarlyCameraListenerMockPtr.get(), terminateEarlyCamera()).Times(1);

    mEarlyCameraClientImpl.onEventReceived(common::OutEarlyMainEvent::terminateEarlyCamera);
}

TEST_F(EarlyCameraClientImplTest, must_not_send_wrong_event)
{
    for (const auto& event : WrongEvents) {
        mEarlyCameraClientImpl.onEventReceived(event);
    }
}

TEST_F(EarlyCameraClientImplTest, must_do_nothing_on_invalid_listener)
{
    std::shared_ptr<StrictMock<EarlyCameraListenerMock>> nullEarlyCameraListenerMock;
    EarlyCameraClientImpl earlyCameraClientImpl{nullEarlyCameraListenerMock, mIpcSenderMock};

    for (const auto& event : Events) {
        earlyCameraClientImpl.onEventReceived(event);
    }
}

}  // namespace lib
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
