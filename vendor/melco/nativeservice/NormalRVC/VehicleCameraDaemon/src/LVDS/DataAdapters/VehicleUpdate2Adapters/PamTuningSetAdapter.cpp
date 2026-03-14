/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "PamTuningSetAdapter.h"

#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

PamTuningSetAdapter::PamTuningSetAdapter(IConfigProvider<EPamTuningSet>& pamTuningSetProvider)
    : mPamTuningSet{readPamTuningSet(pamTuningSetProvider)}
{
}

EPamTuningSet PamTuningSetAdapter::getPamTuningSet() const { return mPamTuningSet; }

EPamTuningSet PamTuningSetAdapter::readPamTuningSet(IConfigProvider<EPamTuningSet>& provider)
{
    EPamTuningSet result{EPamTuningSet::UNDEFINED};

    EPamTuningSet pamTuningSet = provider.receiveParameter();
    if (pamTuningSet == EPamTuningSet::UNDEFINED) {
        result = EPamTuningSet::BASE;
    }
    else {
        result = pamTuningSet;
    }

    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
