/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CommandLineParser.h"
#include "Config.h"
#include "LogConstants.h"

#include <android-base/strings.h>
#include <vector>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

uint16_t convertToInt(std::string line)
{
    uint16_t result{0};
    char* pEnd = nullptr;
    result = std::strtol(line.c_str(), &pEnd, 0);
    if (*pEnd) {
        EarlyLogW("convertToInt: Parsed data has invalid format");
        return 0;
    }
    return result;
}

std::vector<std::string> cmdLineToStrings(std::string& cmdline)
{
    std::vector<std::string> result;

    cmdline = android::base::Trim(cmdline);
    if (cmdline.size() > 0) {
        if (cmdline[cmdline.size() - 1] == ',') {
            cmdline = cmdline.erase(cmdline.size() - 1, 1);
        }
        std::vector<std::string> parcedLine = android::base::Split(cmdline, ",");

        if (parcedLine.size() == DEVINFO_SPLITTED_LINE_SIZE) {
            for (size_t i = 0; i < parcedLine.size(); i++) {
                result.push_back(parcedLine[i]);
            }
        }
        else {
            EarlyLogW("cmdLineToStrings: me-devinfo cmd line has invalid number of "
                      "values: [%d] != [%d]",
                      parcedLine.size(), DEVINFO_SPLITTED_LINE_SIZE);
        }
    }
    return result;
}

std::array<uint16_t, CONFIG_DATA_SIZE> CommandLineParser::parseCommandLine(std::string& cmdline)
{
    std::array<uint16_t, CONFIG_DATA_SIZE> result = {};
    auto configLine = cmdLineToStrings(cmdline);

    do {
        if (configLine.size() != DEVINFO_SPLITTED_LINE_SIZE)
            break;

        if (configLine[DEVINFO_CAMERA_TYPE_D0_POSITION] != DEVINFO_EMPTY_CAMERA_CONFIG) {
            result[CAMERA_TYPE_POS] = static_cast<uint16_t>(
                cameraTypeConverter(configLine[DEVINFO_CAMERA_TYPE_D0_POSITION]));
        }
        else {
            if (configLine[DEVINFO_CAMERA_TYPE_A0_POSITION] != DEVINFO_EMPTY_CAMERA_CONFIG) {
                result[CAMERA_TYPE_POS] = static_cast<uint16_t>(
                    cameraTypeConverter(configLine[DEVINFO_CAMERA_TYPE_A0_POSITION]));
            }
            else {
                result[CAMERA_TYPE_POS] = static_cast<uint16_t>(ECamType::NOCAM);
                break;
            }
        }

        result[RESOLUTION_WIDTH_DATA_POS] = convertToInt(configLine[DEVINFO_WIDTH_RES_POS]);
        result[RESOLUTION_HEIGHT_DATA_POS] = convertToInt(configLine[DEVINFO_HEIGHT_RES_POS]);

        if (result[CAMERA_TYPE_POS] == static_cast<uint16_t>(ECamType::ARVC)) {
            result[CLIPPING_TOP_DATA_POS] = convertToInt(configLine[DEVINFO_A0_CLIPPING_TOP_POS]);
            result[CLIPPING_BOTTOM_DATA_POS] =
                convertToInt(configLine[DEVINFO_A0_CLIPPING_BOTTOM_POS]);
            result[CLIPPING_LEFT_DATA_POS] = convertToInt(configLine[DEVINFO_A0_CLIPPING_LEFT_POS]);
            result[CLIPPING_RIGHT_DATA_POS] =
                convertToInt(configLine[DEVINFO_A0_CLIPPING_RIGHT_POS]);
        }
        else {
            result[CLIPPING_TOP_DATA_POS] = convertToInt(configLine[DEVINFO_D0_CLIPPING_TOP_POS]);
            result[CLIPPING_BOTTOM_DATA_POS] =
                convertToInt(configLine[DEVINFO_D0_CLIPPING_BOTTOM_POS]);
            result[CLIPPING_LEFT_DATA_POS] = convertToInt(configLine[DEVINFO_D0_CLIPPING_LEFT_POS]);
            result[CLIPPING_RIGHT_DATA_POS] =
                convertToInt(configLine[DEVINFO_D0_CLIPPING_RIGHT_POS]);
        }

        if (result[CAMERA_TYPE_POS] == static_cast<uint16_t>(ECamType::ARVC)) {
            result[DISPLAY_ADJ_TOP_DATA_POS] =
                convertToInt(configLine[DEVINFO_A0_DISPLAY_ADJ_TOP_POS]);
            result[DISPLAY_ADJ_BOTTOM_DATA_POS] =
                convertToInt(configLine[DEVINFO_A0_DISPLAY_ADJ_BOTTOM_POS]);
            result[DISPLAY_ADJ_LEFT_DATA_POS] =
                convertToInt(configLine[DEVINFO_A0_DISPLAY_ADJ_LEFT_POS]);
            result[DISPLAY_ADJ_RIGHT_DATA_POS] =
                convertToInt(configLine[DEVINFO_A0_DISPLAY_ADJ_RIGHT_POS]);
        }
        else {
            result[DISPLAY_ADJ_TOP_DATA_POS] =
                convertToInt(configLine[DEVINFO_D0_DISPLAY_ADJ_TOP_POS]);
            result[DISPLAY_ADJ_BOTTOM_DATA_POS] =
                convertToInt(configLine[DEVINFO_D0_DISPLAY_ADJ_BOTTOM_POS]);
            result[DISPLAY_ADJ_LEFT_DATA_POS] =
                convertToInt(configLine[DEVINFO_D0_DISPLAY_ADJ_LEFT_POS]);
            result[DISPLAY_ADJ_RIGHT_DATA_POS] =
                convertToInt(configLine[DEVINFO_D0_DISPLAY_ADJ_RIGHT_POS]);
        }

        result[FULLSCREEN] = convertToInt(configLine[DEVINFO_FULLSCREEN]);

    } while (false);

    return result;
}

ECamType CommandLineParser::cameraTypeConverter(std::string camString)
{
    ECamType cameraType{ECamType::NOCAM};

    if (camString == "arvc") {
        cameraType = ECamType::ARVC;
    }
    else if (camString == "drvc") {
        cameraType = ECamType::DRVC;
    }
    else if (camString == "svc") {
        cameraType = ECamType::SVC;
    }
    else if (camString == "ffc") {
        cameraType = ECamType::FFC;
    }

    return cameraType;
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
