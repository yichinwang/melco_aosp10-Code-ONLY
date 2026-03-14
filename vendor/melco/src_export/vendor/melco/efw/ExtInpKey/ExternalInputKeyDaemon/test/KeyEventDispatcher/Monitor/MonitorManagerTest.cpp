/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MonitorManager.h"
#include "UUID.h"

#include <gtest/gtest.h>
#include <memory>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {
namespace impl {

using Listener = common::UUID;

class MonitorManagerTest : public ::testing::Test {
protected:
    MonitorManagerTest()
        : mKey(BROWSE_ENTER)
        , mMonitorManager(std::make_unique<MonitorManager<Listener>>())
    {
    }

    const EKey mKey;
    Listener mListener;
    Listener mListener2;

    std::unique_ptr<MonitorManager<Listener>> mMonitorManager;
};

TEST_F(MonitorManagerTest, getMonitorListeners_keyNotFound)
{
    std::vector<Listener> emptyListeners;

    ASSERT_EQ(mMonitorManager->getMonitorListeners(mKey), emptyListeners);
}

TEST_F(MonitorManagerTest, removeMonitorListener_listenerNotFound)
{
    ASSERT_FALSE(mMonitorManager->removeMonitorListener(mListener));
}

TEST_F(MonitorManagerTest, addMonitorListener_success)
{
    ASSERT_TRUE(mMonitorManager->addMonitorListener(mKey, mListener));
}

TEST_F(MonitorManagerTest, addMonitorListener_anotherListenerSuccess)
{
    ASSERT_TRUE(mMonitorManager->addMonitorListener(mKey, mListener));
    ASSERT_TRUE(mMonitorManager->addMonitorListener(mKey, mListener2));
}

TEST_F(MonitorManagerTest, addMonitorListener_alreadySubscribed)
{
    ASSERT_TRUE(mMonitorManager->addMonitorListener(mKey, mListener));
    ASSERT_FALSE(mMonitorManager->addMonitorListener(mKey, mListener));
}

TEST_F(MonitorManagerTest, getMonitorListeners_keyFound)
{
    std::vector<Listener> expectedListeners{mListener};

    ASSERT_TRUE(mMonitorManager->addMonitorListener(mKey, mListener));
    ASSERT_EQ(mMonitorManager->getMonitorListeners(mKey), expectedListeners);
}

TEST_F(MonitorManagerTest, removeMonitorListener_listenerFound)
{
    ASSERT_TRUE(mMonitorManager->addMonitorListener(mKey, mListener));
    ASSERT_TRUE(mMonitorManager->removeMonitorListener(mListener));
}

TEST_F(MonitorManagerTest, removeMonitorListener_removeAnotherListener)
{
    ASSERT_TRUE(mMonitorManager->addMonitorListener(mKey, mListener));
    ASSERT_FALSE(mMonitorManager->removeMonitorListener(mListener2));
}

TEST_F(MonitorManagerTest, removeMonitorKeyListener_keyNotFound)
{
    ASSERT_FALSE(mMonitorManager->removeMonitorKeyListener(mKey, mListener));
}

TEST_F(MonitorManagerTest, removeMonitorKeyListener_success)
{
    ASSERT_TRUE(mMonitorManager->addMonitorListener(mKey, mListener));
    ASSERT_TRUE(mMonitorManager->removeMonitorKeyListener(mKey, mListener));
}

TEST_F(MonitorManagerTest, removeMonitorKeyListener_removeAnotherListener)
{
    ASSERT_TRUE(mMonitorManager->addMonitorListener(mKey, mListener));
    ASSERT_FALSE(mMonitorManager->removeMonitorKeyListener(mKey, mListener2));
}

}  // namespace impl
}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
