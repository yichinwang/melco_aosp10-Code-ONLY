/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "InputEventMonitor.h"
#include "InputEventMonitorEarlyDrm.h"
#include "gmock/gmock.h"
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

using ::testing::Return;

class MockInputEventMonitor : public InputEventMonitor {
public:
    std::shared_ptr<EventQueue> m_eventQueue;
    bool m_StartedFlag;

    MockInputEventMonitor(std::shared_ptr<EventQueue> eventQueue)
        : InputEventMonitor(eventQueue)
        , m_eventQueue(eventQueue)
        , m_StartedFlag(false)
    {
    }

    MOCK_METHOD0(mockInitializePlatform, bool());
    MOCK_METHOD0(mockDoStartMonitoring, void());
    MOCK_METHOD0(mockDoStopMonitoring, void());

    bool initializePlatform() override { return mockInitializePlatform(); }

    void doStartMonitoring() override { mockDoStartMonitoring(); }

    void doStopMonitoring() override { mockDoStopMonitoring(); }
};

TEST(libStartupHMI_Platform_Integration, testInitInputEventMonitor)
{
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    MockInputEventMonitor mockInputEventMonitor(eventQueue);

    EXPECT_CALL(mockInputEventMonitor, mockInitializePlatform()).WillOnce(Return(true));
    ASSERT_TRUE(mockInputEventMonitor.initialize());
    ASSERT_FALSE(mockInputEventMonitor.isStarted());
}

TEST(libStartupHMI_Platform_Integration, testStartMonitoring)
{
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    MockInputEventMonitor mockInputEventMonitor(eventQueue);

    EXPECT_CALL(mockInputEventMonitor, mockInitializePlatform()).WillOnce(Return(true));
    EXPECT_CALL(mockInputEventMonitor, mockDoStartMonitoring());

    ASSERT_TRUE(mockInputEventMonitor.initialize());

    mockInputEventMonitor.startMonitoring();

    ASSERT_TRUE(mockInputEventMonitor.isStarted());
}

TEST(libStartupHMI_Platform_Integration, testInitFalse)
{
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    MockInputEventMonitor mockInputEventMonitor(eventQueue);

    EXPECT_CALL(mockInputEventMonitor, mockInitializePlatform()).WillOnce(Return(false));
    ASSERT_FALSE(mockInputEventMonitor.initialize());
}

TEST(libStartupHMI_Platform_Integration, testStartMonitoringTwice)
{
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    MockInputEventMonitor mockInputEventMonitor(eventQueue);

    EXPECT_CALL(mockInputEventMonitor, mockInitializePlatform()).WillOnce(Return(true));
    EXPECT_CALL(mockInputEventMonitor, mockDoStartMonitoring());

    ASSERT_TRUE(mockInputEventMonitor.initialize());

    mockInputEventMonitor.startMonitoring();
    ASSERT_TRUE(mockInputEventMonitor.isStarted());
    mockInputEventMonitor.startMonitoring();
    ASSERT_TRUE(mockInputEventMonitor.isStarted());
}

TEST(libStartupHMI_Platform_Integration, testStopMonitoring)
{
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    MockInputEventMonitor mockInputEventMonitor(eventQueue);

    EXPECT_CALL(mockInputEventMonitor, mockInitializePlatform()).WillOnce(Return(true));
    EXPECT_CALL(mockInputEventMonitor, mockDoStartMonitoring());
    EXPECT_CALL(mockInputEventMonitor, mockDoStopMonitoring());

    ASSERT_TRUE(mockInputEventMonitor.initialize());

    mockInputEventMonitor.startMonitoring();
    ASSERT_TRUE(mockInputEventMonitor.isStarted());
    mockInputEventMonitor.stopMonitoring();
    ASSERT_FALSE(mockInputEventMonitor.isStarted());
}

TEST(libStartupHMI_Platform_Integration, testStopMonitoringTwice)
{
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    MockInputEventMonitor mockInputEventMonitor(eventQueue);

    EXPECT_CALL(mockInputEventMonitor, mockInitializePlatform()).WillOnce(Return(true));
    EXPECT_CALL(mockInputEventMonitor, mockDoStartMonitoring());
    EXPECT_CALL(mockInputEventMonitor, mockDoStopMonitoring());

    ASSERT_TRUE(mockInputEventMonitor.initialize());

    mockInputEventMonitor.startMonitoring();
    ASSERT_TRUE(mockInputEventMonitor.isStarted());
    mockInputEventMonitor.stopMonitoring();
    ASSERT_FALSE(mockInputEventMonitor.isStarted());
    mockInputEventMonitor.stopMonitoring();
    ASSERT_FALSE(mockInputEventMonitor.isStarted());
}

}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
