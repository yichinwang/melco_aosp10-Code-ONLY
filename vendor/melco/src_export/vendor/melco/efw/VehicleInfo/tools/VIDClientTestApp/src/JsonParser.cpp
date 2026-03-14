/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "JsonParser.h"

#include <fstream>
#include <iostream>
#include <memory>
#include <sstream>
#include <stdio.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace vidclienttestapp {

JsonParser::JsonParser(const UserCmdProcessorHolder& inUserCmdProcessorHolder)
    : mUserCmdProcessorHolder(inUserCmdProcessorHolder)
{
}

void JsonParser::ProcessJson(const std::vector<std::string>& inJsonFiles) const
{
    if (inJsonFiles.size() <= 1) {
        printf("JSON file name is not specified\n");
        return;
    }

    // Open and process each JSON file
    for (size_t i = 1; i < inJsonFiles.size(); i++) {
        const std::string filename = inJsonFiles[i];
        Json::Value commandData;
        if (!loadDataFromFile(filename, commandData)) {
            continue;
        }
        launchCmdProcessor(commandData);
    }
}

bool JsonParser::loadDataFromFile(const std::string& inFileName, Json::Value& outCommandData) const
{
    std::string fullfilepath = "/vendor/etc/" + inFileName;
    std::ifstream src(fullfilepath, std::ifstream::binary);

    if (!src.is_open()) {
        printf("Cannot open file. Wrong file path or name: %s\n", fullfilepath.c_str());
        return false;
    }
    // load content from JSON file
    src >> outCommandData;
    src.close();
    return true;
}

void JsonParser::launchCmdProcessor(Json::Value& commandData) const
{
    const std::string cmdLabel = "cmd";
    int commandsTotal = static_cast<int>(commandData.size());
    // load data of each command and launch corresponding Processor
    for (int j = 0; j < commandsTotal; j++) {
        if (!commandData[j].isMember(cmdLabel)) {
            printf("JsonParser: no command in this item\n");
            continue;
        }
        std::vector<std::string> strCommandData = loadCmdData(commandData[j][cmdLabel]);
        // print command data before launching Command Processor
        printCmdDataToCmdLine(strCommandData);
        // launch Command Processor
        std::shared_ptr<IUserCmdProcessor> cmdProc =
            mUserCmdProcessorHolder.getUserCmdProcessor(strCommandData[0]);
        cmdProc->RunCmd(strCommandData);
    }
}

std::vector<std::string> JsonParser::loadCmdData(Json::Value& commandData) const
{
    std::vector<std::string> strCommandData;
    int paramsInCmdTotal = static_cast<int>(commandData.size());
    for (int k = 0; k < paramsInCmdTotal; k++) {
        const std::string strVal = (commandData[k]).asString();
        strCommandData.push_back(strVal);
    }
    return strCommandData;
}

void JsonParser::printCmdDataToCmdLine(const std::vector<std::string>& strCommandData) const
{
    printf("ECHO: command and data:\n");
    for (auto val : strCommandData) {
        printf("%s ", val.c_str());
    }
    printf("\n");
}

}  // namespace vidclienttestapp
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
