/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ExternalInputKeyDaemon.h"
#include "BoundaryObjects/MockIMessageServer.h"
#include "ConfigProvider/MockIConfigProvider.h"
#include "ExternalInputKeyDaemonLog.h"
#include "MockIKeyStateManager.h"
#include "MockIKeyTimerManager.h"
#include "mock/mock_IExecutor.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {
namespace impl {

using common::mock_IExecutor;
using ::testing::_;
using ::testing::Return;
using ::testing::SaveArg;

class ExternalInputKeyDaemonTest : public ::testing::Test {
protected:
    using SessionID = IMessageServer::SessionID;

    ExternalInputKeyDaemonTest()
        : mKey(BROWSE_ENTER)
        , mMonitoredKey(POWER)
        , mKeyPriority(std::make_pair(BROWSE_ENTER, PRIORITY_FOREGROUND))
        , mMonitoredKeyPriority(std::make_pair(POWER, PRIORITY_FOREGROUND))
        , mMonitoredKeys({mMonitoredKey})
    {
        auto mockIMessageServer = std::make_unique<MockIMessageServer>();
        auto mockIExecutor = std::make_unique<mock_IExecutor>();
        auto mockIKeyStateManager = std::make_unique<MockIKeyStateManager>();
        auto mockIKeyTimerManager = std::make_unique<MockIKeyTimerManager>();
        auto mockIConfigProvider = std::make_unique<MockIConfigProvider>();

        mMessageServer = mockIMessageServer.get();
        auto keyStateManager = mockIKeyStateManager.get();

        EXPECT_CALL(*mockIConfigProvider, getLongPressDetectionTime())
            .WillOnce(Return(std::chrono::milliseconds{1}));

        m_externalInputKeyDaemon = std::make_unique<ExternalInputKeyDaemon>(
            std::move(mockIMessageServer), std::move(mockIExecutor),
            std::move(mockIKeyStateManager), std::move(mockIKeyTimerManager),
            std::move(mockIConfigProvider));

        EXPECT_CALL(*keyStateManager, initialize(_)).Times(1);
        EXPECT_CALL(*mMessageServer, initialize(_, _))
            .WillOnce(DoAll(SaveArg<0>(&m_onClientConnected), SaveArg<1>(&m_onClientDisconnected),
                            Return(true)));
        EXPECT_CALL(*mMessageServer, setSubscribeMsgHandler(_, _))
            .WillOnce(SaveArg<0>(&m_onSubscribePtr));
        EXPECT_CALL(*mMessageServer, setUnsubscribeMsgHandler(_, _))
            .WillOnce(SaveArg<0>(&m_onUnsubscribePtr));
        EXPECT_CALL(*mMessageServer, setSubscribeListMsgHandler(_, _))
            .WillOnce(SaveArg<0>(&m_onSubscribeListPtr));
        EXPECT_CALL(*mMessageServer, setUnsubscribeAllMsgHandler(_, _))
            .WillOnce(SaveArg<0>(&m_onUnsubscribeAllPtr));
        EXPECT_CALL(*mMessageServer, setSubscribeLongPressMsgHandler(_, _))
            .WillOnce(SaveArg<0>(&m_onSubscribeLongPressPtr));
        EXPECT_CALL(*mMessageServer, setUnsubscribeLongPressMsgHandler(_, _))
            .WillOnce(SaveArg<0>(&m_onUnsubscribeLongPressPtr));
        EXPECT_CALL(*mMessageServer, setSubscribeShortPressMsgHandler(_, _))
            .WillOnce(SaveArg<0>(&m_onSubscribeShortPressPtr));
        EXPECT_CALL(*mMessageServer, setUnsubscribeShortPressMsgHandler(_, _))
            .WillOnce(SaveArg<0>(&m_onUnsubscribeShortPressPtr));
        EXPECT_CALL(*mMessageServer, setRequestKeyEventProcessingMsgHandler(_, _)).Times(1);
        EXPECT_CALL(*mMessageServer, setSubscribeAndroidFwKeyEventsMsgHandler(_, _)).Times(1);
        EXPECT_CALL(*mMessageServer, setSubscribeSecondPartyAppKeyEventsMsgHandler(_, _)).Times(1);
        EXPECT_CALL(*mMessageServer, setSuspendKeyEventsHandler(_, _)).Times(1);
        EXPECT_CALL(*mMessageServer, setSuspendKeyEventsListHandler(_, _)).Times(1);
        EXPECT_CALL(*mMessageServer, setResumeKeyEventsHandler(_, _)).Times(1);
        EXPECT_CALL(*mMessageServer, setResumeKeyEventsListHandler(_, _)).Times(1);
        EXPECT_CALL(*mMessageServer, setSubscribeMonitorKeyMsgHandler(_, _))
            .WillOnce(SaveArg<0>(&m_onSubscribeMonitorKeyPtr));
        EXPECT_CALL(*mMessageServer, setUnsubscribeMonitorKeyMsgHandler(_, _))
            .WillOnce(SaveArg<0>(&m_onUnsubscribeMonitorKeyPtr));
        EXPECT_CALL(*mMessageServer, setSubscribeMonitorMsgHandler(_, _))
            .WillOnce(SaveArg<0>(&m_onSubscribeMonitorPtr));
        EXPECT_CALL(*mMessageServer, setUnsubscribeMonitorMsgHandler(_, _))
            .WillOnce(SaveArg<0>(&m_onUnsubscribeMonitorPtr));
        EXPECT_CALL(*mMessageServer, setSubscribeMonitorKeyListHandler(_, _))
            .WillOnce(SaveArg<0>(&m_onSubscribeMonitorKeyListPtr));
        EXPECT_CALL(*mMessageServer, setUnsubscribeMonitorKeyListHandler(_, _))
            .WillOnce(SaveArg<0>(&m_onUnsubscribeMonitorKeyListPtr));
        EXPECT_CALL(*mMessageServer, start()).Times(1);

        m_externalInputKeyDaemon->start();

        using namespace std::placeholders;
        ExternalInputKeyDaemon* daemon = m_externalInputKeyDaemon.get();

        m_onSubscribe = std::bind(m_onSubscribePtr, daemon, _1, _2);
        m_onUnsubscribe = std::bind(m_onUnsubscribePtr, daemon, _1, _2);
        m_onSubscribeList = std::bind(m_onSubscribeListPtr, daemon, _1, _2);
        m_onUnsubscribeAll = std::bind(m_onUnsubscribeAllPtr, daemon, _1);
        m_onSubscribeLongPress = std::bind(m_onSubscribeLongPressPtr, daemon, _1, _2);
        m_onUnsubscribeLongPress = std::bind(m_onUnsubscribeLongPressPtr, daemon, _1, _2);
        m_onSubscribeShortPress = std::bind(m_onSubscribeShortPressPtr, daemon, _1, _2);
        m_onUnsubscribeShortPress = std::bind(m_onUnsubscribeShortPressPtr, daemon, _1, _2);
        m_onSubscribeMonitorKey = std::bind(m_onSubscribeMonitorKeyPtr, daemon, _1, _2);
        m_onUnsubscribeMonitorKey = std::bind(m_onUnsubscribeMonitorKeyPtr, daemon, _1, _2);
        m_onSubscribeMonitor = std::bind(m_onSubscribeMonitorPtr, daemon, _1);
        m_onUnsubscribeMonitor = std::bind(m_onUnsubscribeMonitorPtr, daemon, _1);
        m_onSubscribeMonitorKeyList = std::bind(m_onSubscribeMonitorKeyListPtr, daemon, _1, _2);
        m_onUnsubscribeMonitorKeyList = std::bind(m_onUnsubscribeMonitorKeyListPtr, daemon, _1, _2);

        m_onClientConnected(mSessionId);
        m_onClientDisconnected(mSessionId);
    }

