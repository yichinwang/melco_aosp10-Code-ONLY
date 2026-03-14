/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "InputEventMonitorEarlyDrm.h"
#include "EarlyHMIDaemonLog.h"
#include "OperationOverflow.h"
#include "SystemContext.h"

#include "EventQueue.h"
#include "TouchEvent.h"

#include <fcntl.h>
#include <string.h>
#include <sys/inotify.h>
#include <unistd.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

const std::string InputEventMonitorEarlyDrm::INPUT_DEVICES_PATH = "/dev/input";
const int InputEventMonitorEarlyDrm::SINGLE_EVENT_POLL_TIMEOUT = 500;
const int INPUT_EVENTS_BUFFER_SIZE = 512;

InputEventMonitorEarlyDrm::InputEventMonitorEarlyDrm(std::shared_ptr<EventQueue> eventQueue)
    : InputEventMonitor(eventQueue)
    , m_stopMonitoringThread(false)
{
}

InputEventMonitorEarlyDrm::~InputEventMonitorEarlyDrm()
{
    deinitTouchEventHandler();
    MLOGD(impl::LogFuncId::EARLYHMI, impl::LogId::InputEventMonitorEarlyDrm_destructor_debug);
}  // LCOV_EXCL_LINE

bool InputEventMonitorEarlyDrm::initializePlatform()
{
    if (!initTouchEventHandler()) {
        MLOGW(impl::LogFuncId::EARLYHMI, impl::LogId::InputEventMonitorEarlyDrm_initplatform_error);
        return false;
    }

    MLOGI(impl::LogFuncId::EARLYHMI, impl::LogId::InputEventMonitorEarlyDrm_initdone_info);
    return true;
}

void InputEventMonitorEarlyDrm::doStartMonitoring()
{
    m_stopMonitoringThread = false;
    m_MonitoringThread = std::thread([this] { monitoringThreadRun(); });
    MLOGI(impl::LogFuncId::EARLYHMI, impl::LogId::InputEventMonitorEarlyDrm_monitorstarted_info);
}

void InputEventMonitorEarlyDrm::doStopMonitoring()
{
    MLOGD(impl::LogFuncId::EARLYHMI,
          impl::LogId::InputEventMonitorEarlyDrm_doStopMonitoring_start_debug);
    m_stopMonitoringThread = true;
    if (m_MonitoringThread.joinable()) {
        m_MonitoringThread.join();
    }

    MLOGI(impl::LogFuncId::EARLYHMI, impl::LogId::InputEventMonitorEarlyDrm_stopthread_info);
}

bool InputEventMonitorEarlyDrm::initTouchEventHandler()
{
    struct pollfd fd;
    memset((void*)&fd, 0, sizeof(fd));

    // fill init data
    fd.fd = SystemContext::getFileSystemProvider().inotify_init();
    fd.events = POLLIN;

    // cleanup input device container
    m_InputDeviceSet.clear();

    // add primary polling fd
    m_InputDeviceSet.emplace_back(fd);

    // add new event watcher
    if (SystemContext::getFileSystemProvider().inotify_add_watch(
            m_InputDeviceSet.front().fd, INPUT_DEVICES_PATH, IN_DELETE | IN_CREATE) < 0) {
        MLOGW(impl::LogFuncId::EARLYHMI, impl::LogId::InputEventMonitorEarlyDrm_addwatch_error);
        return false;
    }

    // scan input device folder
    if (!scanInputDevicePath()) {
        MLOGW(impl::LogFuncId::EARLYHMI, impl::LogId::InputEventMonitorEarlyDrm_scandev_error);
        return false;
    }

    MLOGI(impl::LogFuncId::EARLYHMI, impl::LogId::InputEventMonitorEarlyDrm_eventinit_info);
    return true;
}

void InputEventMonitorEarlyDrm::deinitTouchEventHandler()
{
    for (pollfd fd : m_InputDeviceSet) {
        close(fd.fd);
    }
    m_InputDeviceSet.clear();
    m_InputDeviceNameSet.clear();
}

