/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DisplayResolutionHolder.h"

#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {

const std::map<ERadioDisplayType, Resolution> RESOLUTIONS{
    {ERadioDisplayType::TYPE_1, {1280, 768}},  {ERadioDisplayType::TYPE_2, {1024, 768}},
    {ERadioDisplayType::TYPE_3, {1920, 1200}}, {ERadioDisplayType::TYPE_4, {1200, 1920}},
    {ERadioDisplayType::TYPE_5, {1920, 720}},  {ERadioDisplayType::TYPE_6, {1920, 1200}},
    {ERadioDisplayType::TYPE_7, {1200, 1920}}, {ERadioDisplayType::TYPE_8, {1920, 720}}};

}  // namespace

bool DisplayResolutionHolder::findResolution(ERadioDisplayType radioDisplayType,
                                             Resolution& resolution)
{
    bool result{false};

    auto findIter = RESOLUTIONS.find(radioDisplayType);
    if (findIter != std::end(RESOLUTIONS)) {
        resolution = findIter->second;
        result = true;
    }
    else {
        MLOGW(LogFuncId::NRVC,
              LogId::DisplayResolutionHolder_findResolution_invalidRadioDisplayType,
              static_cast<uint8_t>(radioDisplayType));
    }

    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
