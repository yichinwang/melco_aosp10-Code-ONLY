/*
 * Copyright (c) 2018 Qualcomm Technologies, Inc.
 * All Rights Reserved.
 * Confidential and Proprietary - Qualcomm Technologies, Inc.
 */

#define LOG_TAG "CarPowerDaemon"

#include <stdio.h>
#include <stdlib.h>
#include <stdint.h>

#include <string.h>
#include <sys/types.h>
#include <sys/socket.h>
#include <unistd.h>
#include <fcntl.h>
#include <sys/epoll.h>
#include <errno.h>
#include <sys/un.h>
#include <sys/stat.h>
#include <netinet/in.h>
#include <netinet/ip.h>
#include <cutils/properties.h>

#include <hidl/HidlTransportSupport.h>
#include <utils/Errors.h>
#include <utils/StrongPointer.h>
#include <utils/Log.h>
#include <hwbinder/ProcessState.h>
#include <vhal_v2_0/VehicleUtils.h>
#include "android-base/macros.h"

#include "car_power_daemon.h"


using android::hardware::configureRpcThreadpool;
using android::hardware::joinRpcThreadpool;


#define MAX_EVENTS                      2
#define MAX_CLIENT_COUNT                2
#define PORT                            8001
#define MAX_BUF_SIZE                    512
#define MAX_RETRY_TIME                  20

#ifdef IVEHICLE_IN_P
// Property to enable Car LPM(LowPowerMode)
#define ENABLE_CAR_LPM_PROP             "persist.car.lpm"
// Property to enable USB LPM
#define ENABLE_USB_LPM_PROP             "persist.car.lpm.usb"
#else
// Property to enable Car LPM(LowPowerMode)
#define ENABLE_CAR_LPM_PROP             "persist.vendor.car.lpm"
// Property to enable USB LPM
#define ENABLE_USB_LPM_PROP             "persist.vendor.car.lpm.usb"
#endif

// Property for board platform
#define BOARD_PLATFORM_PROP             "ro.board.platform"

#define USB_MODE_NONE                   "none"
#define USB_MODE_HOST                   "host"

// Power command
#define SYS_SUSPEND_CMD                 "off"
#define SYS_RESUME_CMD                  "on"

// Power response
#define SYS_SUSPEND_RESP                "cpu_off"
#define SYS_RESUME_RESP                 "on"

#ifdef OLD_IVEHICLE
// Power property
#define AP_POWER_STATE                  (toInt(VehicleProperty::AP_POWER_STATE))

// Power set request
#define SET_BOOT_COMPLETE               (toInt(VehicleApPowerSetState::BOOT_COMPLETE))
#define SET_DEEP_SLEEP_ENTRY            (toInt(VehicleApPowerSetState::DEEP_SLEEP_ENTRY))
#define SET_DEEP_SLEEP_EXIT             (toInt(VehicleApPowerSetState::DEEP_SLEEP_EXIT))
#define SET_SHUTDOWN_POSTPONE           (toInt(VehicleApPowerSetState::SHUTDOWN_POSTPONE))
#define SET_SHUTDOWN_START              (toInt(VehicleApPowerSetState::SHUTDOWN_START))
#define SET_DISPLAY_OFF                 (toInt(VehicleApPowerSetState::DISPLAY_OFF))
#define SET_DISPLAY_ON                  (toInt(VehicleApPowerSetState::DISPLAY_ON))
#elif defined(IVEHICLE_IN_P)
// Power state request property
#define AP_POWER_STATE_REQ              (toInt(VehicleProperty::AP_POWER_STATE_REQ))

// Power state request
#define REQ_OFF                         (toInt(VehicleApPowerStateReq::OFF))
#define REQ_DEEP_SLEEP                  (toInt(VehicleApPowerStateReq::DEEP_SLEEP))
#define REQ_ON_DISP_OFF                 (toInt(VehicleApPowerStateReq::ON_DISP_OFF))
#define REQ_ON_FULL                     (toInt(VehicleApPowerStateReq::ON_FULL))
#define REQ_SHUTDOWN_PREPARE            (toInt(VehicleApPowerStateReq::SHUTDOWN_PREPARE))

// Power state report property
#define AP_POWER_STATE_REPORT           (toInt(VehicleProperty::AP_POWER_STATE_REPORT))

