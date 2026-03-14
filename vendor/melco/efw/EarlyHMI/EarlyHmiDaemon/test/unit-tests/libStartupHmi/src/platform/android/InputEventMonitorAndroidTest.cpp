/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "gmock/gmock.h"
#include <gtest/gtest.h>

#include "EventQueue.h"
#include "InputEventMonitorAndroid.h"
#include "TouchEvent.h"

#include "DisplayViewport.h"
#include "EarlyHMIDaemonLog.h"
#include "InputDevice.h"
#include "InputListener.h"
#include "LogChecker.h"
#include "utils/String8.h"
#include "utils/Vector.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace test {

// using namespace ::com::mitsubishielectric::ahu::earlyhmi::lib;
using ::android::DisplayViewport;
using ::android::InputDeviceIdentifier;
using ::android::InputDeviceInfo;
using ::android::InputReader;
using ::android::InputReaderConfiguration;
using ::android::NotifyConfigurationChangedArgs;
using ::android::NotifyDeviceResetArgs;
using ::android::NotifyKeyArgs;
using ::android::NotifyMotionArgs;
using ::android::NotifySwitchArgs;
using ::android::String8;
using ::android::TouchAffineTransformation;
using ::android::Vector;
using ::android::ViewportType;
using com::mitsubishielectric::ahu::earlyhmi::impl::LogId::
    InputEventMonitorAndroid_startthread_info;
using ::com::mitsubishielectric::ahu::earlyhmi::lib::Event;
using ::com::mitsubishielectric::ahu::earlyhmi::lib::EventQueue;
using ::com::mitsubishielectric::ahu::earlyhmi::lib::InputEventMonitorAndroid;
using ::com::mitsubishielectric::ahu::earlyhmi::lib::TouchEvent;
using ::testing::internal::CaptureStdout;
using ::testing::internal::GetCapturedStdout;

static int32_t STUB_SCREEN_RESOLUTION_WIDTH = 1280;
static int32_t STUB_SCREEN_RESOLUTION_HEIGHT = 768;
static const uint32_t STUB_TOUCH_POSITION_X = 127;
static const uint32_t STUB_TOUCH_POSITION_Y = 256;
static const unsigned long STUB_TOUCH_TIME = 65535;
static const int STUB_INVALID_TOUCH_EVENT = 99;

class MockInputEventMonitorAndroid : public InputEventMonitorAndroid {
public:
    MockInputEventMonitorAndroid(std::shared_ptr<EventQueue> eventQueue,
                                 int32_t displayHeight,
                                 int32_t displayWidth)
        : InputEventMonitorAndroid(eventQueue, displayHeight, displayWidth)
    {
    }

    ~MockInputEventMonitorAndroid() = default;

    bool invokeInitializePlatform() { return initializePlatform(); }

    void invokeDoStartMonitoring() { doStartMonitoring(); }

    void invokeDoStopMonitoring() { doStopMonitoring(); }
};

TEST(libStartupHMI_Platform_Main_DRM, testInitInputEventMonitorAndroid)
{
    auto queue = std::make_shared<EventQueue>();
    auto monitorObj = new InputEventMonitorAndroid(queue, STUB_SCREEN_RESOLUTION_WIDTH,
                                                   STUB_SCREEN_RESOLUTION_HEIGHT);

    delete monitorObj;
}

TEST(libStartupHMI_Platform_Main_DRM, testInitializePlatform)
{
    auto queue = std::make_shared<EventQueue>();
    MockInputEventMonitorAndroid mockObj(queue, STUB_SCREEN_RESOLUTION_HEIGHT,
                                         STUB_SCREEN_RESOLUTION_WIDTH);

    ASSERT_TRUE(mockObj.invokeInitializePlatform());
}

TEST(libStartupHMI_Platform_Main_DRM, testDoStartMonitoringDoStopMonitoring)
{
    auto queue = std::make_shared<EventQueue>();
    MockInputEventMonitorAndroid mockObj(queue, STUB_SCREEN_RESOLUTION_HEIGHT,
                                         STUB_SCREEN_RESOLUTION_WIDTH);

    mockObj.invokeInitializePlatform();

    getLogChecker().clear();

    mockObj.invokeDoStartMonitoring();
    sleep(1);
    mockObj.invokeDoStopMonitoring();

    ASSERT_TRUE(getLogChecker().check(InputEventMonitorAndroid_startthread_info));
}

