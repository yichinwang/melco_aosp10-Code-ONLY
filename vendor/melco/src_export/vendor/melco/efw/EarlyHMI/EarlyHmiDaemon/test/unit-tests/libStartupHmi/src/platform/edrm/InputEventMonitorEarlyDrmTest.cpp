/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "gmock/gmock.h"

#include "EventQueue.h"
#include "InputEventMonitorEarlyDrm.h"
#include "TouchEvent.h"

#include "DisplayViewport.h"
#include "EarlyHMIDaemonLog.h"
#include "InputDevice.h"
#include "InputListener.h"
#include "InputReader.h"
#include "LogChecker.h"
#include "MockIFileSystemProvider.h"
#include "utils/String8.h"
#include "utils/Vector.h"

#include <sys/inotify.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace test {

using namespace ::com::mitsubishielectric::ahu::earlyhmi::lib;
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

using com::mitsubishielectric::ahu::earlyhmi::impl::LogId::InputEventMonitorEarlyDrm_addwatch_error;
using com::mitsubishielectric::ahu::earlyhmi::impl::LogId::
    InputEventMonitorEarlyDrm_readevent_error;
using com::mitsubishielectric::ahu::earlyhmi::impl::LogId::
    InputEventMonitorEarlyDrm_stopthread_info;

using ::com::mitsubishielectric::ahu::earlyhmi::lib::Event;
using ::com::mitsubishielectric::ahu::earlyhmi::lib::EventQueue;
using ::com::mitsubishielectric::ahu::earlyhmi::lib::InputEventMonitorEarlyDrm;
using ::com::mitsubishielectric::ahu::earlyhmi::lib::MockIFileSystemProvider;
using ::com::mitsubishielectric::ahu::earlyhmi::lib::TouchEvent;
using ::com::mitsubishielectric::ahu::earlyhmi::test::getLogChecker;

using ::testing::_;
using ::testing::DoAll;
using ::testing::NiceMock;
using ::testing::Return;
using ::testing::SetArgReferee;

class MockInputEventMonitorEarlyDrm : public InputEventMonitorEarlyDrm {
public:
    std::shared_ptr<EventQueue> m_eventQueue;
    bool m_StartedFlag;

    MockInputEventMonitorEarlyDrm(std::shared_ptr<EventQueue> eventQueue)
        : InputEventMonitorEarlyDrm(eventQueue)
        , m_eventQueue(eventQueue)
        , m_StartedFlag(true)
    {
    }

    bool initializePlatform() override { return InputEventMonitorEarlyDrm::initializePlatform(); }

    void doStartMonitoring() override { InputEventMonitorEarlyDrm::doStartMonitoring(); }

    void doStopMonitoring() override { InputEventMonitorEarlyDrm::doStopMonitoring(); }
};

static const int INOTIFY_FD = 3;
static const int EVENT_FD = 4;

class InputEventMonitorEarlyDrmTest : public ::testing::Test {
protected:
    MockFileSystemHolder mFileSystem;
};

void setupEventInputDevice(MockIFileSystemProvider& fileSystem)
{
    std::vector<std::string> deviceFiles = {"input1"};
    EXPECT_CALL(fileSystem, inotify_init).WillOnce(Return(INOTIFY_FD));
    EXPECT_CALL(fileSystem, inotify_add_watch).WillOnce(Return(true));
    EXPECT_CALL(fileSystem, getFileList)
        .WillOnce(DoAll(SetArgReferee<1>(deviceFiles), Return(true)));
    EXPECT_CALL(fileSystem, open("/dev/input/input1", _)).WillOnce(Return(EVENT_FD));
    EXPECT_CALL(fileSystem, poll).WillRepeatedly([](pollfd* array, int size, int timeout) {
        array[1].revents = POLLIN;
        return 1;
    });
}

TEST_F(InputEventMonitorEarlyDrmTest, testInputEventMonitorInit)
{
    auto queue = std::make_shared<EventQueue>();
    auto monitorObj = new InputEventMonitorEarlyDrm(queue);

    delete monitorObj;
}