// Power state report
#define REPORT_BOOT_COMPLETE            (toInt(VehicleApPowerStateReport::BOOT_COMPLETE))
#define REPORT_DEEP_SLEEP_ENTRY         (toInt(VehicleApPowerStateReport::DEEP_SLEEP_ENTRY))
#define REPORT_DEEP_SLEEP_EXIT          (toInt(VehicleApPowerStateReport::DEEP_SLEEP_EXIT))
#define REPORT_SHUTDOWN_POSTPONE        (toInt(VehicleApPowerStateReport::SHUTDOWN_POSTPONE))
#define REPORT_SHUTDOWN_START           (toInt(VehicleApPowerStateReport::SHUTDOWN_START))
#define REPORT_DISPLAY_OFF              (toInt(VehicleApPowerStateReport::DISPLAY_OFF))
#define REPORT_DISPLAY_ON               (toInt(VehicleApPowerStateReport::DISPLAY_ON))
#else
// Power state request property
#define AP_POWER_STATE_REQ              (toInt(VehicleProperty::AP_POWER_STATE_REQ))

// Power state request (Q)
#define REQ_ON                          (toInt(VehicleApPowerStateReq::ON))
#define REQ_SHUTDOWN_PREPARE            (toInt(VehicleApPowerStateReq::SHUTDOWN_PREPARE))
#define REQ_CANCEL_SHUTDOWN             (toInt(VehicleApPowerStateReq::CANCEL_SHUTDOWN))
#define REQ_FINISHED                    (toInt(VehicleApPowerStateReq::FINISHED))

// Power state report property
#define AP_POWER_STATE_REPORT           (toInt(VehicleProperty::AP_POWER_STATE_REPORT))

// Power state report (Q)
#define REPORT_WAIT_FOR_VHAL            (toInt(VehicleApPowerStateReport::WAIT_FOR_VHAL))
#define REPORT_DEEP_SLEEP_ENTRY         (toInt(VehicleApPowerStateReport::DEEP_SLEEP_ENTRY))
#define REPORT_DEEP_SLEEP_EXIT          (toInt(VehicleApPowerStateReport::DEEP_SLEEP_EXIT))
#define REPORT_SHUTDOWN_POSTPONE        (toInt(VehicleApPowerStateReport::SHUTDOWN_POSTPONE))
#define REPORT_SHUTDOWN_START           (toInt(VehicleApPowerStateReport::SHUTDOWN_START))
#define REPORT_ON                       (toInt(VehicleApPowerStateReport::ON))
#define REPORT_SHUTDOWN_PREPARE         (toInt(VehicleApPowerStateReport::SHUTDOWN_PREPARE))
#define REPORT_SHUTDOWN_CANCELLED       (toInt(VehicleApPowerStateReport::SHUTDOWN_CANCELLED))
#endif

// Shutdown parameter
#define FLAG_SHUTDOWN_IMMEDIATELY       (toInt(VehicleApPowerStateShutdownParam::SHUTDOWN_IMMEDIATELY))
#define FLAG_SHUTDOWN_PARAM_CAN_SLEEP   (toInt(VehicleApPowerStateShutdownParam::CAN_SLEEP))
#define FLAG_SHUTDOWN_SHUTDOWN_ONLY     (toInt(VehicleApPowerStateShutdownParam::SHUTDOWN_ONLY))

#define LOG_ERR(s)                      ALOGE("%s, err: %d (%s)", s, errno, strerror(errno))

#define UNUSED(x)                       ((void)(x))

#define INFINITE_TIME                   0xffffffff

/* ------------------------------------------------------------------------------- */

#define EVENT_SUSPEND               (101)
#define EVENT_RESUME                (102)

#define EVENT_DEEP_SLEEP_ENTRY      (201)
#define EVENT_DEEP_SLEEP_EXIT       (202)
#define EVENT_SHUTDOWN_POSTPONE     (203)
#define EVENT_SHUTDOWN_CANCELLED    (204)

#define EVENT_EXIT_THREAD           (255)


