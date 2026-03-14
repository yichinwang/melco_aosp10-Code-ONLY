/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FsMonitor.h"
#include "FsPollEventHandler.h"
#include "InotifyControl.h"
#include "InotifyEventReader.h"

#include "DirectoryScanner.h"
#include "FileControl.h"
#include "InputEventMonitor.h"
#include "InputEventReader.h"
#include "InputPollEventHandler.h"
#include "PollController.h"

#include "InputEventDispatcher.h"
#include "InputEventLogger.h"
#include "TouchEventFilter.h"

#include "ApiHandler.h"
#include "TouchMonitorDaemonServer.h"

#include "Const.h"

#include "TmdLog.h"

#include <Executors.h>

using namespace com::mitsubishielectric::ahu::touchmonitordaemon;
namespace common = com::mitsubishielectric::ahu::common;

int main()
{
    initLogMessages();

    // init input event handling
    InputEventReader inputEventReader;

    InputEventDispatcher inputEventDispatcher;
    TouchEventFilter touchEventFilter{inputEventDispatcher};

    InputPollEventHandler inputPollEventHandler{inputEventReader, touchEventFilter};

    common::SingleThreadExecutor inputMonitorPollControllerExecutor;
    PollController inputMonitorPollController{inputMonitorPollControllerExecutor,
                                              inputPollEventHandler};

    DirectoryScanner directoryScanner;
    FileControl fileControl;
    InputEventMonitor eventMonitor{directoryScanner, fileControl, inputMonitorPollController};

    // init fs monitoring
    InotifyEventReader inotifyEventReader;
    FsPollEventHandler fsPollEventHandler{inotifyEventReader, eventMonitor};

    common::SingleThreadExecutor fsMonitorPollControllerExecutor;
    PollController fsMonitorPollController{fsMonitorPollControllerExecutor, fsPollEventHandler};

    InotifyControl inotifyControl;
    FsMonitor fsMonitor{INPUT_DEV_DIR, inotifyControl, fsMonitorPollController};

    // init logging and client interaction
    InputEventLogger inputEventLogger;

    ApiHandler apiHandler{eventMonitor, fsMonitor};
    TouchMonitorDaemonServer touchMonitorDaemonServer{apiHandler};

    inputEventDispatcher.addListener(inputEventLogger);
    inputEventDispatcher.addListener(touchMonitorDaemonServer);

    apiHandler.start();
    touchMonitorDaemonServer.run();
    apiHandler.stop();

    terminateLogMessages();

    return 0;
}