TEST_F(InputEventMonitorEarlyDrmTest, InputEventMonitorEarlyDrmFailedToAddWatch)
{
    EXPECT_CALL(*mFileSystem, inotify_init).WillOnce(Return(INOTIFY_FD));
    EXPECT_CALL(*mFileSystem, inotify_add_watch).WillOnce(Return(-1));
    EXPECT_CALL(*mFileSystem, poll).WillRepeatedly(Return(0));

    getLogChecker().clear();
    auto queue = std::make_shared<EventQueue>();
    std::shared_ptr<InputEventMonitorEarlyDrm> monitor =
        std::make_shared<InputEventMonitorEarlyDrm>(queue);
    monitor->initialize();
    monitor->startMonitoring();
    std::this_thread::sleep_for(std::chrono::milliseconds(100));
    monitor->stopMonitoring();

    EXPECT_TRUE(getLogChecker().check(InputEventMonitorEarlyDrm_addwatch_error));
    ASSERT_EQ(queue->getNextEvent(), nullptr);
}

TEST_F(InputEventMonitorEarlyDrmTest, InputEventMonitorEarlyDrmPollEventDevicesEmptyDeviceSet)
{
    EXPECT_CALL(*mFileSystem, inotify_init).WillOnce(Return(INOTIFY_FD));
    EXPECT_CALL(*mFileSystem, inotify_add_watch).WillOnce(Return(1));
    EXPECT_CALL(*mFileSystem, getFileList).WillOnce(Return(true));
    EXPECT_CALL(*mFileSystem, poll).WillRepeatedly(Return(0));

    auto queue = std::make_shared<EventQueue>();
    std::shared_ptr<InputEventMonitorEarlyDrm> monitor =
        std::make_shared<InputEventMonitorEarlyDrm>(queue);
    monitor->initialize();
    monitor->startMonitoring();
    std::this_thread::sleep_for(std::chrono::milliseconds(100));
    monitor->stopMonitoring();

    ASSERT_EQ(queue->getNextEvent(), nullptr);
}

TEST_F(InputEventMonitorEarlyDrmTest, InputEventMonitorEarlyDrmUpdateDeviceListFailedToRead)
{
    EXPECT_CALL(*mFileSystem, inotify_init).WillOnce(Return(INOTIFY_FD));
    EXPECT_CALL(*mFileSystem, inotify_add_watch).WillOnce(Return(true));
    EXPECT_CALL(*mFileSystem, getFileList).WillOnce(Return(true));
    EXPECT_CALL(*mFileSystem, poll)
        .WillOnce([](pollfd* array, int size, int timeout) {
            array[0].revents = POLLIN;
            return 1;
        })
        .WillRepeatedly(Return(0));
    EXPECT_CALL(*mFileSystem, read).WillOnce(Return(0));

    getLogChecker().clear();
    auto queue = std::make_shared<EventQueue>();
    std::shared_ptr<InputEventMonitorEarlyDrm> monitor =
        std::make_shared<InputEventMonitorEarlyDrm>(queue);
    monitor->initialize();
    monitor->startMonitoring();
    std::this_thread::sleep_for(std::chrono::milliseconds(100));
    monitor->stopMonitoring();

    EXPECT_TRUE(getLogChecker().check(InputEventMonitorEarlyDrm_readevent_error));
    ASSERT_EQ(queue->getNextEvent(), nullptr);
}

TEST_F(InputEventMonitorEarlyDrmTest, InputEventMonitorEarlyDrmUpdateDeviceListLenZero)
{
    EXPECT_CALL(*mFileSystem, inotify_init).WillOnce(Return(INOTIFY_FD));
    EXPECT_CALL(*mFileSystem, inotify_add_watch).WillOnce(Return(true));
    EXPECT_CALL(*mFileSystem, getFileList).WillOnce(Return(true));
    EXPECT_CALL(*mFileSystem, poll)
        .WillOnce([](pollfd* array, int size, int timeout) {
            array[0].revents = POLLIN;
            return true;
        })
        .WillRepeatedly(Return(false));
    EXPECT_CALL(*mFileSystem, read)
        .WillOnce([](int fd, void* buf, size_t len) {
            memset(buf, 0, sizeof(inotify_event));
            return sizeof(inotify_event);
        })
        .WillRepeatedly(Return(0));

    auto queue = std::make_shared<EventQueue>();
    std::shared_ptr<InputEventMonitorEarlyDrm> monitor =
        std::make_shared<InputEventMonitorEarlyDrm>(queue);
    monitor->initialize();
    monitor->startMonitoring();
    std::this_thread::sleep_for(std::chrono::milliseconds(100));
    monitor->stopMonitoring();

    ASSERT_EQ(queue->getNextEvent(), nullptr);
}