uint16_t createEvent(EventHandle *eventHandle)
{
    if (eventHandle == NULL)
    {
        return RESULT_INVALID_PARAMETER;
    }

    if (pthread_mutex_init(&(eventHandle->mutex), NULL) == 0)
    {
        if (pthread_cond_init(&(eventHandle->event), NULL) != 0)
        {
            return RESULT_ERROR;
        }

        eventHandle->eventBits = 0;
        return RESULT_SUCCESS;
    }
    else
    {
        return RESULT_ERROR;
    }
}

uint16_t waitEvent(EventHandle *eventHandle, uint32_t *eventBits)
{
    int32_t result = 0;
    int wait_res = 0;

    if (eventHandle == NULL)
    {
        return RESULT_INVALID_PARAMETER;
    }

    if (eventBits == NULL)
    {
        return RESULT_INVALID_PARAMETER;
    }

    (void) pthread_mutex_lock(&(eventHandle->mutex));
    if (eventHandle->eventBits == 0)
    {
        while ((eventHandle->eventBits == 0) && (wait_res == 0))
        {
            wait_res = pthread_cond_wait(&(eventHandle->event), &(eventHandle->mutex));
        }
    }

    result = (eventHandle->eventBits == 0) ? RESULT_ERROR : RESULT_SUCCESS;
    /* Indicate to caller which events were triggered and cleared */
    *eventBits = eventHandle->eventBits;
    /* Clear triggered events */
    eventHandle->eventBits = 0;
    (void) pthread_mutex_unlock(&(eventHandle->mutex));
    return result;
}

uint16_t setEvent(EventHandle *eventHandle, uint32_t eventBits)
{
    if (eventHandle == NULL)
    {
        return RESULT_INVALID_PARAMETER;
    }

    (void) pthread_mutex_lock(&(eventHandle->mutex));
    eventHandle->eventBits |= eventBits;
    (void) pthread_cond_signal(&(eventHandle->event));
    (void) pthread_mutex_unlock(&(eventHandle->mutex));
    return RESULT_SUCCESS;
}

void destoyEvent(EventHandle *eventHandle)
{
    if (eventHandle == NULL)
    {
        return;
    }

    (void) pthread_cond_destroy(&(eventHandle->event));
}

/* ------------------------------------------------------------------------------- */

CarPowerDaemon::CarPowerDaemon()
{
    mVehicle = nullptr;
#ifdef USE_SOCKET
    mSocket = -1;
    mEpollFd = -1;
    mEpollEventSet = nullptr;
#endif
    mSuspendReceived = false;
    mExitThread = false;

    initUsbDevice();

    mUsbModeSaved.clear();
    mUsbModeSaved2.clear();
    mEnableCarPowerManager = CarPowerDaemon::isCarPowerManagerEnabled();
    mEnableUsbPowerManager = CarPowerDaemon::isUsbPowerManagerEnabled();
}

CarPowerDaemon::~CarPowerDaemon()
{
    // Exit work thread
    mExitThread = true;
    setEvent(&mEventHandle, EVENT_EXIT_THREAD);
    mVehicleThread.join();

#ifdef USE_SOCKET
    closeSocket();

    if (mEpollEventSet != nullptr)
    {
        free(mEpollEventSet);
        mEpollEventSet = nullptr;
    }

    mClientFds.clear();
#endif

    destoyEvent(&mEventHandle);
}

Return<bool> CarPowerDaemon::isCarPowerManagerEnabled()
{
    return CarPowerDaemon::isPropertyTrue(ENABLE_CAR_LPM_PROP, false);
}

Return<bool> CarPowerDaemon::isUsbPowerManagerEnabled()
{
    return CarPowerDaemon::isCarPowerManagerEnabled() &&
            CarPowerDaemon::isPropertyTrue(ENABLE_USB_LPM_PROP, true) &&
            !mUsbDevice.empty() &&
            !mUsbDevice2.empty();
}

Return<bool> CarPowerDaemon::isPropertyTrue(const char *prop, bool def)
{
    char value[256];

    if (!prop)
        return false;

    property_get(prop, value, def ? "true" : "false");
    return !strncmp(value, "true", sizeof("true"));
}

