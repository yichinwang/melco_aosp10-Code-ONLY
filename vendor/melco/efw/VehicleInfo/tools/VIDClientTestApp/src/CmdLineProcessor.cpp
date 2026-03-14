/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CmdLineProcessor.h"
#include "IUserCmdProcessor.h"
#include "JsonParser.h"
#include "UserCmdProcessorHolder.h"

#include <iostream>
#include <memory>
#include <sstream>
#include <stdio.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace vidclienttestapp {

CmdLineProcessor::CmdLineProcessor(const UserCmdProcessorHolder& inUserCmdProcessorHolder,
                                   JsonParser& inJsonParser)
    : mUserCmdProcessorHolder(inUserCmdProcessorHolder)
    , mJsonParser(inJsonParser)
{
}

void CmdLineProcessor::StartCmdLineProcessor()
{
    while (true) {
        printf("Enter the command.\n");
        std::string command;
        std::getline(std::cin, command);

        if (command.size() > 0) {
            // Exit from application
            if (!command.compare("exit")) {
                printf("%s: Exiting...\n", __func__);
                break;
            }

            // Separate input data to single elements
            std::vector<std::string> cmdFields = separateInputData(command);

            // Check whether there is JSON command
            if (!cmdFields[0].compare("jsoncmd")) {
                mJsonParser.ProcessJson(cmdFields);
                continue;
            }

            // Look for appropriate processor
            std::shared_ptr<IUserCmdProcessor> cmdProc =
                mUserCmdProcessorHolder.getUserCmdProcessor(cmdFields[0]);
            if (cmdProc != nullptr) {
                cmdProc->RunCmd(cmdFields);
            }
            else {
                printf("CmdLineProcessor: the command %s is not found. Try again.\n",
                       cmdFields[0].c_str());
            }
        }
    }
}

std::vector<std::string> CmdLineProcessor::RequestAdditionalData(const std::string& inParam)
{
    printf("%s\n", inParam.c_str());
    std::string data;
    std::getline(std::cin, data);

    // Separate input data to single elements
    std::vector<std::string> dataFields;
    if (data.size() > 0) {
        std::istringstream dataStream(data);
        for (std::string strVal; std::getline(dataStream, strVal, ' ');) {
            dataFields.push_back(strVal);
        }
    }

    return dataFields;
}

std::vector<std::string> CmdLineProcessor::separateInputData(const std::string& inCommand)
{
    std::vector<std::string> cmdFields;
    std::istringstream cmdStream(inCommand);
    for (std::string strVal; std::getline(cmdStream, strVal, ' ');) {
        cmdFields.push_back(strVal);
    }
    return cmdFields;
}

}  // namespace vidclienttestapp
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