TEST_F(InputEventMonitorEarlyDrmTest, InputEventMonitorEarlyDrmTouchReleased)
{
    setupEventInputDevice(*mFileSystem);

    EXPECT_CALL(*mFileSystem, read(EVENT_FD, _, _))
        .WillOnce([](int fd, void* buf, size_t len) {
            *(input_event*)buf = {.type = EV_ABS, .code = ABS_MT_TRACKING_ID, .value = -1};
            return sizeof(input_event);
        })
        .WillOnce([](int fd, void* buf, size_t len) {
            *(input_event*)buf = {.type = EV_SYN, .code = SYN_REPORT};
            return sizeof(input_event);
        })
        .WillRepeatedly(Return(0));

    auto queue = std::make_shared<EventQueue>();
    std::shared_ptr<InputEventMonitorEarlyDrm> monitor =
        std::make_shared<InputEventMonitorEarlyDrm>(queue);
    monitor->initialize();
    monitor->startMonitoring();
    std::this_thread::sleep_for(std::chrono::milliseconds(100));
    monitor->stopMonitoring();

    std::shared_ptr<Event> touchEvent = queue->getNextEvent();
    ASSERT_NE(touchEvent, nullptr);
    ASSERT_EQ(touchEvent->getEventType(), Event::EventType_TouchEvent);
    ASSERT_EQ(std::static_pointer_cast<TouchEvent>(touchEvent)->getAction(),
              TouchEvent::ACTION_BUTTON_RELEASE);
}

TEST_F(InputEventMonitorEarlyDrmTest, InputEventMonitorEarlyDrmTouchSlotChanged)
{
    setupEventInputDevice(*mFileSystem);

    EXPECT_CALL(*mFileSystem, read(EVENT_FD, _, _))
        .WillOnce([](int fd, void* buf, size_t len) {
            *(input_event*)buf = {.type = EV_ABS, .code = ABS_MT_SLOT, .value = 13};
            return sizeof(input_event);
        })
        .WillOnce([](int fd, void* buf, size_t len) {
            *(input_event*)buf = {.type = EV_ABS, .code = ABS_MT_TRACKING_ID, .value = -1};
            return sizeof(input_event);
        })
        .WillRepeatedly(Return(0));

    auto queue = std::make_shared<EventQueue>();
    std::shared_ptr<InputEventMonitorEarlyDrm> monitor =
        std::make_shared<InputEventMonitorEarlyDrm>(queue);
    monitor->initialize();
    monitor->startMonitoring();
    std::this_thread::sleep_for(std::chrono::milliseconds(100));
    monitor->stopMonitoring();

    ASSERT_EQ(queue->getNextEvent(), nullptr);
}

TEST_F(InputEventMonitorEarlyDrmTest, InputEventMonitorEarlyDrmSetTouchPosition)
{
    setupEventInputDevice(*mFileSystem);

    EXPECT_CALL(*mFileSystem, read(EVENT_FD, _, _))
        .WillOnce([](int fd, void* buf, size_t len) {
            *(input_event*)buf = {.type = EV_ABS, .code = ABS_MT_POSITION_X, .value = 100};
            return sizeof(input_event);
        })
        .WillOnce([](int fd, void* buf, size_t len) {
            *(input_event*)buf = {.type = EV_ABS, .code = ABS_MT_POSITION_Y, .value = 500};
            return sizeof(input_event);
        })
        .WillOnce([](int fd, void* buf, size_t len) {
            *(input_event*)buf = {.type = EV_ABS, .code = ABS_MT_TRACKING_ID};
            return sizeof(input_event);
        })
        .WillOnce([](int fd, void* buf, size_t len) {
            *(input_event*)buf = {.type = EV_SYN, .code = SYN_REPORT};
            return sizeof(input_event);
        })
        .WillRepeatedly(Return(0));

    auto queue = std::make_shared<EventQueue>();
    std::shared_ptr<InputEventMonitorEarlyDrm> monitor =
        std::make_shared<InputEventMonitorEarlyDrm>(queue);
    monitor->initialize();
    monitor->startMonitoring();
    std::this_thread::sleep_for(std::chrono::milliseconds(100));
    monitor->stopMonitoring();

    std::shared_ptr<Event> retEvent = queue->getNextEvent();
    ASSERT_EQ(retEvent->getEventType(), Event::EventType_TouchEvent);
    auto touchEvent = std::static_pointer_cast<TouchEvent>(retEvent);
    ASSERT_EQ(touchEvent->getAction(), TouchEvent::ACTION_BUTTON_PRESS);
    ASSERT_EQ(touchEvent->getX(), (uint32_t)100);
    ASSERT_EQ(touchEvent->getY(), (uint32_t)500);
}