    virtual void SetUp() override { extinpkey::impl::InitializeExternalInputKeyLogMessages(); }
    virtual void TearDown() override { extinpkey::impl::TerminateExternalInputKeyLogMessages(); }

    const SessionID mSessionId{"some_session_id"};
    const EKey mKey;
    const EKey mMonitoredKey;
    const KeyPriority mKeyPriority;
    const KeyPriority mMonitoredKeyPriority;
    std::vector<EKey> mMonitoredKeys;

    MockIMessageServer* mMessageServer;

    std::unique_ptr<ExternalInputKeyDaemon> m_externalInputKeyDaemon;

    IMessageServer::OnNewConnectionHandler m_onClientConnected;
    IMessageServer::OnConnectionClosedHandler m_onClientDisconnected;
    IMessageServer::OnSubscribeHandler m_onSubscribePtr;
    IMessageServer::OnUnsubscribeHandler m_onUnsubscribePtr;
    IMessageServer::OnSubscribeListHandler m_onSubscribeListPtr;
    IMessageServer::OnUnsubscribeAllHandler m_onUnsubscribeAllPtr;
    IMessageServer::OnSubscribeLongPressHandler m_onSubscribeLongPressPtr;
    IMessageServer::OnUnsubscribeLongPressHandler m_onUnsubscribeLongPressPtr;
    IMessageServer::OnSubscribeShortPressHandler m_onSubscribeShortPressPtr;
    IMessageServer::OnUnsubscribeShortPressHandler m_onUnsubscribeShortPressPtr;
    IMessageServer::OnSubscribeMonitorKeyHandler m_onSubscribeMonitorKeyPtr;
    IMessageServer::OnUnsubscribeMonitorKeyHandler m_onUnsubscribeMonitorKeyPtr;
    IMessageServer::OnSubscribeMonitorHandler m_onSubscribeMonitorPtr;
    IMessageServer::OnUnsubscribeMonitorHandler m_onUnsubscribeMonitorPtr;
    IMessageServer::OnSubscribeMonitorKeyListHandler m_onSubscribeMonitorKeyListPtr;
    IMessageServer::onUnsubscribeMonitorKeyListHandler m_onUnsubscribeMonitorKeyListPtr;