bool InputEventMonitorEarlyDrm::registerInputDevice(const std::string devicePath)
{
    int32_t fd = -1;
    struct pollfd newPollfd;
    struct input_id id;

    size_t posLast = 0;
    overflow::isAdd(devicePath.find_last_of("/"), (size_t)1, posLast);
    std::string devName = devicePath.substr(posLast);

    memset(&id, 0, sizeof(id));
    memset(&newPollfd, 0, sizeof(newPollfd));

    fd = SystemContext::getFileSystemProvider().open(devicePath,
                                                     IFileSystemProvider::FSPFlags::ReadWrite);
    if (fd < 0) {
        MLOGW(impl::LogFuncId::EARLYHMI, impl::LogId::InputEventMonitorEarlyDrm_regopen_error,
              devName);
        return false;
    }

    newPollfd.fd = fd;
    newPollfd.events = POLLIN;

    m_InputDeviceSet.push_back(newPollfd);
    m_InputDeviceNameSet.push_back(devicePath);

    MLOGI(impl::LogFuncId::EARLYHMI, impl::LogId::InputEventMonitorEarlyDrm_register_info, devName);
    return true;
}

void InputEventMonitorEarlyDrm::unregisterInputDevice(std::string devicePath)
{
    size_t posLast = 0;
    overflow::isAdd(devicePath.find_last_of("/"), (size_t)1, posLast);
    std::string dbgName = devicePath.substr(posLast);

    for (std::string& devName : m_InputDeviceNameSet) {
        if (devName.compare(devicePath) == 0) {
            close(m_InputDeviceSet.begin()->fd);
            m_InputDeviceSet.erase(m_InputDeviceSet.begin());
            m_InputDeviceNameSet.erase(m_InputDeviceNameSet.begin());

            MLOGD(impl::LogFuncId::EARLYHMI, impl::LogId::InputEventMonitorEarlyDrm_unreg_info,
                  dbgName);
            return;
        }
    }

    MLOGW(impl::LogFuncId::EARLYHMI, impl::LogId::InputEventMonitorEarlyDrm_unreg_error, dbgName);
}  // LCOV_EXCL_LINE

void InputEventMonitorEarlyDrm::updateInputDeviceList()
{
    std::string devName = {0};
    int res = -1;
    char event_buf[INPUT_EVENTS_BUFFER_SIZE] = {0};
    int event_size = 0;
    int event_pos = 0;
    unsigned int event_num = 0;
    struct inotify_event* event = nullptr;

    res = SystemContext::getFileSystemProvider().read(m_InputDeviceSet.begin()->fd, event_buf,
                                                      INPUT_EVENTS_BUFFER_SIZE);
    if (res < (int)sizeof(*event)) {
        MLOGW(impl::LogFuncId::EARLYHMI, impl::LogId::InputEventMonitorEarlyDrm_readevent_error);
        return;
    }

    while (event_num < INPUT_EVENTS_BUFFER_SIZE / sizeof(*event)) {
        event = reinterpret_cast<struct inotify_event*>(event_buf + event_pos);
        if (event->len) {
            devName = INPUT_DEVICES_PATH + "/" + event->name;
            if (event->mask & IN_CREATE) {
                registerInputDevice(devName);
            }
            else {
                unregisterInputDevice(devName);
            }
        }
        event_size = sizeof(*event) + event->len;
        overflow::isSub(res, event_size, res);
        overflow::isAdd(event_pos, event_size, event_pos);
        event_num++;
        if (res < (int)sizeof(int)) {
            break;
        }
    }
    MLOGD(impl::LogFuncId::EARLYHMI, impl::LogId::InputEventMonitorEarlyDrm_update_info);
}  // LCOV_EXCL_LINE

bool InputEventMonitorEarlyDrm::scanInputDevicePath()
{
    std::vector<std::string> files;

    // scan input devices folder
    if (!SystemContext::getFileSystemProvider().getFileList(INPUT_DEVICES_PATH, files)) {
        MLOGW(impl::LogFuncId::EARLYHMI, impl::LogId::InputEventMonitorEarlyDrm_opendir_error);
        return false;
    }

    for (const auto& devname : files) {
        if (devname != "." && devname != "..") {
            // register input device
            std::string devpath = INPUT_DEVICES_PATH + "/" + devname;
            registerInputDevice(devpath);
        }
    }

    MLOGD(impl::LogFuncId::EARLYHMI, impl::LogId::InputEventMonitorEarlyDrm_scandir_info);
    return true;
}