TEST_F(InputEventMonitorEarlyDrmTest, InputEventMonitorEarlyDrmDefaultEvSynBranches)
{
    setupEventInputDevice(*mFileSystem);

    EXPECT_CALL(*mFileSystem, read(EVENT_FD, _, _))
        .WillOnce([](int fd, void* buf, size_t len) {
            *(input_event*)buf = {.type = 12345};
            return sizeof(input_event);
        })
        .WillOnce([](int fd, void* buf, size_t len) {
            *(input_event*)buf = {.type = EV_SYN, .code = 12345};
            return sizeof(input_event);
        })
        .WillRepeatedly(Return(0));

    auto queue = std::make_shared<EventQueue>();
    std::shared_ptr<InputEventMonitorEarlyDrm> monitor =
        std::make_shared<InputEventMonitorEarlyDrm>(queue);
    monitor->initialize();
    monitor->startMonitoring();
    std::this_thread::sleep_for(std::chrono::milliseconds(100));
    monitor->stopMonitoring();

    ASSERT_EQ(queue->getNextEvent(), nullptr);
}

TEST_F(InputEventMonitorEarlyDrmTest, InputEventMonitorEarlyDrmDefaultEvAbsBranches)
{
    setupEventInputDevice(*mFileSystem);

    EXPECT_CALL(*mFileSystem, read(EVENT_FD, _, _))
        .WillOnce([](int fd, void* buf, size_t len) {
            *(input_event*)buf = {.type = EV_ABS, .code = 12345};
            return sizeof(input_event);
        })
        .WillRepeatedly(Return(0));

    auto queue = std::make_shared<EventQueue>();
    std::shared_ptr<InputEventMonitorEarlyDrm> monitor =
        std::make_shared<InputEventMonitorEarlyDrm>(queue);
    monitor->initialize();
    monitor->startMonitoring();
    std::this_thread::sleep_for(std::chrono::milliseconds(100));
    monitor->stopMonitoring();

    ASSERT_EQ(queue->getNextEvent(), nullptr);
}

TEST_F(InputEventMonitorEarlyDrmTest, InputEventMonitorEarlyDrmDoubleClick)
{
    setupEventInputDevice(*mFileSystem);

    EXPECT_CALL(*mFileSystem, read(EVENT_FD, _, _))
        .WillOnce([](int fd, void* buf, size_t len) {
            *(input_event*)buf = {.type = EV_ABS, .code = ABS_MT_TRACKING_ID};
            return sizeof(input_event);
        })
        .WillOnce([](int fd, void* buf, size_t len) {
            *(input_event*)buf = {.type = EV_ABS, .code = ABS_MT_TRACKING_ID};
            return sizeof(input_event);
        })
        .WillRepeatedly(Return(0));

    auto queue = std::make_shared<EventQueue>();
    std::shared_ptr<InputEventMonitorEarlyDrm> monitor =
        std::make_shared<InputEventMonitorEarlyDrm>(queue);
    monitor->initialize();
    monitor->startMonitoring();
    std::this_thread::sleep_for(std::chrono::milliseconds(100));
    monitor->stopMonitoring();

    ASSERT_EQ(queue->getNextEvent(), nullptr);
}