    std::function<void(SessionID, KeyPriority)> m_onSubscribe;
    std::function<void(SessionID, KeyPriority)> m_onUnsubscribe;
    std::function<void(SessionID, std::vector<KeyPriority>)> m_onSubscribeList;
    std::function<void(SessionID)> m_onUnsubscribeAll;
    std::function<void(SessionID, EKey)> m_onSubscribeLongPress;
    std::function<void(SessionID, EKey)> m_onUnsubscribeLongPress;
    std::function<void(SessionID, EKey)> m_onSubscribeShortPress;
    std::function<void(SessionID, EKey)> m_onUnsubscribeShortPress;
    std::function<void(SessionID, EKey)> m_onSubscribeMonitorKey;
    std::function<void(SessionID, EKey)> m_onUnsubscribeMonitorKey;
    std::function<void(SessionID)> m_onSubscribeMonitor;
    std::function<void(SessionID)> m_onUnsubscribeMonitor;
    std::function<void(SessionID, std::vector<EKey>)> m_onSubscribeMonitorKeyList;
    std::function<void(SessionID, std::vector<EKey>)> m_onUnsubscribeMonitorKeyList;
};

TEST_F(ExternalInputKeyDaemonTest, onSubscribeSuccess)
{
    EXPECT_CALL(*mMessageServer,
                sendSubscribeResultMsg(mSessionId, mKeyPriority.first, mKeyPriority.second,
                                       common::Error::ERR_SUCCESS))
        .Times(1);
    m_onSubscribe(mSessionId, mKeyPriority);
}

TEST_F(ExternalInputKeyDaemonTest, onUnsubscribeDoubleUnsubscribe)
{
    EXPECT_CALL(*mMessageServer,
                sendSubscribeResultMsg(mSessionId, mKeyPriority.first, mKeyPriority.second,
                                       common::Error::ERR_SUCCESS))
        .Times(1);
    EXPECT_CALL(*mMessageServer, sendUnsubscribeResultMsg(mSessionId, common::Error::ERR_SUCCESS))
        .Times(1);
    EXPECT_CALL(*mMessageServer, sendUnsubscribeResultMsg(mSessionId, common::Error::ERR_FAILED))
        .Times(1);
    m_onSubscribe(mSessionId, mKeyPriority);
    m_onUnsubscribe(mSessionId, mKeyPriority);
    m_onUnsubscribe(mSessionId, mKeyPriority);
}

TEST_F(ExternalInputKeyDaemonTest, onUnsubscribeSuccess)
{
    EXPECT_CALL(*mMessageServer,
                sendSubscribeResultMsg(mSessionId, mKeyPriority.first, mKeyPriority.second,
                                       common::Error::ERR_SUCCESS))
        .Times(1);
    EXPECT_CALL(*mMessageServer, sendUnsubscribeResultMsg(mSessionId, common::Error::ERR_SUCCESS))
        .Times(1);
    m_onSubscribe(mSessionId, mKeyPriority);
    m_onUnsubscribe(mSessionId, mKeyPriority);
}

TEST_F(ExternalInputKeyDaemonTest, onSubscribeList)
{
    std::vector<KeyPriority> keyPriorityList;
    keyPriorityList.push_back(mKeyPriority);

    EXPECT_CALL(*mMessageServer, sendSubscribeListResultMsg(mSessionId, common::Error::ERR_SUCCESS))
        .Times(1);
    m_onSubscribeList(mSessionId, keyPriorityList);
}

TEST_F(ExternalInputKeyDaemonTest, onUnsubscribeAllDoubleUnsubscribe)
{
    EXPECT_CALL(*mMessageServer,
                sendSubscribeResultMsg(mSessionId, mKeyPriority.first, mKeyPriority.second,
                                       common::Error::ERR_SUCCESS))
        .Times(1);
    EXPECT_CALL(*mMessageServer,
                sendUnsubscribeAllResultMsg(mSessionId, common::Error::ERR_SUCCESS))
        .Times(1);
    EXPECT_CALL(*mMessageServer, sendUnsubscribeAllResultMsg(mSessionId, common::Error::ERR_FAILED))
        .Times(1);
    m_onSubscribe(mSessionId, mKeyPriority);
    m_onUnsubscribeAll(mSessionId);
    m_onUnsubscribeAll(mSessionId);
}

TEST_F(ExternalInputKeyDaemonTest, onUnsubscribeAllSuccess)
{
    EXPECT_CALL(*mMessageServer,
                sendSubscribeResultMsg(mSessionId, mKeyPriority.first, mKeyPriority.second,
                                       common::Error::ERR_SUCCESS))
        .Times(1);
    EXPECT_CALL(*mMessageServer,
                sendUnsubscribeAllResultMsg(mSessionId, common::Error::ERR_SUCCESS))
        .Times(1);
    m_onSubscribe(mSessionId, mKeyPriority);
    m_onUnsubscribeAll(mSessionId);
}

TEST_F(ExternalInputKeyDaemonTest, onSubscribeLongPress)
{
    EXPECT_CALL(*mMessageServer,
                sendSubscribeLongPressResultMsg(mSessionId, mKey, common::Error::ERR_SUCCESS))
        .Times(1);
    m_onSubscribeLongPress(mSessionId, mKey);
}

TEST_F(ExternalInputKeyDaemonTest, onUnsubscribeLongPressDoubleUnsubscribe)
{
    EXPECT_CALL(*mMessageServer,
                sendSubscribeLongPressResultMsg(mSessionId, mKey, common::Error::ERR_SUCCESS))
        .Times(1);
    EXPECT_CALL(*mMessageServer,
                sendUnsubscribeLongPressResultMsg(mSessionId, common::Error::ERR_SUCCESS))
        .Times(1);
    EXPECT_CALL(*mMessageServer,
                sendUnsubscribeLongPressResultMsg(mSessionId, common::Error::ERR_FAILED))
        .Times(1);
    m_onSubscribeLongPress(mSessionId, mKey);
    m_onUnsubscribeLongPress(mSessionId, mKey);
    m_onUnsubscribeLongPress(mSessionId, mKey);
}

TEST_F(ExternalInputKeyDaemonTest, onUnsubscribeLongPressSuccess)
{
    EXPECT_CALL(*mMessageServer,
                sendSubscribeLongPressResultMsg(mSessionId, mKey, common::Error::ERR_SUCCESS))
        .Times(1);
    EXPECT_CALL(*mMessageServer,
                sendUnsubscribeLongPressResultMsg(mSessionId, common::Error::ERR_SUCCESS))
        .Times(1);
    m_onSubscribeLongPress(mSessionId, mKey);
    m_onUnsubscribeLongPress(mSessionId, mKey);
}

TEST_F(ExternalInputKeyDaemonTest, onSubscribeShortPress)
{
    EXPECT_CALL(*mMessageServer,
                sendSubscribeShortPressResultMsg(mSessionId, mKey, common::Error::ERR_SUCCESS))
        .Times(1);
    m_onSubscribeShortPress(mSessionId, mKey);
}

TEST_F(ExternalInputKeyDaemonTest, onUnsubscribeShortPressDoubleUnsubscribe)
{
    EXPECT_CALL(*mMessageServer,
                sendSubscribeShortPressResultMsg(mSessionId, mKey, common::Error::ERR_SUCCESS))
        .Times(1);
    EXPECT_CALL(*mMessageServer,
                sendUnsubscribeShortPresResultMsg(mSessionId, common::Error::ERR_SUCCESS))
        .Times(1);
    EXPECT_CALL(*mMessageServer,
                sendUnsubscribeShortPresResultMsg(mSessionId, common::Error::ERR_FAILED))
        .Times(1);
    m_onSubscribeShortPress(mSessionId, mKey);
    m_onUnsubscribeShortPress(mSessionId, mKey);
    m_onUnsubscribeShortPress(mSessionId, mKey);
}

TEST_F(ExternalInputKeyDaemonTest, onUnsubscribeShortPressSuccess)
{
    EXPECT_CALL(*mMessageServer,
                sendSubscribeShortPressResultMsg(mSessionId, mKey, common::Error::ERR_SUCCESS))
        .Times(1);
    EXPECT_CALL(*mMessageServer,
                sendUnsubscribeShortPresResultMsg(mSessionId, common::Error::ERR_SUCCESS))
        .Times(1);
    m_onSubscribeShortPress(mSessionId, mKey);
    m_onUnsubscribeShortPress(mSessionId, mKey);
}

TEST_F(ExternalInputKeyDaemonTest, onSubscribeAccessDenied)
{
    EXPECT_CALL(*mMessageServer, sendSubscribeResultMsg(mSessionId, mMonitoredKeyPriority.first,
                                                        mMonitoredKeyPriority.second,
                                                        common::Error::ERR_ACCESS_DENIED))
        .Times(1);
    m_onSubscribe(mSessionId, mMonitoredKeyPriority);
}

TEST_F(ExternalInputKeyDaemonTest, onSubscribeListAccessDenied)
{
    std::vector<KeyPriority> keyPriorityList;
    keyPriorityList.push_back(mMonitoredKeyPriority);

    EXPECT_CALL(*mMessageServer,
                sendSubscribeListResultMsg(mSessionId, common::Error::ERR_ACCESS_DENIED))
        .Times(1);
    m_onSubscribeList(mSessionId, keyPriorityList);
}

TEST_F(ExternalInputKeyDaemonTest, onSubscribeListRemovePressListener)
{
    std::vector<KeyPriority> keyPriorityList;
    keyPriorityList.push_back(mKeyPriority);
    keyPriorityList.push_back(mMonitoredKeyPriority);

    EXPECT_CALL(*mMessageServer,
                sendSubscribeListResultMsg(mSessionId, common::Error::ERR_ACCESS_DENIED))
        .Times(1);
    m_onSubscribeList(mSessionId, keyPriorityList);
}

TEST_F(ExternalInputKeyDaemonTest, onSubscribeLongPressAccessDenied)
{
    EXPECT_CALL(*mMessageServer, sendSubscribeLongPressResultMsg(mSessionId, mMonitoredKey,
                                                                 common::Error::ERR_ACCESS_DENIED))
        .Times(1);
    m_onSubscribeLongPress(mSessionId, mMonitoredKey);
}

TEST_F(ExternalInputKeyDaemonTest, onSubscribeShortPressAccessDenied)
{
    EXPECT_CALL(*mMessageServer, sendSubscribeShortPressResultMsg(mSessionId, mMonitoredKey,
                                                                  common::Error::ERR_ACCESS_DENIED))
        .Times(1);
    m_onSubscribeShortPress(mSessionId, mMonitoredKey);
}

TEST_F(ExternalInputKeyDaemonTest, onSubscribeMonitorKeySuccess)
{
    EXPECT_CALL(*mMessageServer, sendSubscribeMonitorKeyResultMsg(mSessionId, mMonitoredKey,
                                                                  common::Error::ERR_SUCCESS))
        .Times(1);
    m_onSubscribeMonitorKey(mSessionId, mMonitoredKey);
}

TEST_F(ExternalInputKeyDaemonTest, onSubscribeMonitorKeyFail)
{
    EXPECT_CALL(*mMessageServer, sendSubscribeMonitorKeyResultMsg(mSessionId, mMonitoredKey,
                                                                  common::Error::ERR_SUCCESS))
        .Times(1);
    EXPECT_CALL(*mMessageServer, sendSubscribeMonitorKeyResultMsg(mSessionId, mMonitoredKey,
                                                                  common::Error::ERR_FAILED))
        .Times(1);
    m_onSubscribeMonitorKey(mSessionId, mMonitoredKey);
    m_onSubscribeMonitorKey(mSessionId, mMonitoredKey);
}

TEST_F(ExternalInputKeyDaemonTest, onUnsubscribeMonitorKeySuccess)
{
    EXPECT_CALL(*mMessageServer, sendSubscribeMonitorKeyResultMsg(mSessionId, mMonitoredKey,
                                                                  common::Error::ERR_SUCCESS))
        .Times(1);
    EXPECT_CALL(*mMessageServer,
                sendUnsubscribeMonitorKeyResultMsg(mSessionId, common::Error::ERR_SUCCESS));
    m_onSubscribeMonitorKey(mSessionId, mMonitoredKey);
    m_onUnsubscribeMonitorKey(mSessionId, mMonitoredKey);
}

TEST_F(ExternalInputKeyDaemonTest, onUnsubscribeMonitorKeyFail)
{
    EKey anotherKey = MUTE;

    EXPECT_CALL(*mMessageServer, sendSubscribeMonitorKeyResultMsg(mSessionId, mMonitoredKey,
                                                                  common::Error::ERR_SUCCESS))
        .Times(1);
    EXPECT_CALL(*mMessageServer,
                sendUnsubscribeMonitorKeyResultMsg(mSessionId, common::Error::ERR_FAILED));
    m_onSubscribeMonitorKey(mSessionId, mMonitoredKey);
    m_onUnsubscribeMonitorKey(mSessionId, anotherKey);
}

TEST_F(ExternalInputKeyDaemonTest, onSubscribeMonitorSuccess)
{
    EXPECT_CALL(*mMessageServer,
                sendSubscribeMonitorResultMsg(mSessionId, common::Error::ERR_SUCCESS));

    m_onSubscribeMonitor(mSessionId);
}

TEST_F(ExternalInputKeyDaemonTest, onSubscribeMonitorAlreadySubscribed)
{
    EXPECT_CALL(*mMessageServer,
                sendSubscribeMonitorResultMsg(mSessionId, common::Error::ERR_SUCCESS));
    EXPECT_CALL(*mMessageServer,
                sendSubscribeMonitorResultMsg(mSessionId, common::Error::ERR_FAILED));

    m_onSubscribeMonitor(mSessionId);
    m_onSubscribeMonitor(mSessionId);
}

TEST_F(ExternalInputKeyDaemonTest, onUnsubscribeMonitorSuccess)
{
    EXPECT_CALL(*mMessageServer,
                sendSubscribeMonitorResultMsg(mSessionId, common::Error::ERR_SUCCESS));
    EXPECT_CALL(*mMessageServer,
                sendUnsubscribeMonitorResultMsg(mSessionId, common::Error::ERR_SUCCESS));

    m_onSubscribeMonitor(mSessionId);
    m_onUnsubscribeMonitor(mSessionId);
}

TEST_F(ExternalInputKeyDaemonTest, onUnsubscribeMonitorAnotherListener)
{
    SessionID anotherSessionId{"another_session_id"};

    EXPECT_CALL(*mMessageServer,
                sendSubscribeMonitorResultMsg(mSessionId, common::Error::ERR_SUCCESS));
    EXPECT_CALL(*mMessageServer,
                sendUnsubscribeMonitorResultMsg(anotherSessionId, common::Error::ERR_FAILED));

    m_onSubscribeMonitor(mSessionId);
    m_onUnsubscribeMonitor(anotherSessionId);
}

TEST_F(ExternalInputKeyDaemonTest, onSubscribeMonitorKeyListSuccess)
{
    EXPECT_CALL(*mMessageServer,
                sendSubscribeMonitorKeyListResultMsg(mSessionId, common::Error::ERR_SUCCESS))
        .Times(1);
    m_onSubscribeMonitorKeyList(mSessionId, mMonitoredKeys);
}

TEST_F(ExternalInputKeyDaemonTest, onSubscribeMonitorKeyListAlreadySubscribed)
{
    EXPECT_CALL(*mMessageServer,
                sendSubscribeMonitorKeyListResultMsg(mSessionId, common::Error::ERR_SUCCESS))
        .Times(1);
    EXPECT_CALL(*mMessageServer,
                sendSubscribeMonitorKeyListResultMsg(mSessionId, common::Error::ERR_FAILED))
        .Times(1);
    m_onSubscribeMonitorKeyList(mSessionId, mMonitoredKeys);
    m_onSubscribeMonitorKeyList(mSessionId, mMonitoredKeys);
}

TEST_F(ExternalInputKeyDaemonTest, onSubscribeMonitorKeyListRemoveMonitorKeyListener)
{
    mMonitoredKeys.push_back(mMonitoredKey);

    EXPECT_CALL(*mMessageServer,
                sendSubscribeMonitorKeyListResultMsg(mSessionId, common::Error::ERR_FAILED))
        .Times(1);
    m_onSubscribeMonitorKeyList(mSessionId, mMonitoredKeys);
}

TEST_F(ExternalInputKeyDaemonTest, onUnsubscribeMonitorKeyListSuccess)
{
    EXPECT_CALL(*mMessageServer,
                sendSubscribeMonitorKeyListResultMsg(mSessionId, common::Error::ERR_SUCCESS))
        .Times(1);
    m_onSubscribeMonitorKeyList(mSessionId, mMonitoredKeys);
    m_onUnsubscribeMonitorKeyList(mSessionId, mMonitoredKeys);
}

TEST_F(ExternalInputKeyDaemonTest, onUnsubscribeMonitorKeyListKeyNotFound)
{
    EKey anotherKey = MUTE;

    EXPECT_CALL(*mMessageServer,
                sendSubscribeMonitorKeyListResultMsg(mSessionId, common::Error::ERR_SUCCESS))
        .Times(1);
    EXPECT_CALL(*mMessageServer,
                sendUnsubscribeMonitorKeyResultMsg(mSessionId, common::Error::ERR_FAILED));
    m_onSubscribeMonitorKeyList(mSessionId, mMonitoredKeys);
    m_onUnsubscribeMonitorKeyList(mSessionId, {anotherKey});
}

}  // namespace impl
}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
