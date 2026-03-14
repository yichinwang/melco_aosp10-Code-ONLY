/*
 * Copyright (c) 2018 Qualcomm Technologies, Inc.
 * All Rights Reserved.
 * Confidential and Proprietary - Qualcomm Technologies, Inc.
 */

#define LOG_TAG "CarPowerTest"
#include <utils/Log.h>

#include <unistd.h>
#include <sys/stat.h>
#include <sys/socket.h>
#include <netinet/in.h>
#include <arpa/inet.h>
#include <fcntl.h>
#include <errno.h>
#include <stdlib.h>
#include <sys/types.h>
#include <sys/un.h>
#include <stdio.h>
#include <sys/syscall.h>
#include <pthread.h>
#include <string.h>
#include <stdint.h>
#include <stdbool.h>
#include <time.h>
#include <signal.h>

#include <hidl/HidlTransportSupport.h>
#include <utils/Errors.h>
#include <utils/StrongPointer.h>
#include <utils/Log.h>

#include "android-base/macros.h"

#include <hwbinder/ProcessState.h>

#include <vhal_v2_0/VehicleUtils.h>
#include <android/hardware/automotive/vehicle/2.0/IVehicle.h>
#include <vendor/qti/hardware/automotive/vehicle/1.0/IQtiVehicle.h>

using namespace ::android::hardware::automotive::vehicle::V2_0;
using namespace vendor::qti::hardware::automotive::vehicle::V1_0;
using ::android::hardware::Return;
using ::android::hardware::Void;
using ::android::hardware::hidl_vec;
using ::android::hardware::hidl_handle;
using ::android::sp;


#define INVALID_PORT_NUMBER             (0xFFFF)
#define IS_VALID_PORT(p)                ((p) != INVALID_PORT_NUMBER)

// Power command
#define SYS_SUSPEND_CMD                 "off"
#define SYS_RESUME_CMD                  "on"

#define DEFAULT_CMD                     SYS_SUSPEND_CMD
#define DEFAULT_IP_ADDR                 "127.0.0.1:8001"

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

#define LOG_ERR(s)                      ALOGE("%s: %s, err %d (%s)", __func__, s, errno, strerror(errno))


static uint32_t local_argc = 0;
static char **local_argv = NULL;
static const char *test_cmd = DEFAULT_CMD;
#ifdef USE_SOCKET
static const char *ip_addr = DEFAULT_IP_ADDR;
#endif

static void init_search_arg(uint32_t argc, char *argv[])
{
    local_argc = argc;
    local_argv = argv;
}

static char *search_arg(uint32_t *argi, const char *prefix, char **parameter, char **value)
{
    bool exact = false;
    uint32_t index = 1;
    size_t prefixLen = strlen(prefix);

    if (argi == NULL)
    {
        exact = true;
        argi = &index;
    }

    for ( ; *argi < local_argc; ++*argi)
    {
        if ((exact && (strcmp(prefix, local_argv[*argi]) == 0)) ||
            (!exact && (strncmp(prefix, local_argv[*argi], prefixLen) == 0)))
        {
            if (parameter != NULL)
            {
                *parameter = local_argv[*argi];
            }

            ++*argi;

            if ((*argi < local_argc) && (strncmp("--", local_argv[*argi], 2) != 0))
            {
                if (value != NULL)
                {
                    *value = local_argv[*argi];
                }

                ++*argi;
                return local_argv[*argi - 1];
            }

            if (value != NULL)
            {
                *value = NULL;
            }

            return local_argv[*argi - 1];
        }
    }

    return NULL;
}

