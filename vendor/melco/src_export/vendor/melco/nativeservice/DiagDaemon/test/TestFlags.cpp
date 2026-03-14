/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TestFlags.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace testflags {

static bool command_listener_callback_flag = true;
static bool command_listener_testflag = true;
static bool cpu_com_testflag = true;
static bool diag_daemon_testflag = true;
static bool dtc_manager_testflag = true;
static bool uevent_testflag = true;

void set_command_listener_callback_flag(bool flag)
{
    command_listener_callback_flag = flag;
}

bool get_command_listener_callback_flag()
{
    return command_listener_callback_flag;
}

void set_command_listener_testflag(bool flag)
{
    command_listener_testflag = flag;
}

bool get_command_listener_testflag()
{
    return command_listener_testflag;
}

void set_cpu_com_testflag(bool flag)
{
    cpu_com_testflag = flag;
}

bool get_cpu_com_testflag()
{
    return cpu_com_testflag;
}

void set_diag_daemon_testflag(bool flag)
{
    diag_daemon_testflag = flag;
}

bool get_diag_daemon_testflag()
{
    return diag_daemon_testflag;
}

void set_dtc_manager_testflag(bool flag)
{
    dtc_manager_testflag = flag;
}

bool get_dtc_manager_testflag()
{
    return dtc_manager_testflag;
}

void set_uevent_testflag(bool flag)
{
    uevent_testflag = flag;
}

bool get_uevent_testflag()
{
    return uevent_testflag;
}

}  // namespace testflags
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