Return<bool> CarPowerDaemon::init()
{
    if (!mEnableCarPowerManager)
    {
        ALOGI("Return due to Car power manager disabled");
        return false;
    }

    mVehicleThread = std::thread([this]() { VehicleThreadRoutine(); });
    if (!mVehicleThread.joinable())
    {
        ALOGE("can't start vehicle thread");
        return false;
    }

    if (createEvent(&mEventHandle) != RESULT_SUCCESS)
    {
        ALOGE("create event fail");
        return false;
    }

    if (!initVehicle())
    {
        ALOGE("init vehicle fail");
        return false;
    }

#ifdef USE_SOCKET
    if (!openSocket())
    {
        ALOGE("open socket fail");
        return false;
    }
#endif

    ALOGD("init succeed");
    return true;
}

Return<void> CarPowerDaemon::initUsbDevice()
{
    char platform[256];
    const char *usbDevice = "";
    const char *usbDevice2 = "";

    mUsbDevice.clear();
    mUsbDevice2.clear();

    property_get(BOARD_PLATFORM_PROP, platform, "");

    ALOGD("Board platform '%s'",  platform);

    if (!strcmp(platform, "msmnile") ||
        !strcmp(platform, "sdmshrike"))
    {
        // Hana, Poipu
        usbDevice  = "/sys/devices/platform/soc/a600000.ssusb/mode";
        usbDevice2 = "/sys/devices/platform/soc/a800000.ssusb/mode";
    }
    else if (!strcmp(platform, "sm6150"))
    {
        // Talos
        usbDevice  = "/sys/bus/platform/devices/a600000.ssusb/mode";
        usbDevice2 = "/sys/bus/platform/devices/a800000.hsusb/mode";
    }
    else if (!strcmp(platform, "msm8996"))
    {
        // MSM8996
        usbDevice  = "/sys/devices/soc/6a00000.ssusb/mode";
        usbDevice2 = "/sys/devices/soc/7600000.hsusb/mode";
    }
    else
    {
        ALOGE("Unknown platform '%s'",  platform);
        return Void();
    }

    ALOGD("usbDevice  '%s' ", usbDevice);
    ALOGD("usbDevice2 '%s' ", usbDevice2);

    mUsbDevice.assign(usbDevice);
    mUsbDevice2.assign(usbDevice2);
    return Void();
}

Return<void> CarPowerDaemon::onPropertyEvent(const hidl_vec<VehiclePropValue>& propValues)
{
    ALOGD("onPropertyEvent: size %d",  (int)propValues.size());
    return Void();
}

Return<void> CarPowerDaemon::onPropertySet(const VehiclePropValue& propValue)
{
#ifdef OLD_IVEHICLE
    UNUSED(propValue);
#else
    int32_t property = propValue.prop;
    int32_t state = propValue.value.int32Values[0];
    int32_t param = propValue.value.int32Values[1];

    ALOGV("onPropertySet: prop %d, state %d, param %d", property, state, param);

    if (property == AP_POWER_STATE_REPORT)
    {
        switch (state)
        {
            case REPORT_DEEP_SLEEP_ENTRY:
                ALOGD("onPropertySet: deep sleep entry");
                setEvent(&mEventHandle, EVENT_DEEP_SLEEP_ENTRY);
                break;
            case REPORT_DEEP_SLEEP_EXIT:
                ALOGD("onPropertySet: deep sleep exit");
                setEvent(&mEventHandle, EVENT_DEEP_SLEEP_EXIT);
                break;
            case REPORT_SHUTDOWN_POSTPONE:
                ALOGD("onPropertySet: shutdown postpone");
                setEvent(&mEventHandle, EVENT_SHUTDOWN_POSTPONE);
                break;
#ifndef IVEHICLE_IN_P
            case REPORT_SHUTDOWN_CANCELLED:
                ALOGD("onPropertySet: shutdown cancelled");
                setEvent(&mEventHandle, EVENT_SHUTDOWN_CANCELLED);
                break;
#endif
            default:
                // Not handle
                break;
        }
    }
    else
    {
        ALOGW("onPropertySet: Unknown prop %d", property);
    }
#endif

    return Void();
}

Return<void> CarPowerDaemon::onPropertySetError(StatusCode errorCode, int32_t propId, int32_t areaId)
{
    ALOGE("onPropertySetError: error %d, prop %d, area %d", errorCode, propId, areaId);
    return Void();
}

