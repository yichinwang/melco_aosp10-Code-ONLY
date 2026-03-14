/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gmock/gmock.h>

#include "Log/VehicleCameraDaemonLog.h"
#include <Log.h>

#define AGRG_ENABLE_LOGS "--enable_logging"
using namespace com::mitsubishielectric::ahu;

static bool ParseBoolFlag(const char* arg, const char* flag, bool& value)
{
    std::string flagname = flag;
    std::string argument = arg;
    const size_t flag_len = flagname.size();
    const size_t arg_len = argument.size();

    value = false;
    if (argument.compare(0, flag_len, flagname) == 0) {
        if (flag_len == arg_len) {
            value = true;
            return true;
        }

        argument = argument.substr(flag_len);
        if ((argument[0] == '=') && (argument.size() > 1)) {
            // 0, false, FALSE, no, NO
            value = !(((argument[1] == '0') || ((argument[1] == 'f')) || ((argument[1] == 'F')) ||
                       (argument[1] == 'n') || (argument[1] == 'N')));
            return true;
        }
    };

    return false;
}

GTEST_API_ int main(int argc, char** argv)
{
    printf("Running main() from %s\n", __FILE__);
    bool enable_logs = false;
    for (int i = 0; i < argc; ++i) {
        if (ParseBoolFlag(argv[i], AGRG_ENABLE_LOGS, enable_logs)) {
            break;
        }
    }

    // Init logs once
    if (enable_logs) {
        printf("Enable logs %d\n", enable_logs);
        normalrvc::InitializeVehicleCameraLogMessages();
        common::enableLogs(enable_logs);
    }

    /*
        You can control how much gMock tells you using the --gmock_verbose=LEVEL command-line flag,
        where LEVEL is a string with three possible values:

        - info: gMock will print all informational messages, warnings, and errors (most verbose). At
        this setting, gMock will also log any calls to the ON_CALL/EXPECT_CALL macros. It will
        include a stack trace in “uninteresting call” warnings.
        - warning: gMock will print both warnings and errors (less verbose); it will omit the stack
        traces in “uninteresting call” warnings. This is the default.
        - error: gMock will print errors only (least verbose).
    */
    testing::InitGoogleMock(&argc, argv);
    return RUN_ALL_TESTS();
}