TEST(libStartupHMI_Platform_Main_DRM, testDoStopMonitoringNotStarted)
{
    auto queue = std::make_shared<EventQueue>();
    MockInputEventMonitorAndroid mockObj(queue, STUB_SCREEN_RESOLUTION_HEIGHT,
                                         STUB_SCREEN_RESOLUTION_WIDTH);

    mockObj.invokeInitializePlatform();

    mockObj.invokeDoStopMonitoring();
}

TEST(libStartupHMI_Platform_Main_DRM, testGetReaderConfiguration)
{
    InputReaderConfiguration testConfig;
    DisplayViewport expectedViewport;
    expectedViewport.displayId = 0;
    expectedViewport.orientation = 0;
    expectedViewport.logicalLeft = 0;
    expectedViewport.logicalTop = 0;
    expectedViewport.logicalRight = STUB_SCREEN_RESOLUTION_WIDTH;
    expectedViewport.logicalBottom = STUB_SCREEN_RESOLUTION_HEIGHT;
    expectedViewport.physicalLeft = 0;
    expectedViewport.physicalTop = 0;
    expectedViewport.physicalRight = STUB_SCREEN_RESOLUTION_WIDTH;
    expectedViewport.physicalBottom = STUB_SCREEN_RESOLUTION_HEIGHT;
    expectedViewport.deviceWidth = STUB_SCREEN_RESOLUTION_WIDTH;
    expectedViewport.deviceHeight = STUB_SCREEN_RESOLUTION_HEIGHT;
    expectedViewport.uniqueId = "";

    auto queue = std::make_shared<EventQueue>();
    MockInputEventMonitorAndroid mockObj(queue, STUB_SCREEN_RESOLUTION_HEIGHT,
                                         STUB_SCREEN_RESOLUTION_WIDTH);

    mockObj.invokeInitializePlatform();

    InputReader::inputPolicy->getReaderConfiguration(&testConfig);

    ASSERT_EQ(expectedViewport.displayId, testConfig.viewportSetup.displayId);
    ASSERT_EQ(expectedViewport.orientation, testConfig.viewportSetup.orientation);

    ASSERT_EQ(expectedViewport.logicalLeft, testConfig.viewportSetup.logicalLeft);

    ASSERT_EQ(expectedViewport.logicalTop, testConfig.viewportSetup.logicalTop);
    ASSERT_EQ(expectedViewport.logicalRight, testConfig.viewportSetup.logicalRight);
    ASSERT_EQ(expectedViewport.logicalBottom, testConfig.viewportSetup.logicalBottom);
    ASSERT_EQ(expectedViewport.physicalLeft, testConfig.viewportSetup.physicalLeft);
    ASSERT_EQ(expectedViewport.physicalTop, testConfig.viewportSetup.physicalTop);
    ASSERT_EQ(expectedViewport.physicalRight, testConfig.viewportSetup.physicalRight);
    ASSERT_EQ(expectedViewport.physicalBottom, testConfig.viewportSetup.physicalBottom);
    ASSERT_EQ(expectedViewport.deviceWidth, testConfig.viewportSetup.deviceWidth);
    ASSERT_EQ(expectedViewport.deviceHeight, testConfig.viewportSetup.deviceHeight);
    ASSERT_EQ(expectedViewport.uniqueId, testConfig.viewportSetup.uniqueId);

    ASSERT_TRUE(testConfig.pointerGesturesEnabled);
    ASSERT_EQ((int)testConfig.viewportTypeSetup, (int)ViewportType::VIEWPORT_INTERNAL);
}

TEST(libStartupHMI_Platform_Main_DRM, testObtainPointerController)
{
    auto queue = std::make_shared<EventQueue>();
    MockInputEventMonitorAndroid mockObj(queue, STUB_SCREEN_RESOLUTION_HEIGHT,
                                         STUB_SCREEN_RESOLUTION_WIDTH);

    mockObj.invokeInitializePlatform();

    ASSERT_EQ(InputReader::inputPolicy->obtainPointerController(0), nullptr);
}