bool InputEventMonitorEarlyDrm::pollEventDevices(struct input_event* event)
{
    // looping while monitoring thread need to be stopped, till some error epears or event
    // registered
    while (!m_stopMonitoringThread) {
        if (SystemContext::getFileSystemProvider().poll(
                m_InputDeviceSet.data(), m_InputDeviceSet.size(), SINGLE_EVENT_POLL_TIMEOUT) == 0) {
            return false;
        }
        // update input device list if event in root input devices folder
        if (m_InputDeviceSet[0].revents & POLLIN) {
            updateInputDeviceList();
        }

        // read all registed input devices for any events
        for (uint32_t i = 1; i < m_InputDeviceSet.size(); i++) {
            if (m_InputDeviceSet[i].revents & POLLIN) {
                if (SystemContext::getFileSystemProvider().read(
                        m_InputDeviceSet[i].fd, event, sizeof(*event)) < (int)(sizeof(*event))) {
                    MLOGW(impl::LogFuncId::EARLYHMI,
                          impl::LogId::InputEventMonitorEarlyDrm_badevent_error);
                    return false;
                }
                return true;
            }
        }
    }
    return false;
}

void InputEventMonitorEarlyDrm::monitoringThreadRun()
{
    MLOGI(impl::LogFuncId::EARLYHMI, impl::LogId::InputEventMonitorEarlyDrm_monitoringThreadRun);
    int32_t currentTouchId = 0;
    TouchEventData_t touchData = {};
    struct input_event event;

    memset(&event, 0, sizeof(event));

    while (!m_stopMonitoringThread) {
        // poll input devices
        if (pollEventDevices(&event)) {
            if (event.type == EV_ABS) {
                // if handled touch absolute coordinate change event
                switch (event.code) {
                case ABS_MT_SLOT:
                    // touch slot changing event
                    currentTouchId = event.value;
                    break;
                case ABS_MT_TRACKING_ID:
                    // using track id to handle suitable touch event
                    if (event.value != -1 && touchData.clickStage == ClickStage_Idle) {
                        // value != -1 means that registered new press event
                        // if click stage is idle - we can handle current press event
                        // save required data to be able to recognize release event for current
                        // touch
                        touchData.touchSlot = currentTouchId;
                        touchData.clickStage = ClickStage_Pressed;
                    }
                    else {
                        // otherwise if touch slot num is equal to our registered - we are handling
                        // proper touch now we can post release event
                        if (touchData.touchSlot == currentTouchId) {
                            touchData.clickStage = ClickStage_Released;
                        }
                    }
                    break;
                case ABS_MT_POSITION_X:
                    // update touch coordinate x
                    touchData.currentPressPositionX = event.value;
                    break;
                case ABS_MT_POSITION_Y:
                    // update touch coordinate y
                    touchData.currentPressPositionY = event.value;
                    break;
                default:
                    break;
                }
            }
            else if (event.type == EV_SYN) {
                // if handled synchronization event
                if (event.code == SYN_REPORT) {
                    // calculate touch event time
                    uint64_t time = (event.time.tv_sec * 1000000 + event.time.tv_usec) * 1000;

                    // post press event
                    if (touchData.clickStage == ClickStage_Pressed) {
                        // save zero press position
                        touchData.zeroPressPositionX = touchData.currentPressPositionX;
                        touchData.zeroPressPositionY = touchData.currentPressPositionY;
                        touchData.clickStage = ClickStage_PendingRelease;
                        getEventQueue()->postEvent(Event::create<TouchEvent>(
                            TouchEvent::ACTION_BUTTON_PRESS, touchData.zeroPressPositionX,
                            touchData.zeroPressPositionY, time));
                    }

                    // post release event
                    if (touchData.clickStage == ClickStage_Released) {
                        getEventQueue()->postEvent(Event::create<TouchEvent>(
                            TouchEvent::ACTION_BUTTON_RELEASE, touchData.zeroPressPositionX,
                            touchData.zeroPressPositionY, time));
                        touchData.clickStage = ClickStage_Idle;
                    }
                }
            }
        }
    }

    MLOGI(impl::LogFuncId::EARLYHMI, impl::LogId::InputEventMonitorEarlyDrm_stopevent_info);
}

// LCOV_EXCL_START
}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
// LCOV_EXCL_STOP