static bool show_help()
{
    char *parameter, *value;

    if (search_arg(NULL, "--h", &parameter, &value) ||
        search_arg(NULL, "--help", &parameter, &value))
    {
        ALOGI("show help");
        ALOGI("car_power_test [--h | --help] | [--cmd] ");
        ALOGI("    --h | --help : show help                                    ");
#ifdef USE_SOCKET
        ALOGI("    --ip-addr    : ip address with port 8001                    ");
        ALOGI("                   e.g. 127.0.0.1:8001   (default)              ");
#endif
        ALOGI("    --cmd        : notify power command (off | on | full)       ");
        ALOGI("                   off  - notify suspend  (default)             ");
        ALOGI("                   on   - notify resume                         ");
        ALOGI("");
        return true;
    }
    else
    {
        return false;
    }
}

static bool init_parameter()
{
    char *parameter, *value;

#ifdef USE_SOCKET
    if (search_arg(NULL, "--ip-addr", &parameter, &value))
    {
        if (value == NULL)
        {
            return false;
        }

        ip_addr = value;
    }
#endif

    if (search_arg(NULL, "--cmd", &parameter, &value))
    {
        if (value == NULL)
        {
            return false;
        }

        test_cmd = value;
    }

    return true;
}

#ifdef USE_SOCKET
static bool get_ip_addr(const char *name, char *addr, int addr_size, uint16_t *port)
{
    uint32_t temp_val[4];
    uint32_t temp_port = 0;

    if (!name || !addr || !addr_size || !port)
    {
        return false;
    }

    /*  Case1. name for tcp/ip address with port, such as "192.168.0.1:80"
     *  Case2. name for tcp/ip address, such as "127.0.0.1"
     */
    if (sscanf(name, "%d.%d.%d.%d:%d", &temp_val[0], &temp_val[1], &temp_val[2], &temp_val[3], &temp_port) == 5)
    {
        snprintf(addr, addr_size, "%d.%d.%d.%d", temp_val[0], temp_val[1], temp_val[2], temp_val[3]);
    }
    else if (sscanf(name, "%d.%d.%d.%d", &temp_val[0], &temp_val[1], &temp_val[2], &temp_val[3]) == 4)
    {
        snprintf(addr, addr_size, "%d.%d.%d.%d", temp_val[0], temp_val[1], temp_val[2], temp_val[3]);
        temp_port = INVALID_PORT_NUMBER;
    }
    else
    {
        return false;
    }

    *port = (uint16_t) (temp_port & 0xFFFF);

    return true;
}

static int connect_socket(const char *ip, uint16_t port)
{
    int sock_fd = -1;
    struct sockaddr_in server_addr;
    socklen_t server_addr_len = 0;
    int ret = 0;

    sock_fd = socket(AF_INET, SOCK_STREAM, 0);

    if (sock_fd < 0)
    {
        LOG_ERR("create socket fail");
        return -1;
    }

    memset(&server_addr, 0, sizeof(server_addr));
    server_addr.sin_family = AF_INET;
    server_addr.sin_addr.s_addr = inet_addr(ip);

    if (IS_VALID_PORT(port))
        server_addr.sin_port = htons(port);

    server_addr_len = sizeof(server_addr);

    ret = connect(sock_fd, (struct sockaddr *) &server_addr, server_addr_len);
    if (ret < 0)
    {
        LOG_ERR("connect fail");
        close(sock_fd);
        return -1;
    }

    return sock_fd;
}

static void write_data(int sock, const char *str)
{
    ssize_t ret, size;
    int flags = 0;

    if ((sock < 0) || (str == NULL))
        return;

    size = (ssize_t) strlen(str);

    ret = send(sock, str, size, flags);

    if (ret != size)
    {
        LOG_ERR("write data fail");
    }
}

static void read_data(int sock, char *buf, size_t size)
{
    ssize_t ret;
    int flags = 0;

    if ((sock < 0) || !buf || !size)
        return;

    ret = recv(sock, buf, size, flags);

    if (ret >= 0)
    {
        buf[ret] = '\0';
    }
}

