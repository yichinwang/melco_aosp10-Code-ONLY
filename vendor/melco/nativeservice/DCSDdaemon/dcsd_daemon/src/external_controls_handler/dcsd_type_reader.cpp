// COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
// ALL RIGHTS RESERVED

#include "dcsd_type_reader.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsd_daemon {

std::string DCSD_SER_PATH = "/sys/devices/platform/soc/88c000.i2c/i2c-3/3-000c";
std::string ACSD_PANEL_PATH = "/sys/devices/platform/acsd-panel";

DcsdTypeReader::DcsdTypeReader(IDirectoryChecker& directoryChecker)
    : directoryChecker_{directoryChecker}
{
}

DisplayType DcsdTypeReader::GetCurrentCsdType()
{
    DisplayType type;
    if (directoryChecker_.isDirExists(ACSD_PANEL_PATH)) {
        type = DisplayType(DisplayType::ACSD_TYPE, 0, 0, 0);
    }
    else if (directoryChecker_.isDirExists(DCSD_SER_PATH)) {
        type = DisplayType(DisplayType::DCSD_TYPE, 0, 0, 0);
    }
    return type;
}

}  // namespace dcsd_daemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
