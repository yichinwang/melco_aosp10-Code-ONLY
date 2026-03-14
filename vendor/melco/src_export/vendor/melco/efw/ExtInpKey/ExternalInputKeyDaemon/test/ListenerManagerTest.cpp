/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ListenerManager.h"
#include "ExternalInputKeyDaemonLog.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {
namespace impl {

class Listener {
};

class ListenerManagerTest : public ::testing::Test {
public:
    ListenerManagerTest() {}

protected:
    virtual void SetUp() override { extinpkey::impl::InitializeExternalInputKeyLogMessages(); }
    virtual void TearDown() override { extinpkey::impl::TerminateExternalInputKeyLogMessages(); }

    ListenerManager<Listener*> m_listenerManager;
};

TEST_F(ListenerManagerTest, NoListeners)
{
    EKey key = BROWSE_ENTER;
    Listener listener;

    EKeyPriority actualPriority = PRIORITY_MAX;
    Listener* actualListener = nullptr;

    EXPECT_FALSE(m_listenerManager.getPressListener(key, actualPriority, actualListener));
    EXPECT_FALSE(m_listenerManager.isSubscribed(key, &listener));
}

TEST_F(ListenerManagerTest, AddSinglePressListener)
{
    EKey key = BROWSE_ENTER;
    EKeyPriority priority = PRIORITY_FOREGROUND;
    Listener listener;
    EXPECT_EQ(m_listenerManager.addPressListener(key, priority, &listener),
              common::Error::ERR_SUCCESS);

    EKeyPriority actualPriority = PRIORITY_MAX;
    Listener* actualListener = nullptr;

    EXPECT_TRUE(m_listenerManager.getPressListener(key, actualPriority, actualListener));
    EXPECT_EQ(priority, actualPriority);
    EXPECT_EQ(&listener, actualListener);
}

TEST_F(ListenerManagerTest, AddDifferentKeysPressListeners)
{
    EKey key1 = BROWSE_ENTER;
    EKeyPriority priority1 = PRIORITY_FOREGROUND;
    Listener listener1;
    EXPECT_EQ(m_listenerManager.addPressListener(key1, priority1, &listener1),
              common::Error::ERR_SUCCESS);

    EKey key2 = SCREEN_OFF;
    EKeyPriority priority2 = PRIORITY_FOREGROUND;
    Listener listener2;
    EXPECT_EQ(m_listenerManager.addPressListener(key2, priority2, &listener2),
              common::Error::ERR_SUCCESS);

    EKeyPriority actualPriority = PRIORITY_MAX;
    Listener* actualListener = nullptr;

    EXPECT_TRUE(m_listenerManager.getPressListener(key1, actualPriority, actualListener));
    EXPECT_EQ(priority1, actualPriority);
    EXPECT_EQ(&listener1, actualListener);

    EXPECT_TRUE(m_listenerManager.getPressListener(key2, actualPriority, actualListener));
    EXPECT_EQ(priority2, actualPriority);
    EXPECT_EQ(&listener2, actualListener);
}

TEST_F(ListenerManagerTest, AddDuplicatePressListenerSucceeds)
{
    EKey key = SCREEN_OFF;
    EKeyPriority priority = PRIORITY_FOREGROUND;
    Listener listener;
    EXPECT_EQ(m_listenerManager.addPressListener(key, priority, &listener),
              common::Error::ERR_SUCCESS);
    EXPECT_EQ(m_listenerManager.addPressListener(key, priority, &listener),
              common::Error::ERR_SUCCESS);
}

TEST_F(ListenerManagerTest, AddHigherPriorityPressListener)
{
    EKey key = SCREEN_OFF;
    EKeyPriority listener1Priority = PRIORITY_FOREGROUND;
    Listener listener1;
    EXPECT_EQ(m_listenerManager.addPressListener(key, listener1Priority, &listener1),
              common::Error::ERR_SUCCESS);

    EKeyPriority listener2Priority = PRIORITY_OVERLAY;
    Listener listener2;
    EXPECT_EQ(m_listenerManager.addPressListener(key, listener2Priority, &listener2),
              common::Error::ERR_SUCCESS);

    EKeyPriority actualPriority = PRIORITY_MAX;
    Listener* actualListener = nullptr;

    EXPECT_TRUE(m_listenerManager.getPressListener(key, actualPriority, actualListener));
    EXPECT_EQ(listener2Priority, actualPriority);
    EXPECT_EQ(&listener2, actualListener);
    EXPECT_TRUE(m_listenerManager.isSubscribed(key, &listener1));
}

TEST_F(ListenerManagerTest, RemovePressListener)
{
    EKey key = BROWSE_ENTER;
    EKeyPriority priority = PRIORITY_FOREGROUND;
    Listener listener;
    EXPECT_EQ(m_listenerManager.addPressListener(key, priority, &listener),
              common::Error::ERR_SUCCESS);
    EXPECT_TRUE(m_listenerManager.removePressListener(key, &listener));

    EKeyPriority actualPriority = PRIORITY_MAX;
    Listener* actualListener = nullptr;
    EXPECT_FALSE(m_listenerManager.getPressListener(key, actualPriority, actualListener));
}

TEST_F(
    ListenerManagerTest,
    RemovePressListener_must_not_remove_standalone_Short_press_and_standalone_Long_press_listeners)
{
    EKey key{OK};
    EKeyPriority priority{PRIORITY_FOREGROUND};
    Listener listener;

    m_listenerManager.addPressListener(key, priority, &listener);
    m_listenerManager.addShortPressListener(key, &listener);
    m_listenerManager.addLongPressListener(key, &listener);

    m_listenerManager.removePressListener(&listener);

    Listener* actualListener;
    EXPECT_TRUE(m_listenerManager.getShortPressListener(key, actualListener));
    EXPECT_TRUE(m_listenerManager.getLongPressListener(key, actualListener));
}

TEST_F(ListenerManagerTest, RemoveNonExistentPressListener)
{
    EKey key = SCREEN_OFF;
    Listener listener;
    EXPECT_FALSE(m_listenerManager.removePressListener(key, &listener));
}

TEST_F(ListenerManagerTest, RemoveHigherPriorityPressListener)
{
    EKey key = SCREEN_OFF;
    EKeyPriority listener1Priority = PRIORITY_FOREGROUND;
    Listener listener1;
    EXPECT_EQ(m_listenerManager.addPressListener(key, listener1Priority, &listener1),
              common::Error::ERR_SUCCESS);

    EKeyPriority listener2Priority = PRIORITY_OVERLAY;
    Listener listener2;
    EXPECT_EQ(m_listenerManager.addPressListener(key, listener2Priority, &listener2),
              common::Error::ERR_SUCCESS);
    EXPECT_TRUE(m_listenerManager.removePressListener(key, &listener2));

    EKeyPriority actualPriority = PRIORITY_MAX;
    Listener* actualListener = nullptr;

    EXPECT_TRUE(m_listenerManager.getPressListener(key, actualPriority, actualListener));
    EXPECT_EQ(listener1Priority, actualPriority);
    EXPECT_EQ(&listener1, actualListener);
}

TEST_F(ListenerManagerTest, RemoveSamePressListenerWithDifferentPriorities)
{
    EKey key = BROWSE_ENTER;
    EKeyPriority priority1 = PRIORITY_FOREGROUND;
    EKeyPriority priority2 = PRIORITY_OVERLAY;
    Listener listener;
    EXPECT_EQ(m_listenerManager.addPressListener(key, priority1, &listener),
              common::Error::ERR_SUCCESS);
    EXPECT_EQ(m_listenerManager.addPressListener(key, priority2, &listener),
              common::Error::ERR_SUCCESS);
    EXPECT_TRUE(m_listenerManager.removePressListener(key, &listener));

    EKeyPriority actualPriority = PRIORITY_MAX;
    Listener* actualListener = nullptr;
    EXPECT_FALSE(m_listenerManager.getPressListener(key, actualPriority, actualListener));
    EXPECT_FALSE(m_listenerManager.isSubscribed(key, &listener));
}

TEST_F(ListenerManagerTest, AddShortPressListener)
{
    EKey key = BROWSE_ENTER;
    Listener listener;
    EXPECT_EQ(m_listenerManager.addShortPressListener(key, &listener), common::Error::ERR_SUCCESS);

    Listener* actualListener = nullptr;
    EXPECT_TRUE(m_listenerManager.getShortPressListener(key, actualListener));
    EXPECT_EQ(&listener, actualListener);
}

TEST_F(ListenerManagerTest, AddLongPressListener)
{
    EKey key = BROWSE_ENTER;
    Listener listener;
    EXPECT_EQ(m_listenerManager.addLongPressListener(key, &listener), common::Error::ERR_SUCCESS);

    Listener* actualListener = nullptr;
    EXPECT_TRUE(m_listenerManager.getLongPressListener(key, actualListener));
    EXPECT_EQ(&listener, actualListener);
}

TEST_F(ListenerManagerTest, AddDuplicateShortPressListenerSucceeds)
{
    EKey key = SCREEN_OFF;
    Listener listener;
    EXPECT_EQ(m_listenerManager.addShortPressListener(key, &listener), common::Error::ERR_SUCCESS);
    EXPECT_EQ(m_listenerManager.addShortPressListener(key, &listener), common::Error::ERR_SUCCESS);
}

TEST_F(ListenerManagerTest, AddDuplicateLongPressListenerSucceeds)
{
    EKey key = SCREEN_OFF;
    Listener listener;
    EXPECT_EQ(m_listenerManager.addLongPressListener(key, &listener), common::Error::ERR_SUCCESS);
    EXPECT_EQ(m_listenerManager.addLongPressListener(key, &listener), common::Error::ERR_SUCCESS);
}

TEST_F(ListenerManagerTest, RemoveShortPressListener)
{
    EKey key = BROWSE_ENTER;
    Listener listener;
    EXPECT_EQ(m_listenerManager.addShortPressListener(key, &listener), common::Error::ERR_SUCCESS);
    EXPECT_TRUE(m_listenerManager.removeShortPressListener(key, &listener));

    Listener* actualListener = nullptr;
    EXPECT_FALSE(m_listenerManager.getShortPressListener(key, actualListener));
}

TEST_F(ListenerManagerTest, RemoveLongPressListener)
{
    EKey key = BROWSE_ENTER;
    Listener listener;
    EXPECT_EQ(m_listenerManager.addLongPressListener(key, &listener), common::Error::ERR_SUCCESS);
    EXPECT_TRUE(m_listenerManager.removeLongPressListener(key, &listener));

    Listener* actualListener = nullptr;
    EXPECT_FALSE(m_listenerManager.getLongPressListener(key, actualListener));
}

TEST_F(ListenerManagerTest, RemoveNonExistentShortPressListener)
{
    EKey key = SCREEN_OFF;
    Listener listener;
    EXPECT_FALSE(m_listenerManager.removeShortPressListener(key, &listener));
}

TEST_F(ListenerManagerTest, RemoveNonExistentLongPressListener)
{
    EKey key = SCREEN_OFF;
    Listener listener;
    EXPECT_FALSE(m_listenerManager.removeLongPressListener(key, &listener));
}

TEST_F(ListenerManagerTest, RemoveWrongShortPressListener)
{
    EKey key = SCREEN_OFF;
    Listener listener1;
    Listener listener2;

    EXPECT_EQ(m_listenerManager.addShortPressListener(key, &listener1), common::Error::ERR_SUCCESS);
    EXPECT_FALSE(m_listenerManager.removeShortPressListener(key, &listener2));
}

TEST_F(ListenerManagerTest, RemoveWrongLongPressListener)
{
    EKey key = SCREEN_OFF;
    Listener listener1;
    Listener listener2;

    EXPECT_EQ(m_listenerManager.addLongPressListener(key, &listener1), common::Error::ERR_SUCCESS);
    EXPECT_FALSE(m_listenerManager.removeLongPressListener(key, &listener2));
}

TEST_F(ListenerManagerTest, RemoveListener)
{
    EKey key1 = BROWSE_ENTER;
    EKeyPriority priority1 = PRIORITY_FOREGROUND;
    EKey key2 = SCREEN_OFF;
    EKeyPriority priority2 = PRIORITY_OVERLAY;
    Listener listener;

    EXPECT_EQ(m_listenerManager.addPressListener(key1, priority1, &listener),
              common::Error::ERR_SUCCESS);
    EXPECT_EQ(m_listenerManager.addPressListener(key2, priority2, &listener),
              common::Error::ERR_SUCCESS);
    EXPECT_EQ(m_listenerManager.addShortPressListener(key2, &listener), common::Error::ERR_SUCCESS);
    EXPECT_EQ(m_listenerManager.addLongPressListener(key2, &listener), common::Error::ERR_SUCCESS);
    EXPECT_TRUE(m_listenerManager.removeListener(&listener));

    Listener* actualListener = nullptr;
    EKeyPriority actualPriority = PRIORITY_MAX;
    EXPECT_FALSE(m_listenerManager.getShortPressListener(key2, actualListener));
    EXPECT_FALSE(m_listenerManager.getLongPressListener(key2, actualListener));
    EXPECT_FALSE(m_listenerManager.getPressListener(key1, actualPriority, actualListener));
    EXPECT_FALSE(m_listenerManager.getPressListener(key2, actualPriority, actualListener));

    EXPECT_FALSE(m_listenerManager.isSubscribed(key1, &listener));
    EXPECT_FALSE(m_listenerManager.isSubscribed(key2, &listener));
}

TEST_F(ListenerManagerTest, RemoveListenerOneOfTwo)
{
    EKey key1 = BROWSE_ENTER;
    EKeyPriority priority1 = PRIORITY_FOREGROUND;
    Listener listener1;

    EKey key2 = SCREEN_OFF;
    EKeyPriority priority2 = PRIORITY_OVERLAY;
    Listener listener2;

    EXPECT_EQ(m_listenerManager.addPressListener(key1, priority1, &listener1),
              common::Error::ERR_SUCCESS);
    EXPECT_EQ(m_listenerManager.addPressListener(key2, priority2, &listener2),
              common::Error::ERR_SUCCESS);
    EXPECT_EQ(m_listenerManager.addShortPressListener(key1, &listener1),
              common::Error::ERR_SUCCESS);
    EXPECT_EQ(m_listenerManager.addShortPressListener(key2, &listener2),
              common::Error::ERR_SUCCESS);
    EXPECT_EQ(m_listenerManager.addLongPressListener(key1, &listener1), common::Error::ERR_SUCCESS);
    EXPECT_EQ(m_listenerManager.addLongPressListener(key2, &listener2), common::Error::ERR_SUCCESS);
    EXPECT_TRUE(m_listenerManager.removeListener(&listener2));

    Listener* actualListener = nullptr;
    EXPECT_TRUE(m_listenerManager.getShortPressListener(key1, actualListener));
    EXPECT_FALSE(m_listenerManager.getShortPressListener(key2, actualListener));
    EXPECT_TRUE(m_listenerManager.getLongPressListener(key1, actualListener));
    EXPECT_FALSE(m_listenerManager.getLongPressListener(key2, actualListener));

    EXPECT_TRUE(m_listenerManager.isSubscribed(key1, &listener1));
    EXPECT_FALSE(m_listenerManager.isSubscribed(key2, &listener2));
}

TEST_F(ListenerManagerTest, IsSubscribedAnotherListener)
{
    EKey key = BROWSE_ENTER;
    EKeyPriority priority = PRIORITY_FOREGROUND;
    Listener listener1;
    Listener listener2;

    EXPECT_EQ(m_listenerManager.addPressListener(key, priority, &listener1),
              common::Error::ERR_SUCCESS);
    EXPECT_FALSE(m_listenerManager.isSubscribed(key, &listener2));
}

TEST_F(ListenerManagerTest, RemoveOnlyShortPressListener)
{
    EKey key = SCREEN_OFF;
    Listener listener;

    EXPECT_EQ(m_listenerManager.addShortPressListener(key, &listener), common::Error::ERR_SUCCESS);
    EXPECT_TRUE(m_listenerManager.removeListener(&listener));
}

TEST_F(ListenerManagerTest, RemoveOnlyLongPressListener)
{
    EKey key = SCREEN_OFF;
    Listener listener;

    EXPECT_EQ(m_listenerManager.addLongPressListener(key, &listener), common::Error::ERR_SUCCESS);
    EXPECT_TRUE(m_listenerManager.removeListener(&listener));
}

TEST_F(ListenerManagerTest, AddPressListener_monitoredOnlyKey)
{
    EKey monitoredKey = POWER;
    EKeyPriority priority = PRIORITY_FOREGROUND;
    Listener listener;

    EXPECT_EQ(m_listenerManager.addPressListener(monitoredKey, priority, &listener),
              common::Error::ERR_ACCESS_DENIED);
}

TEST_F(ListenerManagerTest, AddShortPressListener_monitoredOnlyKey)
{
    EKey monitoredKey = POWER;
    Listener listener;

    EXPECT_EQ(m_listenerManager.addShortPressListener(monitoredKey, &listener),
              common::Error::ERR_ACCESS_DENIED);
}

TEST_F(ListenerManagerTest, AddLongPressListener_monitoredOnlyKey)
{
    EKey monitoredKey = POWER;
    Listener listener;

    EXPECT_EQ(m_listenerManager.addLongPressListener(monitoredKey, &listener),
              common::Error::ERR_ACCESS_DENIED);
}

}  // namespace impl
}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
