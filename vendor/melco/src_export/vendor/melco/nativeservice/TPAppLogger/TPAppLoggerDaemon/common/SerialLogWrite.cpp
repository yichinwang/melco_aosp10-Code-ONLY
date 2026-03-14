/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#define LOG_TAG "tpapploggerd"

#include "tpapplogger.h"
#include "SerialLogWrite.h"

namespace mitsubishielectric {
namespace ahu {
namespace tpapploggerd {

/**
 * Output TPApp Logger result to serial log
 *
 * @param[in] result - output result
 * @return void
 */
void SerialLogWrite::outputTPAppLoggerResult(const int result)
{
    std::string output = "";
    if (result == TLD_RESULT_SUCCESS)
    {
        output = "Acquisition of Third Party Application Logger completed. ";
    }
    else
    {
        // Generate failure reason string
        std::string tmpResultString = getResultStr(result);
        output = "Acquisition of Third Party Application Logger failed.[result:" + tmpResultString + "] ";
    }

    // Add SAM status string
    output += getSamFunctionStr();

    // Output to Logdog Serial log
    TLD_INFO_SERIAL_LOG("%s", output.c_str());
}

/**
 * Generate failure reason string
 *
 * @param[in] result - output result
 * @return failure reason string
 */
std::string SerialLogWrite::getResultStr(const int result)
{
    std::string outString = "";

    if (TLD_SERIALWRITE_RESULT_MAP.count(result) != 0)
    {
        outString = TLD_SERIALWRITE_RESULT_MAP.at(result);
    }
    else
    {
        outString = "Unknown";
    }

    return outString;
}

/**
 * Generate SAM status string
 *
 * @return SAM status string
 */
std::string SerialLogWrite::getSamFunctionStr()
{
    std::string outString = "";

    // Getting SAM status
    bool isSamFunction = SamFunctionController::getInstance().isSamFunction();

    std::string tmpSamStateString = isSamFunction ? "Enabled" : "Disabled";
    outString = "SAM[" + tmpSamStateString + "]";

    return outString;
}

} // namespace tpapploggerd
} // namespace ahu
} // namespace mitsubishielectric