TEST_F(InputEventMonitorEarlyDrmTest, InputEventMonitorEarlyDrmBadEventError)
{
    setupEventInputDevice(*mFileSystem);

    EXPECT_CALL(*mFileSystem, read(EVENT_FD, _, _)).WillRepeatedly(Return(0));

    auto queue = std::make_shared<EventQueue>();
    std::shared_ptr<InputEventMonitorEarlyDrm> monitor =
        std::make_shared<InputEventMonitorEarlyDrm>(queue);
    monitor->initialize();
    monitor->startMonitoring();
    std::this_thread::sleep_for(std::chrono::milliseconds(100));
    monitor->stopMonitoring();

    ASSERT_EQ(queue->getNextEvent(), nullptr);
}

TEST_F(InputEventMonitorEarlyDrmTest, InputEventMonitorEarlyDrmRegisterInputDeviceFailedToOpenFile)
{
    std::vector<std::string> deviceFiles = {"input1"};
    EXPECT_CALL(*mFileSystem, inotify_init).WillOnce(Return(INOTIFY_FD));
    EXPECT_CALL(*mFileSystem, inotify_add_watch).WillOnce(Return(true));
    EXPECT_CALL(*mFileSystem, getFileList)
        .WillOnce(DoAll(SetArgReferee<1>(deviceFiles), Return(true)));
    EXPECT_CALL(*mFileSystem, open("/dev/input/input1", _)).WillOnce(Return(-1));
    EXPECT_CALL(*mFileSystem, poll).WillRepeatedly(Return(0));

    auto queue = std::make_shared<EventQueue>();
    std::shared_ptr<InputEventMonitorEarlyDrm> monitor =
        std::make_shared<InputEventMonitorEarlyDrm>(queue);
    monitor->initialize();
    monitor->startMonitoring();
    std::this_thread::sleep_for(std::chrono::milliseconds(100));
    monitor->stopMonitoring();

    ASSERT_EQ(queue->getNextEvent(), nullptr);
}

TEST_F(InputEventMonitorEarlyDrmTest, InputEventMonitorEarlyDrmUpdateInputDevicesListLargeEventNum)
{
    EXPECT_CALL(*mFileSystem, inotify_init).WillOnce(Return(INOTIFY_FD));
    EXPECT_CALL(*mFileSystem, inotify_add_watch).WillOnce(Return(true));
    EXPECT_CALL(*mFileSystem, getFileList).WillOnce(Return(true));
    EXPECT_CALL(*mFileSystem, poll).WillRepeatedly([](pollfd* array, int size, int timeout) {
        array[0].revents = POLLIN;
        return 1;
    });
    EXPECT_CALL(*mFileSystem, read(INOTIFY_FD, _, _))
        .WillOnce(Return(2000000000))
        .WillRepeatedly(Return(0));

    auto queue = std::make_shared<EventQueue>();
    std::shared_ptr<InputEventMonitorEarlyDrm> monitor =
        std::make_shared<InputEventMonitorEarlyDrm>(queue);
    monitor->initialize();
    monitor->startMonitoring();
    std::this_thread::sleep_for(std::chrono::milliseconds(100));
    monitor->stopMonitoring();

    ASSERT_EQ(queue->getNextEvent(), nullptr);
}

