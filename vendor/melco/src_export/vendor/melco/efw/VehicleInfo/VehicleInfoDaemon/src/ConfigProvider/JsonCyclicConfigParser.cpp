/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "JsonCyclicConfigParser.h"
#include "CyclicConfigDefaults.h"
#include "VehicleInfoDaemonLog.h"

#include <json/json.h>

#include <cstdint>

constexpr int BITS_IN_BYTE = 8;
constexpr float DEFAULT_VALUE_FACTOR = 1.0;
constexpr int DEFAULT_VALUE_OFFSET = 0;
constexpr int BYTE_ORDER_IS_NOT_SET = INT32_MAX;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

static ByteOrder getByteOrderFromInt(const int rawByteOrder)
{
    ByteOrder result{ByteOrder::Unknown};

    if (rawByteOrder == BYTE_ORDER_IS_NOT_SET) {
        result = ByteOrder::BigEndian;  // Default
    }
    else if (rawByteOrder == static_cast<int>(ByteOrder::BigEndian)) {
        result = ByteOrder::BigEndian;
    }
    else if (rawByteOrder == static_cast<int>(ByteOrder::LittleEndian)) {
        result = ByteOrder::LittleEndian;
    }

    return result;
}

static void parseSignals(Json::Value& signals,
                         std::list<FrameParamConfig>& outList,
                         int frameOffset)
{
    for (auto& signal : signals) {
        std::string name = signal.get("name", Json::Value("")).asString();
        int size = signal.get("size", Json::Value(INT32_MIN)).asInt();
        int start = signal.get("start", Json::Value(INT32_MIN)).asInt() + BITS_IN_BYTE;
        float factor = signal.get("factor", Json::Value(DEFAULT_VALUE_FACTOR)).asFloat();
        float offset = signal.get("offset", Json::Value(DEFAULT_VALUE_OFFSET)).asFloat();
        int byteOrderRaw = signal.get("byte_order", Json::Value(BYTE_ORDER_IS_NOT_SET)).asInt();

        ByteOrder byteOrder = getByteOrderFromInt(byteOrderRaw);
        if (byteOrder == ByteOrder::Unknown) {
            MLOGW(LogFuncId::VID,
                  LogId::JsonCyclicConfigParser_parseSignals_unknown_byte_order_for_signal,
                  byteOrderRaw, name);
        }

        outList.emplace_back(name, size, frameOffset + start, factor, offset, byteOrder);
    }
}

static void parseFrame(Json::Value& frame, std::list<CyclicDataFrame>& outList)
{
    std::list<FrameParamConfig> signalList;
    std::string name = frame.get("name", Json::Value("")).asString();
    std::string channelName = frame.get("can_channel_name", Json::Value("")).asString();
    int frameSize = frame.get("frame_size", Json::Value(INT32_MIN)).asInt();
    int frameOffset = frame.get("offset", 0).asInt();
    Json::Value signals = frame["signals"];
    parseSignals(signals, signalList, frameOffset * BITS_IN_BYTE);
    outList.emplace_back(name, signalList, frameSize, frameOffset, channelName);
}

std::shared_ptr<CyclicDataConfig> JsonCyclicConfigParser::parse(const std::string& fileContent)
{
    std::shared_ptr<CyclicDataConfig> config;
    std::list<CyclicDataFrame> frameList;
    Json::Value root;
    Json::Reader reader;
    bool collectComments = true;
    bool isSuccessful = reader.parse(fileContent, root, collectComments);
    if (isSuccessful) {
        Json::Value frames = root["frames"];

        if (!frames.empty()) {
            const auto defaultCyclicDataSize{CyclicConfigDefaults::getCyclicDataSize()};
            int cyclicDataSize{
                root.get("CyclicDataSize", Json::Value(defaultCyclicDataSize)).asInt()};

            const auto defaultCyclicPeriod{CyclicConfigDefaults::getCyclicPeriod()};
            int cyclicPeriod{
                root.get("CyclicDataPeriod", Json::Value(defaultCyclicPeriod)).asInt()};

            const auto defaultLogEnabled{CyclicConfigDefaults::getLogEnabled()};
            bool cyclicLogEnabled{
                root.get("CyclicLogEnabled", Json::Value(defaultLogEnabled)).asBool()};

            for (auto& frame : frames) {
                parseFrame(frame, frameList);
            }
            config = std::make_shared<CyclicDataConfig>(cyclicDataSize, frameList, cyclicPeriod,
                                                        cyclicLogEnabled);
        }
        else {
            MLOGE(LogFuncId::VID_ERROR, JsonCyclicConfigParser_parse_frames_not_found);
            MLOGE(LogFuncId::VID, JsonCyclicConfigParser_parse_frames_not_found);
        }
    }
    else {
        MLOGE(LogFuncId::VID_ERROR, JsonCyclicConfigParser_parse_parsing_failed,
              reader.getFormattedErrorMessages());

        MLOGE(LogFuncId::VID, JsonCyclicConfigParser_parse_parsing_failed,
              reader.getFormattedErrorMessages());
    }
    return config;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
