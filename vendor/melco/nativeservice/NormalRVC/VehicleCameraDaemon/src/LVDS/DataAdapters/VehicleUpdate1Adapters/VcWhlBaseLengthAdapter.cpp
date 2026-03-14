/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LVDS/DataAdapters/VehicleUpdate1Adapters/VcWhlBaseLengthAdapter.h"

#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

VcWhlBaseLengthAdapter::VcWhlBaseLengthAdapter(IConfigProvider<EWhlBaseLength>& provider)
    : mWhlBaseLength{readVcWhlBaseLength(provider)}
{
}

VcWhlBaseLengthAdapter::VcWhlBaseLengthAdapter(IConfigProvider<Wheelbase>& provider)
    : mWhlBaseLength{readVcWhlBaseLength(provider)}
{
}

EWhlBaseLength VcWhlBaseLengthAdapter::getVcWhlBaseLength() const { return mWhlBaseLength; }

EWhlBaseLength VcWhlBaseLengthAdapter::readVcWhlBaseLength(
    IConfigProvider<EWhlBaseLength>& provider)
{
    auto whlBaseLength = provider.receiveParameter();
    if (whlBaseLength == EWhlBaseLength::UNDEFINED) {
        whlBaseLength = EWhlBaseLength::NotUsed;
    }

    MLOGD(LogFuncId::NRVC, LogId::VcWhlBaseLengthAdapter_readVcWhlBaseLength_resultValue,
          static_cast<uint8_t>(whlBaseLength));

    return whlBaseLength;
}

EWhlBaseLength VcWhlBaseLengthAdapter::readVcWhlBaseLength(IConfigProvider<Wheelbase>& provider)
{
    EWhlBaseLength result{EWhlBaseLength::NotUsed};
    Wheelbase wheelbaseData = provider.receiveParameter();
    if (wheelbaseData == Wheelbase::INVALID) {
        result = EWhlBaseLength::NotUsed;
    }
    else if (wheelbaseData == Wheelbase::TYPE_1) {
        result = EWhlBaseLength::Length1;
    }
    else if (wheelbaseData == Wheelbase::TYPE_2) {
        result = EWhlBaseLength::Length2;
    }
    else if (wheelbaseData == Wheelbase::TYPE_3) {
        result = EWhlBaseLength::Length3;
    }
    else if (wheelbaseData == Wheelbase::TYPE_4) {
        result = EWhlBaseLength::Length4;
    }
    else if (wheelbaseData == Wheelbase::TYPE_5) {
        result = EWhlBaseLength::Length5;
    }
    else if (wheelbaseData == Wheelbase::TYPE_6) {
        result = EWhlBaseLength::Length6;
    }
    else if (wheelbaseData == Wheelbase::TYPE_7) {
        result = EWhlBaseLength::Length7;
    }
    else if (wheelbaseData == Wheelbase::TYPE_8) {
        result = EWhlBaseLength::Length8;
    }
    else if (wheelbaseData == Wheelbase::TYPE_9) {
        result = EWhlBaseLength::Length9;
    }
    else if (wheelbaseData == Wheelbase::TYPE_10) {
        result = EWhlBaseLength::Length10;
    }
    else if (wheelbaseData == Wheelbase::TYPE_11) {
        result = EWhlBaseLength::Length11;
    }
    else if (wheelbaseData == Wheelbase::TYPE_12) {
        result = EWhlBaseLength::Length12;
    }
    else if (wheelbaseData == Wheelbase::TYPE_13) {
        result = EWhlBaseLength::Length13;
    }
    else if (wheelbaseData == Wheelbase::TYPE_14) {
        result = EWhlBaseLength::Length14;
    }
    else if (wheelbaseData == Wheelbase::TYPE_15) {
        result = EWhlBaseLength::Length15;
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::VcWhlBaseLengthAdapter_readVcWhlBaseLength_unknownValue,
              static_cast<uint8_t>(wheelbaseData));
    }
    MLOGD(LogFuncId::NRVC, LogId::VcWhlBaseLengthAdapter_readVcWhlBaseLength_resultValue,
          static_cast<uint8_t>(result));
    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