TEST_F(InputEventMonitorEarlyDrmTest,
       InputEventMonitorEarlyDrmUpdateInputDevicesListRegisterInputDevice)
{
    EXPECT_CALL(*mFileSystem, inotify_init).WillOnce(Return(INOTIFY_FD));
    EXPECT_CALL(*mFileSystem, inotify_add_watch).WillOnce(Return(true));
    EXPECT_CALL(*mFileSystem, getFileList).WillOnce(Return(true));
    EXPECT_CALL(*mFileSystem, poll).WillRepeatedly([](pollfd* array, int size, int timeout) {
        array[0].revents = POLLIN;
        return 1;
    });

    EXPECT_CALL(*mFileSystem, read)
        .WillOnce([](int fd, void* buf, size_t len) {
            inotify_event* event = (inotify_event*)buf;
            event->len = 1;
            event->mask = IN_CREATE;
            return sizeof(inotify_event);
        })
        .WillOnce([](int fd, void* buf, size_t len) {
            inotify_event* event = (inotify_event*)buf;
            event->len = 1;
            event->mask = ~IN_CREATE;
            return sizeof(inotify_event);
        })
        .WillOnce([](int fd, void* buf, size_t len) {
            inotify_event* event = (inotify_event*)buf;
            strcpy(event->name, "Dummy name 1");
            event->len = 1;
            event->mask = IN_CREATE;
            return sizeof(inotify_event);
        })
        .WillOnce([](int fd, void* buf, size_t len) {
            inotify_event* event = (inotify_event*)buf;
            strcpy(event->name, "Dummy name 2");
            event->len = 1;
            event->mask = ~IN_CREATE;
            return sizeof(inotify_event);
        })
        .WillRepeatedly(Return(0));

    auto queue = std::make_shared<EventQueue>();
    std::shared_ptr<InputEventMonitorEarlyDrm> monitor =
        std::make_shared<InputEventMonitorEarlyDrm>(queue);
    monitor->initialize();
    monitor->startMonitoring();
    std::this_thread::sleep_for(std::chrono::milliseconds(100));
    monitor->stopMonitoring();

    ASSERT_EQ(queue->getNextEvent(), nullptr);
}

TEST_F(InputEventMonitorEarlyDrmTest,
       InputEventMonitorEarlyDrmUpdateInputDevicesListUnregisterInputDevice)
{
    EXPECT_CALL(*mFileSystem, inotify_init).WillOnce(Return(INOTIFY_FD));
    EXPECT_CALL(*mFileSystem, inotify_add_watch).WillOnce(Return(true));
    EXPECT_CALL(*mFileSystem, getFileList).WillOnce(Return(true));
    EXPECT_CALL(*mFileSystem, poll).WillRepeatedly([](pollfd* array, int size, int timeout) {
        array[0].revents = POLLIN;
        return 1;
    });

    EXPECT_CALL(*mFileSystem, read)
        .WillOnce([](int fd, void* buf, size_t len) {
            inotify_event* event = (inotify_event*)buf;
            event->len = 1;
            event->mask = ~IN_CREATE;
            return sizeof(inotify_event);
        })
        .WillRepeatedly(Return(0));

    auto queue = std::make_shared<EventQueue>();
    std::shared_ptr<InputEventMonitorEarlyDrm> monitor =
        std::make_shared<InputEventMonitorEarlyDrm>(queue);
    monitor->initialize();
    monitor->startMonitoring();
    std::this_thread::sleep_for(std::chrono::milliseconds(100));
    monitor->stopMonitoring();

    ASSERT_EQ(queue->getNextEvent(), nullptr);
}

TEST_F(InputEventMonitorEarlyDrmTest, InputEventMonitorEarlyDrmFailedToScanInputDevicesPath)
{
    EXPECT_CALL(*mFileSystem, inotify_init).WillOnce(Return(INOTIFY_FD));
    EXPECT_CALL(*mFileSystem, inotify_add_watch).WillOnce(Return(true));

    auto queue = std::make_shared<EventQueue>();
    std::shared_ptr<InputEventMonitorEarlyDrm> monitor =
        std::make_shared<InputEventMonitorEarlyDrm>(queue);

    bool res = monitor->initialize();
    ASSERT_FALSE(res);
}

TEST_F(InputEventMonitorEarlyDrmTest, testDoStopMonitoringThreadNotJoinable)
{
    getLogChecker().clear();
    auto queue = std::make_shared<EventQueue>();
    MockInputEventMonitorEarlyDrm mockInputEventMonitorEarlyDrm(queue);
    mockInputEventMonitorEarlyDrm.doStopMonitoring();
    EXPECT_TRUE(getLogChecker().check(InputEventMonitorEarlyDrm_stopthread_info));
}