Return<void> CarPowerDaemon::VehicleThreadRoutine()
{
    uint16_t result = 0;
    uint32_t eventBits = 0;

    ALOGD("vehicle thread enter");

    do
    {
        result = waitEvent(&mEventHandle, &eventBits);
        if (result != RESULT_SUCCESS)
        {
            ALOGE("wait event fail");
            break;
        }

        if (mExitThread)
        {
            ALOGD("exit thread");
            break;
        }

        handleEvent(eventBits);
    }
    while (1);

    ALOGD("vehicle thread leave");
    return Void();
}

Return<void> CarPowerDaemon::handleEvent(uint32_t eventBits)
{
    switch (eventBits)
    {
        case EVENT_SUSPEND:
            handleSystemSuspend();
            break;

        case EVENT_RESUME:
            handleSystemResume();
            break;

        case EVENT_DEEP_SLEEP_EXIT:
            // fall-through
        case EVENT_SHUTDOWN_CANCELLED:
            handleDeepSleepExit();
            break;

        case EVENT_SHUTDOWN_POSTPONE:
            // fall-through
        case EVENT_DEEP_SLEEP_ENTRY:
            handleDeepSleepEntry();
            break;

        default:
            ALOGW("NOT handle event %d", eventBits);
            break;
    }

    return Void();
}

Return<bool> CarPowerDaemon::initVehicle()
{
    mVehicle = IVehicle::getService();

    if (mVehicle == nullptr)
    {
        ALOGE("get IVehicle service fail");
        return false;
    }

    return subscribeVehicle();
}

Return<bool> CarPowerDaemon::subscribeVehicle()
{
#ifdef OLD_IVEHICLE
    return true;
#else
    bool res = false;
    int retry = 0;
    StatusCode status;
    hidl_vec<SubscribeOptions> options =
    {
        SubscribeOptions
        {
            .propId = AP_POWER_STATE_REPORT,
            .flags = SubscribeFlags::EVENTS_FROM_ANDROID
        },
    };

    if (mVehicle == nullptr)
    {
        return false;
    }

    do
    {
        status = mVehicle->subscribe(this, options);

        if (isSuccess(status))
        {
            ALOGD("subscribe vehicle done");
            res = true;
            break;
        }

        if (retry++ < MAX_RETRY_TIME)
        {
            sleep(1);
            continue;
        }
        else
        {
            ALOGE("subscribe vehicle fail, status: %d", status);
            break;
        }
    }
    while (1);

    return res;
#endif
}

#ifdef USE_SOCKET
Return<bool> CarPowerDaemon::openSocket()
{
    struct epoll_event epollEvent;
    struct sockaddr_in sockAddr;
    bool res = false;

    mEpollEventSet = (struct epoll_event *) calloc(MAX_EVENTS, sizeof(struct epoll_event));
    if (mEpollEventSet == nullptr)
    {
        return false;
    }

    mSocket = socket(AF_INET, SOCK_STREAM, 0);

    if (mSocket < 0)
    {
        LOG_ERR("create socket fail");
        return false;
    }

    memset(&sockAddr, 0, sizeof(sockAddr));
    sockAddr.sin_family = AF_INET;
    sockAddr.sin_addr.s_addr = INADDR_ANY;
    sockAddr.sin_port = htons(PORT);

    do
    {
        if (bind(mSocket, (struct sockaddr*) &sockAddr, sizeof(sockAddr)) < 0)
        {
            LOG_ERR("bind fail");
            break;
        }

        if (listen(mSocket, MAX_CLIENT_COUNT) < 0)
        {
            LOG_ERR("listen fail");
            break;
        }

        mEpollFd = epoll_create(MAX_EVENTS);
        if (mEpollFd < 0)
        {
            LOG_ERR("epoll_create fail");
            break;
        }

        epollEvent.data.fd = mSocket;
        epollEvent.events = EPOLLIN;
        if (epoll_ctl(mEpollFd, EPOLL_CTL_ADD, mSocket, &epollEvent) < 0)
        {
            LOG_ERR("epoll_ctl EPOLL_CTL_ADD fail");
            break;
        }

        ALOGD("open socket done, fd: %d", mSocket);
        res = true;
    }
    while (0);

    if (!res)
    {
        closeSocket();
    }

    return res;
}

