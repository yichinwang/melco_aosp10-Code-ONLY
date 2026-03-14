/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "KeyEventProvider.h"
#include "ExternalInputKeyDaemonLog.h"
#include "KeyUniqueId.h"
#include "MockIKeyEventProcessor.h"
#include "MockIKeyTimerManager.h"

#include <Executors.h>

#include <gtest/gtest.h>

#include <chrono>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {
namespace impl {

using ::testing::_;
using ::testing::InvokeArgument;
using ::testing::NiceMock;
using ::testing::SetArgReferee;
using ::testing::StrictMock;
using ::testing::Test;

class KeyEventProviderTest : public Test {
public:
    KeyEventProviderTest()
        : mKeyUniqueId{KeyUniqueId::BROWSE_ENTER}
        , mKeyEventProvider{mMockIKeyEventProcessor, mMockIKeyTimerManager, mLongPressDetectionTime,
                            mExecutor}
    {
    }

    void SetUp() override { extinpkey::impl::InitializeExternalInputKeyLogMessages(); }
    void TearDown() override { extinpkey::impl::TerminateExternalInputKeyLogMessages(); }

    const std::chrono::milliseconds mLongPressDetectionTime{1};
    const int mKeyEventData{2};
    const KeyUniqueId mKeyUniqueId;

    NiceMock<MockIKeyEventProcessor> mMockIKeyEventProcessor;
    NiceMock<MockIKeyTimerManager> mMockIKeyTimerManager;

    common::SameThreadExecutor mExecutor;
    KeyEventProvider mKeyEventProvider;
};

TEST_F(KeyEventProviderTest, must_set_up_KeyPressTimer_if_KeyState_is_changed_to_Pressed)
{
    EXPECT_CALL(mMockIKeyTimerManager, addTimer(mKeyUniqueId, mLongPressDetectionTime, _)).Times(1);

    mKeyEventProvider.onKeyStateChanged(mKeyUniqueId, KeyState::Pressed, mKeyEventData);
}

TEST_F(KeyEventProviderTest, must_processKeyPressEvent_if_KeyState_is_changed_to_Pressed)
{
    EXPECT_CALL(mMockIKeyEventProcessor, processKeyPressEvent(mKeyUniqueId)).Times(1);

    mKeyEventProvider.onKeyStateChanged(mKeyUniqueId, KeyState::Pressed, mKeyEventData);
}

TEST_F(
    KeyEventProviderTest,
    must_processKeyShortPressEvent_if_KeyState_is_changed_to_Released_and_LongPressDetectionTime_has_not_passed)
{
    EXPECT_CALL(mMockIKeyTimerManager, removeTimer(mKeyUniqueId, _))
        .WillOnce(SetArgReferee<1>(false));
    EXPECT_CALL(mMockIKeyEventProcessor, processKeyShortPressEvent(mKeyUniqueId)).Times(1);

    mKeyEventProvider.onKeyStateChanged(mKeyUniqueId, KeyState::Released, mKeyEventData);
}

TEST_F(
    KeyEventProviderTest,
    must_processKeyLongPressEvent_if_KeyState_is_changed_to_Released_and_LongPressDetectionTime_has_passed)
{
    EXPECT_CALL(mMockIKeyTimerManager, addTimer(mKeyUniqueId, mLongPressDetectionTime, _))
        .WillOnce(InvokeArgument<2>());
    EXPECT_CALL(mMockIKeyTimerManager, removeTimer(mKeyUniqueId, _))
        .WillOnce(SetArgReferee<1>(true));
    EXPECT_CALL(mMockIKeyEventProcessor, processKeyLongPressEvent(mKeyUniqueId)).Times(1);

    mKeyEventProvider.onKeyStateChanged(mKeyUniqueId, KeyState::Pressed, mKeyEventData);
    mKeyEventProvider.onKeyStateChanged(mKeyUniqueId, KeyState::Released, mKeyEventData);
}

TEST_F(KeyEventProviderTest, must_processKeyReleaseEvent_if_KeyState_is_changed_to_Released)
{
    EXPECT_CALL(mMockIKeyEventProcessor, processKeyReleaseEvent(mKeyUniqueId)).Times(1);

    mKeyEventProvider.onKeyStateChanged(mKeyUniqueId, KeyState::Released, mKeyEventData);
}

TEST_F(KeyEventProviderTest, must_processKnobTurnEvent_if_KeyState_is_changed_to_Turned)
{
    EXPECT_CALL(mMockIKeyEventProcessor, processKnobTurnEvent(mKeyUniqueId, mKeyEventData))
        .Times(1);

    mKeyEventProvider.onKeyStateChanged(mKeyUniqueId, KeyState::Turned, mKeyEventData);
}

TEST_F(KeyEventProviderTest, must_ignore_changing_of_KeyState_to_unexpected_value)
{
    // Test is failed if there are any calls to StrictMocks
    StrictMock<MockIKeyEventProcessor> mockIKeyEventProcessor;
    StrictMock<MockIKeyTimerManager> mockIKeyTimerManager;

    KeyEventProvider keyEventProvider{mockIKeyEventProcessor, mockIKeyTimerManager,
                                      mLongPressDetectionTime, mExecutor};

    keyEventProvider.onKeyStateChanged(mKeyUniqueId, KeyState::Unknown, mKeyEventData);
}

TEST_F(KeyEventProviderTest, must_remove_active_timers_from_KeyTimerManager_on_destruction)
{
    EXPECT_CALL(mMockIKeyTimerManager, removeTimer(mKeyUniqueId, _));

    {
        KeyEventProvider keyEventProvider{mMockIKeyEventProcessor, mMockIKeyTimerManager,
                                          mLongPressDetectionTime, mExecutor};

        // Sets up active Key Timer
        keyEventProvider.onKeyStateChanged(mKeyUniqueId, KeyState::Pressed, mKeyEventData);
    }  // KeyEventProvider d-tor must trigger removing of active Key Timers
}

}  // namespace impl
}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
