/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include "common/LogdogSerialLogWrite.h"
#include "cutils/properties.h"
#include "externalif/VehicleConfigClient.h"
#ifdef private
#undef private
#endif
#include "gmock/gmock.h"
#include <gtest/gtest.h>
#define private public

using ::testing::_;
using ::testing::AnyNumber;
using ::testing::Return;

namespace mitsubishielectric
{
namespace ahu
{
namespace logdogdaemon
{

// class VehicleConfigClientMock {
// public:
//   MOCK_METHOD0(getEOLResetFlagStatus, int());
// };

TEST(LogdogSerialLogWrite, outputLogBackup)
{
    std::cerr << "LogdogSerialLogWrite_0" << std::endl;
    // LDD_LOGDOGSERIALWRITE_KIND_TRIGGER
    SerialOutputInfo input;
    LogdogSerialLogWrite::outputLogBackup(input);

    input.outputSerialKind = LDD_LOGDOGSERIALWRITE_KIND_ADD;
    input.isSuccess = true;
    LogdogSerialLogWrite::outputLogBackup(input);

    input.outputSerialKind = LDD_LOGDOGSERIALWRITE_KIND_DELETE;
    input.isSuccess = true;
    LogdogSerialLogWrite::outputLogBackup(input);

    input.outputSerialKind = LDD_LOGDOGSERIALWRITE_KIND_START;
    input.isSuccess = true;
    LogdogSerialLogWrite::outputLogBackup(input);

    // LDD_VC_EOL_RESET_EXECUTED
    input.outputSerialKind = LDD_LOGDOGSERIALWRITE_KIND_START;
    input.isSuccess = false;
    LogdogSerialLogWrite::outputLogBackup(input);

    // LDD_VC_EOL_RESET_UNKNOWN
    VehicleConfigClient::getInstance().initialize();

    input.outputSerialKind = LDD_LOGDOGSERIALWRITE_KIND_RESULT;
    input.isSuccess = true;
    LogdogSerialLogWrite::outputLogBackup(input);

    // LDD_VC_EOL_RESET_NOT_EXECUTED
    property_set("vendor.vcd", "running");

    input.outputSerialKind = LDD_LOGDOGSERIALWRITE_KIND_RESULT;
    input.isSuccess = false;
    LogdogSerialLogWrite::outputLogBackup(input);
}

TEST(LogdogSerialLogWrite, outputSamTypeNotification)
{
    LogdogSerialLogWrite::outputSamTypeNotification("", true);
    LogdogSerialLogWrite::outputSamTypeNotification("", false);
}

TEST(LogdogSerialLogWrite, outputSamFunctionChange)
{
    std::vector<int> samFunction = { 1, 2 };
    LogdogSerialLogWrite::outputSamFunctionChange(samFunction);
    samFunction.clear();
    LogdogSerialLogWrite::outputSamFunctionChange(samFunction);
}

TEST(LogdogSerialLogWrite, outputResouceLoggerNotification)
{
    LogdogSerialLogWrite::outputResouceLoggerNotification("samFunction");
    std::cerr << "LogdogSerialLogWrite_1" << std::endl;
}

} // namespace logdogdaemon
} // namespace ahu
} // namespace mitsubishielectric