Return<void> CarPowerDaemon::closeSocket()
{
    ALOGD("closeSocket: mSocket %d, mEpollFd %d", mSocket, mEpollFd);

    if (mEpollFd >= 0)
    {
        close(mEpollFd);
        mEpollFd = -1;
    }

    if (mSocket >= 0)
    {
        close(mSocket);
        mSocket = -1;
    }

    return Void();
}

Return<void> CarPowerDaemon::addClient(int fd)
{
    ALOGD("add client fd: %d", fd);

    if (fd < 0)
        return Void();

    mClientFds.push_back(fd);
    return Void();
}

Return<void> CarPowerDaemon::removeClient(int& fd)
{
    bool found = false;

    ALOGD("remove client fd: %d", fd);

    if (fd < 0)
        return Void();

    for (auto it = mClientFds.begin(); it != mClientFds.end();)
    {
        if (*it == fd)
        {
            found = true;
            it = mClientFds.erase(it);
        }
        else
        {
            ++it;
        }
    }

    if (found)
    {
        close(fd);
        fd = -1;
    }

    return Void();
}

Return<void> CarPowerDaemon::startSocketServer()
{
    struct epoll_event epollEvent;
    int cli_fd = -1;
    struct sockaddr_un cli_addr;
    socklen_t cli_len = sizeof(cli_addr);
    uint8_t buf[MAX_BUF_SIZE];
    int buf_size = sizeof(buf);

    ALOGD("socket server enter");

    while (1)
    {
        int n, i, epoll_event_fd;
        n = epoll_wait(mEpollFd, mEpollEventSet, MAX_EVENTS, -1);
        for (i = 0; i < n; i++)
        {
            epoll_event_fd = mEpollEventSet[i].data.fd;
            if ((mEpollEventSet[i].events & EPOLLERR) || (mEpollEventSet[i].events & EPOLLHUP))
            {
                ALOGD("Received EPOLLERR or EPOLLHUP event from client with fd: %d", epoll_event_fd);
                removeClient(epoll_event_fd);
                continue;
            }

            if (mSocket == epoll_event_fd)   /* New connetion request from client */
            {
                cli_fd = accept(mSocket, (struct sockaddr *) &cli_addr, &cli_len);
                if (cli_fd < 0)
                {
                    LOG_ERR("accept fail");
                    break;
                }

                ALOGD("Accepted socket connection from client with fd: %d", cli_fd);
                addClient(cli_fd);

                epollEvent.data.fd = cli_fd;
                epollEvent.events = EPOLLIN;
                if ((epoll_ctl(mEpollFd, EPOLL_CTL_ADD, cli_fd, &epollEvent)) < 0)
                {
                    LOG_ERR("epoll_ctl for new connection fail");
                    break;
                }
                ALOGV("Added client with fd: %d to the epoll", cli_fd);
            }
            else
            {
                /* receive power command from client */
                ssize_t ret;
                int flags = 0;

                ret = recv(epoll_event_fd, buf, buf_size, flags);
                if (ret > 0)
                {
                    handlePowerCommand(epoll_event_fd, buf, ret);
                }
                else if (ret == 0)
                {
                    ALOGW("client socket closed");
                    removeClient(epoll_event_fd);
                }
                else
                {
                    LOG_ERR("recv fail");
                }
            }
        }
    }

    ALOGE("socket server exit");
    return Void();
}
#endif

Return<void> CarPowerDaemon::start()
{
    ALOGD("start");

#ifdef USE_SOCKET
    /* Block infinitely to accept socket connection and handle power command. */
    startSocketServer();
#else
    mVehicleThread.join();
    ALOGE("vehicle thread joined");
#endif

    return Void();
}

Return<bool> CarPowerDaemon::isPowerCommand(uint8_t *buf, int size, const char *cmd)
{
    int length = (int) strlen(cmd);
    return  (size >= length) && !memcmp(buf, cmd, length);
}

Return<void> CarPowerDaemon::handlePowerCommand(int fd, uint8_t *buf, int size)
{
    ALOGD("handlePowerCommand: fd %d, size %d", fd, size);

    if ((fd < 0) || !buf || (size <= 0))
    {
        return Void();
    }

    if (isPowerCommand(buf, size, SYS_SUSPEND_CMD))
    {
        handleSuspendCommand(fd);
    }
    else
    {
        /* Always consider as resume command. */
        handleResumeCommand(fd);
    }

    return Void();
}