TEST(libStartupHMI_Platform_Main_DRM, testNotifyInputDevicesChanged)
{
    Vector<InputDeviceInfo> dummyVector;
    auto queue = std::make_shared<EventQueue>();
    MockInputEventMonitorAndroid mockObj(queue, STUB_SCREEN_RESOLUTION_HEIGHT,
                                         STUB_SCREEN_RESOLUTION_WIDTH);

    mockObj.invokeInitializePlatform();

    InputReader::inputPolicy->notifyInputDevicesChanged(dummyVector);
}

TEST(libStartupHMI_Platform_Main_DRM, testGetKeyboardLayoutOverlay)
{
    InputDeviceIdentifier dummyIdentifier;
    auto queue = std::make_shared<EventQueue>();
    MockInputEventMonitorAndroid mockObj(queue, STUB_SCREEN_RESOLUTION_HEIGHT,
                                         STUB_SCREEN_RESOLUTION_WIDTH);

    mockObj.invokeInitializePlatform();

    ASSERT_EQ(InputReader::inputPolicy->getKeyboardLayoutOverlay(dummyIdentifier), nullptr);
}

TEST(libStartupHMI_Platform_Main_DRM, testGetDeviceAlias)
{
    InputDeviceIdentifier dummyIdentifier;
    auto queue = std::make_shared<EventQueue>();
    MockInputEventMonitorAndroid mockObj(queue, STUB_SCREEN_RESOLUTION_HEIGHT,
                                         STUB_SCREEN_RESOLUTION_WIDTH);

    mockObj.invokeInitializePlatform();

    ASSERT_EQ(InputReader::inputPolicy->getDeviceAlias(dummyIdentifier), String8(""));
}

TEST(libStartupHMI_Platform_Main_DRM, testGetTouchAffineTransformation)
{
    TouchAffineTransformation dummyAffine;
    auto queue = std::make_shared<EventQueue>();
    MockInputEventMonitorAndroid mockObj(queue, STUB_SCREEN_RESOLUTION_HEIGHT,
                                         STUB_SCREEN_RESOLUTION_WIDTH);

    mockObj.invokeInitializePlatform();

    auto resultAffine = InputReader::inputPolicy->getTouchAffineTransformation(String8(""), 0);

    ASSERT_EQ(memcmp(&resultAffine, &dummyAffine, sizeof(TouchAffineTransformation)), 0);
}

TEST(libStartupHMI_Platform_Main_DRM, testNotifyConfigurationChanged)
{
    NotifyConfigurationChangedArgs dummyArgs;
    auto queue = std::make_shared<EventQueue>();
    MockInputEventMonitorAndroid mockObj(queue, STUB_SCREEN_RESOLUTION_HEIGHT,
                                         STUB_SCREEN_RESOLUTION_WIDTH);

    mockObj.invokeInitializePlatform();

    InputReader::inputListener->notifyConfigurationChanged(&dummyArgs);
}

TEST(libStartupHMI_Platform_Main_DRM, testNotifyKey)
{
    NotifyKeyArgs dummyArgs;
    auto queue = std::make_shared<EventQueue>();
    MockInputEventMonitorAndroid mockObj(queue, STUB_SCREEN_RESOLUTION_HEIGHT,
                                         STUB_SCREEN_RESOLUTION_WIDTH);

    mockObj.invokeInitializePlatform();

    InputReader::inputListener->notifyKey(&dummyArgs);
}