/*TEST_F(InputEventMonitorEarlyDrmTest,
InputEventMonitorEarlyDrmUnregisterInputDeviceDeviceNotFound)
{
    const char dummyEventName[] = "1";
    const char dummyEventName2[] = "2";

    pollfd fd[1];
    fd[0].revents = POLLIN;

    // Mock event to register another device.
    // pollEventDevices() will return true only if there are at least two devices
    inotify_event* event = (inotify_event*)malloc(512);
    event->len = 1;
    event->name = (char*)dummyEventName;
    event->mask = IN_CREATE;
    inotify_event* event2 = (inotify_event*)malloc(512);
    event2->len = 1;
    event2->name = (char*)dummyEventName2;
    event2->mask = ~IN_CREATE;
    pollMock::setPollReturn(1);
    pollMock::setPollPollfdValue(fd, 1);
    setReadReturn(sizeof(input_event));
    addReadBufferMock((void*)event);

    auto mocks = [event2](int size) {
        if (size == 2) {
            addReadBufferMock((void*)event2);
        }
    };
    pollMock::onPollCall(mocks);
    auto queue = std::make_shared<EventQueue>();
    std::shared_ptr<InputEventMonitorEarlyDrm> monitor =
        std::make_shared<InputEventMonitorEarlyDrm>(queue);
    monitor->initialize();
    monitor->startMonitoring();
    sleep(2);
    monitor->stopMonitoring();

    ASSERT_EQ(queue->getNextEvent(), nullptr);

    free(event);
}*/

/*TEST_F(InputEventMonitorEarlyDrmTest, InputEventMonitorEarlyDrmUnregisterInputDevice)
{
    resetUnistdMock();
    resetFcntlMock();

    pollfd fd[1];
    fd[0].revents = POLLIN;

    // Mock event to register another device.
    // pollEventDevices() will return true only if there are at least two devices
    inotify_event* event = (inotify_event*)malloc(512);
    event->len = 1;
    event->name = (char*)dummyEventName;
    event->mask = IN_CREATE;

    char dummyDir[] = "name";
    inotify_event* event2 = (inotify_event*)malloc(512);
    event2->len = 1;
    event2->name = dummyDir;
    event2->mask = ~IN_CREATE;

    pollMock::setPollReturn(1);
    pollMock::setPollPollfdValue(fd, 1);
    setReadReturn(sizeof(input_event));
    addReadBufferMock((void*)event);

    auto mocks = [event2](int size) {
        if (size == 2) {
            addReadBufferMock((void*)event2);
        }
    };
    pollMock::onPollCall(mocks);

    auto queue = std::make_shared<EventQueue>();
    std::shared_ptr<InputEventMonitorEarlyDrm> monitor =
        std::make_shared<InputEventMonitorEarlyDrm>(queue);
    monitor->initialize();
    monitor->startMonitoring();
    sleep(2);
    monitor->stopMonitoring();

    ASSERT_EQ(queue->getNextEvent(), nullptr);

    free(event);
}

TEST_F(InputEventMonitorEarlyDrmTest, InputEventMonitorEarlyDrmScanFolder)
{
    direntMocksReset();
    resetUnistdMock();
    resetFcntlMock();

    std::string dummyEntries[5]{".", ". ", " .", " . ", "name"};

    //    dirent readDirMocks[5];
    //    readDirMocks[0].d_name = (char*)dummyEntries[0].c_str();
    //    readDirMocks[1].d_name = (char*)dummyEntries[1].c_str();
    //    readDirMocks[2].d_name = (char*)dummyEntries[2].c_str();
    //    readDirMocks[3].d_name = (char*)dummyEntries[3].c_str();
    //    readDirMocks[4].d_name = (char*)dummyEntries[4].c_str();

    inotify_mocks::setINotifyAddWatchReturn(1);
    char dummyDir[] = "";
    //    setOpenDirReturn(dummyDir); //FIXME
    //    addReadDirReturn(&readDirMocks[0]);
    //    addReadDirReturn(&readDirMocks[1]);
    //    addReadDirReturn(&readDirMocks[2]);
    //    addReadDirReturn(&readDirMocks[3]);
    //    addReadDirReturn(&readDirMocks[4]);

    auto queue = std::make_shared<EventQueue>();
    std::shared_ptr<InputEventMonitorEarlyDrm> monitor =
        std::make_shared<InputEventMonitorEarlyDrm>(queue);

    bool res = monitor->initialize();
    ASSERT_TRUE(res);
}
*/
}  // namespace test
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
