/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CanFrameConfigParser.h"
#include "VehicleInfoDaemonLog.h"

#include <functional>
#include <iostream>
#include <json/json.h>

const bool collectComments = true;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

static bool parseJson(const std::string& raw_config, std::function<void(Json::Value)> f)
{
    Json::Value root;
    Json::Reader reader;
    bool isSuccesful = reader.parse(raw_config, root, collectComments);
    if (isSuccesful) {
        Json::Value frames = root["frames"];
        if (!frames.empty()) {
            f(frames);
        }
        else {
            isSuccesful = false;
            MLOGE(LogFuncId::VID_ERROR, LogId::CanFrameConfigParser_parseJson_frames_not_found);
            MLOGE(LogFuncId::VID, LogId::CanFrameConfigParser_parseJson_frames_not_found);
        }
    }
    else {
        MLOGE(LogFuncId::VID_ERROR, LogId::CanFrameConfigParser_parseJson_parsing_failed,
              reader.getFormattedErrorMessages());

        MLOGE(LogFuncId::VID, LogId::CanFrameConfigParser_parseJson_parsing_failed,
              reader.getFormattedErrorMessages());
    }
    return isSuccesful;
}

std::list<CanSignalConfig> CanFrameConfigParser::parseCanSignalConfig(const std::string& rawConfig)
{
    std::list<CanSignalConfig> canSignalConfigList;
    constexpr int defaultOffset{0};
    constexpr double defaultFactor{0.0};

    const bool isSuccessful = parseJson(rawConfig, [&](Json::Value frames) {
        for (const auto& frame : frames) {
            const int frameId = frame.get("frame_id", Json::Value(INT32_MIN)).asInt();
            const std::string frameName = frame.get("name", Json::Value("")).asString();
            const std::string channelName =
                frame.get("can_channel_name", Json::Value("")).asString();
            const Json::Value signals = frame.get("signals", Json::Value(""));
            for (const auto& signal : signals) {
                const std::string name = signal.get("name", Json::Value("")).asString();
                const int signalId = signal.get("signal_id", Json::Value(INT32_MIN)).asInt();
                const int sizeBits = signal.get("size_bits", Json::Value(INT32_MIN)).asInt();
                const int offset = signal.get("offset", Json::Value(defaultOffset)).asInt();
                // we use double here because Json seems to be able to return only double data
                const float factor = signal.get("factor", Json::Value(defaultFactor)).asFloat();
                const double min = signal.get("min", Json::Value(INT32_MIN)).asDouble();
                const double max = signal.get("max", Json::Value(INT32_MAX)).asDouble();
                canSignalConfigList.emplace_back(name, signalId, sizeBits, frameId, offset, factor,
                                                 min, max, channelName, frameName);
            }
        }
    });

    if (!isSuccessful) {
        canSignalConfigList.clear();
    }

    return canSignalConfigList;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
