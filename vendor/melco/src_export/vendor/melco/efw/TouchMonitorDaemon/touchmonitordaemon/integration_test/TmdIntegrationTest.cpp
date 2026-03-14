/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ApiHandler.h"
#include "FsMonitor.h"
#include "FsPollEventHandler.h"
#include "InputEventDispatcher.h"
#include "InputEventLogger.h"
#include "InputEventMonitor.h"
#include "InputPollEventHandler.h"
#include "TouchEventFilter.h"

#include "Const.h"
#include "TmdLog.h"

#include "MockDirectoryScanner.h"
#include "MockFileControl.h"
#include "MockInotifyControl.h"
#include "MockInotifyEventReader.h"
#include "MockInputEventListener.h"
#include "MockInputEventReader.h"
#include "MockPollController.h"

#include <gtest/gtest.h>

static bool operator==(const input_event& lhs, const input_event& rhs)
{
    return lhs.type == rhs.type;
}

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace touchmonitordaemon {

constexpr int READONLY_FLAG = 0x0000;

using testing::InSequence;
using testing::NiceMock;
using testing::Return;

class TmdIntegrationTest : public testing::Test {
public:
    TmdIntegrationTest()
    {
        initLogMessages();

        inputEventDispatcher.addListener(inputEventLogger);
        inputEventDispatcher.addListener(serverEventListenerMock);
    }

    ~TmdIntegrationTest() { terminateLogMessages(); }

public:
    // init input event handling
    NiceMock<MockInputEventReader> inputEventReaderMock;

    InputEventDispatcher inputEventDispatcher;
    TouchEventFilter touchEventFilter{inputEventDispatcher};

    InputPollEventHandler inputPollEventHandler{inputEventReaderMock, touchEventFilter};
    NiceMock<MockPollController> inputMonitorPollControllerMock;

    NiceMock<MockDirectoryScanner> directoryScannerMock;
    NiceMock<MockFileControl> fileControlMock;
    InputEventMonitor eventMonitor{directoryScannerMock, fileControlMock,
                                   inputMonitorPollControllerMock};

    // init fs monitoring
    NiceMock<MockInotifyEventReader> inotifyEventReaderMock;
    FsPollEventHandler fsPollEventHandler{inotifyEventReaderMock, eventMonitor};

    NiceMock<MockPollController> fsMonitorPollControllerMock;

    NiceMock<MockInotifyControl> inotifyControlMock;
    FsMonitor fsMonitor{INPUT_DEV_DIR, inotifyControlMock, fsMonitorPollControllerMock};

    // init logging and client interaction
    InputEventLogger inputEventLogger;

    ApiHandler apiHandler{eventMonitor, fsMonitor};

    // Events received by this entity are intended to be sent to the clients
    NiceMock<MockInputEventListener> serverEventListenerMock;
};

TEST_F(TmdIntegrationTest, startStopSequence)
{
    const std::string device1 = "event1";
    const std::string device2 = "event2";

    constexpr int validDeviceFd1 = 1;
    constexpr int validDeviceFd2 = 2;

    constexpr int validInotifyFd = 1;

    const std::vector<std::string> dirContent = {
        device1,
        device2,
    };

    {
        InSequence seq;

        EXPECT_CALL(directoryScannerMock, scanDirectory(INPUT_DEV_DIR))
            .WillOnce(Return(dirContent));

        EXPECT_CALL(fileControlMock, open(INPUT_DEV_DIR + "/" + device1, READONLY_FLAG))
            .WillOnce(Return(validDeviceFd1));
        EXPECT_CALL(inputMonitorPollControllerMock, addFd(validDeviceFd1)).Times(1);

        EXPECT_CALL(fileControlMock, open(INPUT_DEV_DIR + "/" + device2, READONLY_FLAG))
            .WillOnce(Return(validDeviceFd2));
        EXPECT_CALL(inputMonitorPollControllerMock, addFd(validDeviceFd2)).Times(1);

        EXPECT_CALL(inputMonitorPollControllerMock, start()).Times(1);

        EXPECT_CALL(inotifyControlMock, init(INPUT_DEV_DIR)).WillOnce(Return(validInotifyFd));

        EXPECT_CALL(fsMonitorPollControllerMock, addFd(validInotifyFd)).Times(1);
        EXPECT_CALL(fsMonitorPollControllerMock, start()).Times(1);
    }

    apiHandler.start();
    // verify that daemon is protected from the double start
    apiHandler.start();

    {
        InSequence seq;

        EXPECT_CALL(fsMonitorPollControllerMock, stop()).Times(1);
        EXPECT_CALL(inotifyControlMock, terminate(validInotifyFd)).Times(1);

        EXPECT_CALL(inputMonitorPollControllerMock, stop()).Times(1);
    }

    // file descriptors are stored in the unordered map, so we cannot
    // check the order of these calls
    EXPECT_CALL(fileControlMock, close(validDeviceFd2)).Times(1);
    EXPECT_CALL(fileControlMock, close(validDeviceFd1)).Times(1);

    apiHandler.stop();
}

TEST_F(TmdIntegrationTest, deviceAddedAndRemoved)
{
    const std::string device = "event1";

    constexpr int validDeviceFd = 1;

    constexpr int inotifyFd = 2;

    {
        InSequence seq;

        InotifyEvent createEvent{
            .name = device,
            .type = EInotifyEventType::Create,
        };

        std::vector<InotifyEvent> readEvents = {createEvent};

        EXPECT_CALL(inotifyEventReaderMock, readEvents(inotifyFd)).WillOnce(Return(readEvents));
        EXPECT_CALL(fileControlMock, open(INPUT_DEV_DIR + "/" + device, READONLY_FLAG))
            .WillOnce(Return(validDeviceFd));
        EXPECT_CALL(inputMonitorPollControllerMock, addFd(validDeviceFd)).Times(1);
    }

    fsPollEventHandler.onPollEvent({inotifyFd});

    {
        InSequence seq;

        InotifyEvent deleteEvent{
            .name = device,
            .type = EInotifyEventType::Delete,
        };

        std::vector<InotifyEvent> readEvents = {deleteEvent};

        EXPECT_CALL(inotifyEventReaderMock, readEvents(inotifyFd)).WillOnce(Return(readEvents));
        EXPECT_CALL(inputMonitorPollControllerMock, removeFd(validDeviceFd)).Times(1);
        EXPECT_CALL(fileControlMock, close(validDeviceFd)).Times(1);
    }

    fsPollEventHandler.onPollEvent({inotifyFd});
}

TEST_F(TmdIntegrationTest, inputEventsAvailable)
{
    constexpr int testFd1 = 1;
    constexpr int testFd2 = 2;

    const std::vector<int> testFds{testFd1, testFd2};

    const std::vector<input_event> testEvents1{
        {
            .type = EV_ABS,
            .code = ABS_MT_SLOT,
        },
        {
            .type = EV_ABS,
            .code = SYN_REPORT,
        },
    };

    const std::vector<input_event> testEvents2{
        {
            .type = EV_ABS,
            .code = ABS_MT_SLOT,
        },
        {
            .type = EV_ABS,
            .code = SYN_REPORT,
        },
        {
            .type = EV_ABS,
            .code = ABS_MT_TRACKING_ID,
        },
    };

    const std::vector<input_event> expectedEvents{
        {
            .type = EV_ABS,
            .code = ABS_MT_SLOT,
        },
        {
            .type = EV_ABS,
            .code = ABS_MT_SLOT,
        },
        {
            .type = EV_ABS,
            .code = ABS_MT_TRACKING_ID,
        },
    };

    {
        InSequence seq;

        EXPECT_CALL(inputEventReaderMock, readEvents(testFd1)).WillOnce(Return(testEvents1));
        EXPECT_CALL(inputEventReaderMock, readEvents(testFd2)).WillOnce(Return(testEvents2));

        EXPECT_CALL(serverEventListenerMock, onInputEvent(expectedEvents)).Times(1);
    }

    inputPollEventHandler.onPollEvent(testFds);
}

}  // namespace touchmonitordaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
