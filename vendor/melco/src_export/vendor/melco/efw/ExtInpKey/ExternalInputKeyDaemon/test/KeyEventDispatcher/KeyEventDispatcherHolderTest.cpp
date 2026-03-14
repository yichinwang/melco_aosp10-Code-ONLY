/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "KeyEventDispatcherHolder.h"
#include "Error.h"
#include "Keys.h"
#include "ListenerManager.h"
#include "MockIKeyConverter.h"
#include "MockIKeySuspendStatus.h"
#include "MockIMessageServer.h"
#include "MockIMonitorKeyConverter.h"
#include "MonitorManager.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using ::testing::_;
using ::testing::Eq;
using ::testing::NiceMock;
using ::testing::Return;
using ::testing::SetArgReferee;
using ::testing::Test;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {
namespace impl {

class KeyEventDispatcherHolderTest : public Test {
public:
    using SessionID = IMessageServer::SessionID;
    using ListenerManager = ListenerManager<SessionID>;
    using MonitorManager = MonitorManager<SessionID>;

    KeyEventDispatcherHolderTest()
        : mKeyEventDispatcherHolder{mMockIMessageServer, mListenerManager,
                                    mMonitorManager,     mMockIMonitorKeyConverter,
                                    mMockIKeyConverter,  mMockIKeySuspendStatus}
    {
    }

    ~KeyEventDispatcherHolderTest();

    NiceMock<MockIMessageServer> mMockIMessageServer;
    NiceMock<MockIMonitorKeyConverter> mMockIMonitorKeyConverter;
    NiceMock<MockIKeyConverter> mMockIKeyConverter;
    NiceMock<MockIKeySuspendStatus> mMockIKeySuspendStatus;
    ListenerManager mListenerManager;
    MonitorManager mMonitorManager;

    KeyEventDispatcherHolder mKeyEventDispatcherHolder;
};

KeyEventDispatcherHolderTest::~KeyEventDispatcherHolderTest() {}

TEST_F(KeyEventDispatcherHolderTest, getIAndroidFwKeyEventSubscription_test)
{
    IAndroidFwKeyEventSubscription* expextedIAndroidFwKeyEventSubscription =
        &mKeyEventDispatcherHolder.getIAndroidFwKeyEventSubscription();
    ASSERT_NE(expextedIAndroidFwKeyEventSubscription, nullptr);
}

TEST_F(KeyEventDispatcherHolderTest, getISecondPartyAppKeyEventSubscription_test)
{
    ISecondPartyAppKeyEventSubscription* expextedISecondPartyAppKeyEventSubscription =
        &mKeyEventDispatcherHolder.getISecondPartyAppKeyEventSubscription();
    ASSERT_NE(expextedISecondPartyAppKeyEventSubscription, nullptr);
}

TEST_F(KeyEventDispatcherHolderTest, getIKeyEventProcessor_test)
{
    IKeyEventProcessor* expextedIKeyEventProcessor =
        &mKeyEventDispatcherHolder.getIKeyEventProcessor();
    ASSERT_NE(expextedIKeyEventProcessor, nullptr);
}

TEST_F(KeyEventDispatcherHolderTest, getEiksKeyEventProcessor_test)
{
    IKeyEventProcessor* expextedIKeyEventProcessor =
        &mKeyEventDispatcherHolder.getEiksKeyEventProcessor();
    ASSERT_NE(expextedIKeyEventProcessor, nullptr);
}

}  // namespace impl
}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
