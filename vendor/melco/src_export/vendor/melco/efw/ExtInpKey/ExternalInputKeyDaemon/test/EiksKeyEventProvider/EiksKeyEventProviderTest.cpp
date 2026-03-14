/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EiksKeyEventProvider.h"
#include "MockIEiksKeyEventProcessor.h"

#include <Executors.h>

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {
namespace impl {

using ::testing::_;
using ::testing::NiceMock;
using ::testing::StrictMock;
using ::testing::Test;

class EiksKeyEventProviderTest : public Test {
public:
    using SessionID = IMessageServer::SessionID;
    using SameThreadExecutor = common::SameThreadExecutor;

    EiksKeyEventProviderTest()
        : mEiksKeyEventProvider{mMockIEiksKeyEventProcessor, mEventExecutor}
    {
    }

    const SessionID mSessionId{"some_session_id"};

    NiceMock<MockIEiksKeyEventProcessor> mMockIEiksKeyEventProcessor;
    SameThreadExecutor mEventExecutor;

    EiksKeyEventProvider mEiksKeyEventProvider;
};

TEST_F(EiksKeyEventProviderTest, must_call_processKeyPressEvent_on_PRESS_event)
{
    const EKeyEvent event = PRESS_EVENT;
    const SecondPartyAppKey key = SecondPartyAppKey::UNKNOWN;

    EXPECT_CALL(mMockIEiksKeyEventProcessor, processKeyPressEvent(key));

    mEiksKeyEventProvider.onRequestKeyEventProcessing(mSessionId, key, event);
}

TEST_F(EiksKeyEventProviderTest, must_call_processKeyShortPressEvent_on_SHORT_PRESS_event)
{
    const EKeyEvent event = SHORT_PRESS_EVENT;
    const SecondPartyAppKey key = SecondPartyAppKey::UNKNOWN;

    EXPECT_CALL(mMockIEiksKeyEventProcessor, processKeyShortPressEvent(key));

    mEiksKeyEventProvider.onRequestKeyEventProcessing(mSessionId, key, event);
}

TEST_F(EiksKeyEventProviderTest, must_call_processKeyLongPressEvent_on_LONG_PRESS_event)
{
    const EKeyEvent event = LONG_PRESS_EVENT;
    const SecondPartyAppKey key = SecondPartyAppKey::UNKNOWN;

    EXPECT_CALL(mMockIEiksKeyEventProcessor, processKeyLongPressEvent(key));

    mEiksKeyEventProvider.onRequestKeyEventProcessing(mSessionId, key, event);
}

TEST_F(EiksKeyEventProviderTest, must_call_processKeyReleaseEvent_on_RELEASE_event)
{
    const EKeyEvent event = RELEASE_EVENT;
    const SecondPartyAppKey key = SecondPartyAppKey::UNKNOWN;

    EXPECT_CALL(mMockIEiksKeyEventProcessor, processKeyReleaseEvent(key));

    mEiksKeyEventProvider.onRequestKeyEventProcessing(mSessionId, key, event);
}

TEST_F(EiksKeyEventProviderTest, must_NOT_call_any_processor_methods_on_unknown_event_type)
{
    StrictMock<MockIEiksKeyEventProcessor> eventProcessor;
    EiksKeyEventProvider eiksKeyEventProvider{eventProcessor, mEventExecutor};

    const EKeyEvent event = static_cast<EKeyEvent>(1000);
    const SecondPartyAppKey key = SecondPartyAppKey::UNKNOWN;

    mEiksKeyEventProvider.onRequestKeyEventProcessing(mSessionId, key, event);
}

}  // namespace impl
}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