static bool notify_power_cmd(const char *cmd, const char *addr, uint16_t port)
{
    char str[128] = { 0 };
    int sock = -1;

    if (!cmd || !addr)
        return false;

    ALOGD("%s: connect socket, ip_addr %s:%d", __func__, addr, port);
    sock = connect_socket(addr, port);
    if (sock < 0)
    {
        return false;
    }

    ALOGD("%s: send '%s' ", __func__, cmd);
    write_data(sock, cmd);

    read_data(sock, str, sizeof(str));
    ALOGD("%s: recv '%s' ", __func__, str);

    close(sock);
    return true;
}

static bool handle_cmd(const char *cmd)
{
    char addr[128] = { 0 };
    uint16_t port = 0;

    if (!cmd)
        return false;

    if (!get_ip_addr(ip_addr, addr, sizeof(addr), &port))
    {
        ALOGE("fail to parse ip addr for '%s' ", ip_addr);
        return false;
    }

    if (!strcmp(cmd, SYS_SUSPEND_CMD))
    {
        return notify_power_cmd(SYS_SUSPEND_CMD, addr, port);
    }
    else if (!strcmp(cmd, SYS_RESUME_CMD))
    {
        return notify_power_cmd(SYS_RESUME_CMD, addr, port);
    }
    else
    {
        ALOGE("invalid test cmd: %s", cmd);
        return false;
    }
}
#else
static bool set_power_state(int32_t prop, int32_t state, int32_t param)
{
    sp<IVehicle> vehicle;
    StatusCode status;
    VehiclePropValue power_state;

    vehicle = IVehicle::getService();
    if (vehicle == nullptr)
    {
        ALOGE("get IVehicle service fail");
        return false;
    }

    power_state.prop = prop;
    power_state.value.int32Values = std::vector<int32_t>(2);
    power_state.value.int32Values[0] = state;
    power_state.value.int32Values[1] = param;

    status = vehicle->set(power_state);
    if (status == StatusCode::OK)
    {
        ALOGD("set power state (%d, %d) done", state, param);
        return true;
    }
    else
    {
        ALOGE("set power state (%d, %d) fail, status: %d", state, param, status);
        return false;
    }
}

static bool notify_suspend()
{
    ALOGD("notify suspend");

#ifdef OLD_IVEHICLE
    return set_power_state(AP_POWER_STATE, SET_DEEP_SLEEP_ENTRY, 0);
#elif defined(IVEHICLE_IN_P)
    return set_power_state(AP_POWER_STATE_REQ, REQ_SHUTDOWN_PREPARE, FLAG_SHUTDOWN_PARAM_CAN_SLEEP);
#else
    return set_power_state(AP_POWER_STATE_REPORT, REPORT_SHUTDOWN_PREPARE, FLAG_SHUTDOWN_PARAM_CAN_SLEEP);
#endif
}

static bool notify_resume()
{
    ALOGD("notify resume");

#ifdef OLD_IVEHICLE
    return set_power_state(AP_POWER_STATE, SET_DEEP_SLEEP_EXIT, 0);
#elif defined(IVEHICLE_IN_P)
    return set_power_state(AP_POWER_STATE_REQ, REQ_ON_FULL, 0);
#else
    return set_power_state(AP_POWER_STATE_REPORT, REPORT_ON, 0);
#endif
}

static bool handle_cmd(const char *cmd)
{
    if (!cmd)
        return false;

    if (!strcmp(cmd, SYS_SUSPEND_CMD))
    {
        return notify_suspend();
    }
    else if (!strcmp(cmd, SYS_RESUME_CMD))
    {
        return notify_resume();
    }
    else
    {
        ALOGE("invalid test cmd: %s", cmd);
        return false;
    }   
}
#endif

/* ------------------------------------------------------------------------------- */

int main(int argc, char *argv[])
{
    init_search_arg(argc, argv);

    if (show_help())
    {
        return 0;
    }

    if (!init_parameter())
    {
        ALOGE("fail to parse parameter");
        return -1;
    }

#ifdef USE_SOCKET
    handle_cmd(test_cmd);
#else
    handle_cmd(test_cmd);
#endif

    return 0;
}