TEST(libStartupHMI_Platform_Main_DRM, testnotifyMotionUp)
{
    NotifyMotionArgs dummyArgs;
    auto queue = std::make_shared<EventQueue>();
    MockInputEventMonitorAndroid mockObj(queue, STUB_SCREEN_RESOLUTION_HEIGHT,
                                         STUB_SCREEN_RESOLUTION_WIDTH);

    mockObj.invokeInitializePlatform();

    dummyArgs.action = AMOTION_EVENT_ACTION_UP;
    dummyArgs.pointerCoords[0].setX(STUB_TOUCH_POSITION_X);
    dummyArgs.pointerCoords[0].setY(STUB_TOUCH_POSITION_Y);
    dummyArgs.downTime = STUB_TOUCH_TIME;

    InputReader::inputListener->notifyMotion(&dummyArgs);

    std::shared_ptr<Event> event = queue->getNextEvent();

    ASSERT_NE(event, nullptr);
    ASSERT_EQ(event->getEventType(), Event::EventType_TouchEvent);

    std::shared_ptr<TouchEvent> touchEvent = std::static_pointer_cast<TouchEvent>(event);

    ASSERT_EQ(touchEvent->getX(), STUB_TOUCH_POSITION_X);
    ASSERT_EQ(touchEvent->getY(), STUB_TOUCH_POSITION_Y);
    ASSERT_EQ(touchEvent->getTime(), STUB_TOUCH_TIME);
    ASSERT_EQ(touchEvent->getAction(), TouchEvent::ACTION_BUTTON_RELEASE);
}

TEST(libStartupHMI_Platform_Main_DRM, testnotifyMotionDown)
{
    NotifyMotionArgs dummyArgs;
    auto queue = std::make_shared<EventQueue>();
    MockInputEventMonitorAndroid mockObj(queue, STUB_SCREEN_RESOLUTION_HEIGHT,
                                         STUB_SCREEN_RESOLUTION_WIDTH);
    mockObj.invokeInitializePlatform();

    dummyArgs.action = AMOTION_EVENT_ACTION_DOWN;
    dummyArgs.pointerCoords[0].setX(STUB_TOUCH_POSITION_X);
    dummyArgs.pointerCoords[0].setY(STUB_TOUCH_POSITION_Y);
    dummyArgs.downTime = STUB_TOUCH_TIME;

    InputReader::inputListener->notifyMotion(&dummyArgs);

    std::shared_ptr<Event> event = queue->getNextEvent();

    ASSERT_NE(event, nullptr);
    ASSERT_EQ(event->getEventType(), Event::EventType_TouchEvent);

    std::shared_ptr<TouchEvent> touchEvent = std::static_pointer_cast<TouchEvent>(event);

    ASSERT_EQ(touchEvent->getX(), STUB_TOUCH_POSITION_X);
    ASSERT_EQ(touchEvent->getY(), STUB_TOUCH_POSITION_Y);
    ASSERT_EQ(touchEvent->getTime(), STUB_TOUCH_TIME);
    ASSERT_EQ(touchEvent->getAction(), TouchEvent::ACTION_BUTTON_PRESS);
}

TEST(libStartupHMI_Platform_Main_DRM, testnotifyMotionDefault)
{
    NotifyMotionArgs dummyArgs;
    auto queue = std::make_shared<EventQueue>();
    MockInputEventMonitorAndroid mockObj(queue, STUB_SCREEN_RESOLUTION_HEIGHT,
                                         STUB_SCREEN_RESOLUTION_WIDTH);
    mockObj.invokeInitializePlatform();

    dummyArgs.action = STUB_INVALID_TOUCH_EVENT;

    InputReader::inputListener->notifyMotion(&dummyArgs);

    std::shared_ptr<Event> event = queue->getNextEvent();

    ASSERT_EQ(event, nullptr);
}

TEST(libStartupHMI_Platform_Main_DRM, testNotifySwitch)
{
    NotifySwitchArgs dummyArgs;
    auto queue = std::make_shared<EventQueue>();
    MockInputEventMonitorAndroid mockObj(queue, STUB_SCREEN_RESOLUTION_HEIGHT,
                                         STUB_SCREEN_RESOLUTION_WIDTH);
    mockObj.invokeInitializePlatform();

    InputReader::inputListener->notifySwitch(&dummyArgs);
}

TEST(libStartupHMI_Platform_Main_DRM, testNotifyDeviceReset)
{
    NotifyDeviceResetArgs dummyArgs;
    auto queue = std::make_shared<EventQueue>();
    MockInputEventMonitorAndroid mockObj(queue, STUB_SCREEN_RESOLUTION_HEIGHT,
                                         STUB_SCREEN_RESOLUTION_WIDTH);
    mockObj.invokeInitializePlatform();

    InputReader::inputListener->notifyDeviceReset(&dummyArgs);
}

}  // namespace test
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