Return<void> CarPowerDaemon::handleSuspendCommand(int fd)
{
    /* Notify client that suspend command is received. */
    sendResponse(fd, SYS_SUSPEND_RESP);

    setEvent(&mEventHandle, EVENT_SUSPEND);
    return Void();
}

Return<void> CarPowerDaemon::handleResumeCommand(int fd)
{
    /* Notify client that resume command is received. */
    sendResponse(fd, SYS_RESUME_RESP);

    setEvent(&mEventHandle, EVENT_RESUME);
    return Void();
}

Return<void> CarPowerDaemon::sendResponse(int fd, const char *resp)
{
    ssize_t ret;
    size_t len = strlen(resp);

    ALOGD("sendResponse: fd %d, resp '%s' ", fd, resp);

    ret = write(fd, resp, len);

    if (ret != (ssize_t) len)
    {
        LOG_ERR("sendResponse: write fail");
    }

    return Void();
}

Return<void> CarPowerDaemon::handleDeepSleepEntry()
{
    ALOGD("deep sleep entry");
    if (mEnableUsbPowerManager)
    {
        detachUsb(mUsbDevice.c_str(), mUsbModeSaved);
        detachUsb(mUsbDevice2.c_str(), mUsbModeSaved2);
    }
    return Void();
}

Return<void> CarPowerDaemon::handleDeepSleepExit()
{
    ALOGD("deep sleep exit");
    if (mEnableUsbPowerManager)
    {
        attachUsb(mUsbDevice.c_str(), mUsbModeSaved);
        attachUsb(mUsbDevice2.c_str(), mUsbModeSaved2);
    }
    return Void();
}

Return<void> CarPowerDaemon::handleSystemSuspend()
{
    mSuspendReceived = true;

    systemSuspend();

    return Void();
}

Return<void> CarPowerDaemon::handleSystemResume()
{
    if (!mSuspendReceived)
    {
        ALOGW("handleSystemResume: ignore due to suspend cmd not received");
        return Void();
    }

    mSuspendReceived = false;

    systemResume();

    return Void();
}

Return<void> CarPowerDaemon::systemSuspend()
{
    ALOGD("system suspend");
#ifdef OLD_IVEHICLE
    setPowerState(AP_POWER_STATE, SET_DEEP_SLEEP_ENTRY, 0);
#elif defined(IVEHICLE_IN_P)
    setPowerState(AP_POWER_STATE_REQ, REQ_SHUTDOWN_PREPARE, FLAG_SHUTDOWN_PARAM_CAN_SLEEP);
#else
    setPowerState(AP_POWER_STATE_REPORT, REPORT_SHUTDOWN_PREPARE, FLAG_SHUTDOWN_PARAM_CAN_SLEEP);
#endif
    return Void();
}

Return<void> CarPowerDaemon::systemResume()
{
    ALOGD("system resume");
#ifdef OLD_IVEHICLE
    setPowerState(AP_POWER_STATE, SET_DEEP_SLEEP_EXIT, 0);
#elif defined(IVEHICLE_IN_P)
    setPowerState(AP_POWER_STATE_REQ, REQ_ON_FULL, 0);
#else
    setPowerState(AP_POWER_STATE_REPORT, REPORT_ON, 0);
#endif
    return Void();
}

Return<void> CarPowerDaemon::setPowerState(int32_t prop, int32_t state, int32_t param)
{
    StatusCode status;
    VehiclePropValue power_state;

    ALOGD("setPowerState: prop 0x%x state %d, param %d", prop, state, param);

    power_state.prop = prop;
    power_state.value.int32Values = std::vector<int32_t>(2);
    power_state.value.int32Values[0] = state;
    power_state.value.int32Values[1] = param;

    status = set(&power_state);
    if (!isSuccess(status))
    {
        ALOGE("setPowerState: fail to set state %d, param %d, status: %d", state, param, status);
    }

    return Void();
}

Return<StatusCode> CarPowerDaemon::set(VehiclePropValue *propValue)
{
    StatusCode status;

    ALOGD("set: property 0x%x", propValue->prop);

    status = mVehicle->set(*propValue);
    return status;
}

