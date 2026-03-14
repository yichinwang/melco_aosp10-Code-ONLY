/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"

#include "externalif/VehicleConfigClient.h"
#include "LogdogSerialLogWrite.h"
#include "LogdogSerial.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {

void LogdogSerialLogWrite::outputLogBackup(const SerialOutputInfo& serialOutput)
{
    std::string output;
    switch (serialOutput.outputSerialKind)
    {
        case LDD_LOGDOGSERIALWRITE_KIND_TRIGGER:
            output = formatBackupRequest(serialOutput);
            break;

        case LDD_LOGDOGSERIALWRITE_KIND_ADD:
            output = formatAddQueue(serialOutput);
            break;

        case LDD_LOGDOGSERIALWRITE_KIND_DELETE:
            output = formatDeleteQueue(serialOutput);
            break;

         case LDD_LOGDOGSERIALWRITE_KIND_START:
            output = formatBackupStart(serialOutput);
            break;

         case LDD_LOGDOGSERIALWRITE_KIND_RESULT:
            output = formatBackupResult(serialOutput);
            break;

        default:
            
            break;
    }

    if (!output.empty())
    {
        output += getTriggerTypeStr(serialOutput.triggerType, serialOutput.tagString);
        output += getSamFunctionStr();
        output += getEOLResetFlagStr();

        
        LDD_INFO_SERIAL_LOG("%s", output.c_str());
    }
}

std::string LogdogSerialLogWrite::formatBackupRequest(const SerialOutputInfo& serialOutput)
{
    std::string result = "SnapshotLog acquisition trigger occurred: ";

    return result;
}

std::string LogdogSerialLogWrite::formatAddQueue(const SerialOutputInfo& serialOutput)
{
    std::string result = "SnapshotLog acquisition trigger queued: ";
    result += getResultQueueStr(serialOutput.retQue);

    return result;
}

std::string LogdogSerialLogWrite::formatDeleteQueue(const SerialOutputInfo& serialOutput)
{
    std::string result = "SnapshotLog acquisition trigger was removed from the queue: ";

    return result;
}

std::string LogdogSerialLogWrite::formatBackupStart(const SerialOutputInfo& serialOutput)
{
    std::string result;
    if(serialOutput.isSuccess)
    {
        result = "Acquisition of SnapshotLog started: ";
    }
    else
    {
        result = "Acquisition of SnapshotLog was not started: ";
    }

    return result;
}

std::string LogdogSerialLogWrite::formatBackupResult(const SerialOutputInfo& serialOutput)
{
    std::string result;
    if (serialOutput.isSuccess)
    {
        result = "Acquisition of SnapshotLog completed: ";
    }
    else
    {
        result = "Acquisition of SnapshotLog was not completed: ";
    }

    return result;
}


std::string LogdogSerialLogWrite::getResultQueueStr(const int retQue)
{
    std::string result = "";

    
    if (LDD_LOGDOGSERIALWRITE_QUEUE_RESULT_MAP.count(retQue) != 0)
    {
        result = LDD_LOGDOGSERIALWRITE_QUEUE_RESULT_MAP.at(retQue);
    }
    return result;
}

std::string LogdogSerialLogWrite::getTriggerTypeStr(const int triggerType, std::string tagString)
{
    std::string result = "";
    std::string tmpTagString = tagString;

    if (tmpTagString.empty())
    {
        
        if (LDD_LOGDOGSERIALWRITE_TRIGGER_TYPE_MAP.count(triggerType) != 0)
        {
            tmpTagString = LDD_LOGDOGSERIALWRITE_TRIGGER_TYPE_MAP.at(triggerType);
        }
    }

    result = "Trigger Kind[" + tmpTagString + "]";
    return result;
}

std::string LogdogSerialLogWrite::getSamFunctionStr()
{
    std::string result = "";

    
    bool isSamFunction = SamFunctionController::getInstance().isSamFunction();

    std::string tmpSamStateString = isSamFunction ? "Enabled" : "Disabled";

    result = ", SAM[" + tmpSamStateString + "]";
    return result;
}

void LogdogSerialLogWrite::outputSamTypeNotification(const std::string stdString, const bool enabled)
{
    std::string output;

    if (enabled)
    {
        output = "Received notification of activation of SAM Type[" + stdString + "].";
    }
    else
    {
        output = "Received notification of non-activation of SAM Type.";
    }

    
    LDD_INFO_SERIAL_LOG("%s", output.c_str());
}

void LogdogSerialLogWrite::outputSamFunctionChange(const std::vector<int> samFunction)
{
    std::string output;

    output = "SAM function change [";

    int samFunctionNum = static_cast<int>(samFunction.size());

    if (samFunctionNum == 0)
    {
        output += "NONE";
    }
    else
    {
        for (int index = 0 ; index < samFunctionNum ; index++)
        {
            std::string tmpSamFunctionString = getResultSamFunctionStr(samFunction[index]);
            if (index != 0)
            {
                output += ", ";
            }
            output += tmpSamFunctionString;
        }
    }
    output += "].";

    
    LDD_INFO_SERIAL_LOG("%s", output.c_str());
}

std::string LogdogSerialLogWrite::getResultSamFunctionStr(const int samFunction)
{
    std::string result = "";

    
    if (LDD_LOGDOGSERIALWRITE_SAM_FUNCTION_MAP.count(samFunction) != 0)
    {
        result = LDD_LOGDOGSERIALWRITE_SAM_FUNCTION_MAP.at(samFunction);
    }
    return result;
}

std::string LogdogSerialLogWrite::getEOLResetFlagStr()
{
    std::string result = "";

    
    int eolResetFlag = VehicleConfigClient::getInstance().getEOLResetFlagStatus();

    std::string tmpEolResetFlagString;
    if (eolResetFlag == LDD_VC_EOL_RESET_UNKNOWN)
    {
        tmpEolResetFlagString = "Unknown";
    }
    else if (eolResetFlag == LDD_VC_EOL_RESET_NOT_EXECUTED)
    {
        tmpEolResetFlagString = "NOT Executed";
    }
    else
    {
        tmpEolResetFlagString = "Executed";
    }

    result = ", EOL reset[" + tmpEolResetFlagString + "]";
    return result;
}

void LogdogSerialLogWrite::outputResouceLoggerNotification(const std::string stdString)
{
    std::string output;

    output = "SurfaceFlinger has " + stdString + " files open.";

    LDD_INFO_SERIAL_LOG("%s", output.c_str());
}

}
}
}