Return<StatusCode> CarPowerDaemon::get(VehiclePropValue *propValue)
{
    StatusCode status = StatusCode::TRY_AGAIN;
    bool called = false;

    ALOGD("get: prop %d", propValue->prop);

    // Call Vehicle HAL, which will block until the callback is completed
    mVehicle->get(*propValue,
                  [propValue, &status, &called]
                  (StatusCode s, const VehiclePropValue& v)
                  {
                      status = s;
                      *propValue = v;
                      called = true;
                  });

    if (!called)
    {
        ALOGE("fail to get property value");
    }

    return status;
}

Return<bool> CarPowerDaemon::isSuccess(StatusCode status)
{
    return status == StatusCode::OK;
}

Return<bool> CarPowerDaemon::isUsbDetached(std::string &usbMode)
{
    const char *str = usbMode.c_str();
    return str && !strncmp(str, USB_MODE_NONE, strlen(USB_MODE_NONE));
}

Return<void> CarPowerDaemon::detachUsb(const char *device, std::string &usbMode)
{
    int fd;
    const char *cmd = USB_MODE_NONE;

    if (!usbMode.empty())
    {
        /* Ignore because usb mode has been stored. */
        return Void();
    }

    fd = openUsbMode(device);
    if (fd < 0)
    {
        return Void();
    }

    /* store usb mode */
    if (!readUsbMode(fd, usbMode) ||
        isUsbDetached(usbMode))
    {
        close(fd);
        return Void();
    }

    if (strncmp(usbMode.c_str(), USB_MODE_HOST, strlen(USB_MODE_HOST)))
    {
        ALOGD("detach usb, write '%s' into fd %d ('%s')", cmd, fd, device);

        writeUsbMode(fd, cmd, strlen(cmd));
    }

    close(fd);

    return Void();
}

Return<void> CarPowerDaemon::attachUsb(const char *device, std::string &usbMode)
{
    int fd;

    if (isUsbDetached(usbMode))
    {
        /* Ignore because usb isn't attached when to suspend. */
        return Void();
    }

    fd = openUsbMode(device);
    if (fd < 0)
    {
        return Void();
    }

    ALOGD("attach usb, write '%s' into fd %d ('%s')", usbMode.c_str(), fd, device);

    /* restore original usb mode */
    writeUsbMode(fd, usbMode);

    close(fd);

    /* Clear usb mode ever stored */
    usbMode.clear();

    return Void();
}

Return<int> CarPowerDaemon::openUsbMode(const char *device)
{
    int fd = open(device, O_RDWR);

    if (fd < 0)
    {
        LOG_ERR("open usb mode fail");
    }

    return fd;
}

Return<bool> CarPowerDaemon::readUsbMode(int fd, std::string &usbMode)
{
    char buf[256];
    ssize_t ret;

    ret = readUsbMode(fd, buf, sizeof(buf) - 1);


    if ((ret >= 0) && ((unsigned long) ret < sizeof(buf)))
    {
        buf[ret] = '\0';

        ALOGD("read usb mode '%s' ", buf);

        usbMode.assign(buf);
        return true;
    }

    return false;
}

Return<ssize_t> CarPowerDaemon::readUsbMode(int fd, void *buf, size_t count)
{
    ssize_t ret = read(fd, buf, count);

    if (ret <= 0)
    {
        LOG_ERR("read usb mode fail");
    }

    return ret;
}

Return<bool> CarPowerDaemon::writeUsbMode(int fd, std::string &usbMode)
{
    const char *str = usbMode.c_str();
    size_t len = strlen(str);
    ssize_t ret;

    ret = writeUsbMode(fd, str, len);

    return (ret == (ssize_t) len);
}

Return<ssize_t> CarPowerDaemon::writeUsbMode(int fd, const void *buf, size_t count)
{
    ssize_t ret = write(fd, buf, count);

    if (ret != (ssize_t) count)
    {
        LOG_ERR("write usb mode fail");
    }

    return ret;
}

/* ------------------------------------------------------------------------------- */

int main()
{
    if (!CarPowerDaemon::isCarPowerManagerEnabled())
    {
        ALOGW("car power manager not enabled");
        sleep(INFINITE_TIME);
        return 0;
    }

    CarPowerDaemon *carPower = new CarPowerDaemon();

    if (!carPower || !carPower->init())
    {
        return 1;
    }

    carPower->start();

    delete carPower;

    ALOGD("exit car power daemon");
    return 0;
}
