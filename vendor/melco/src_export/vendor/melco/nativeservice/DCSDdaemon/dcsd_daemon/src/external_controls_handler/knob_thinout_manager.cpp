/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "knob_thinout_manager.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsd_daemon {

KnobThinoutManager::KnobThinoutManager(IDcsdParser& dcsdParser,
                                       IDcsdKnobThinout& tuneThinout,
                                       IDcsdKnobThinout& volumeThinout)
    : dcsdParser_{dcsdParser}
    , tuneThinout_{tuneThinout}
    , volumeThinout_{volumeThinout}
{
}

void KnobThinoutManager::notify(const DcsdEvent& event)
{
    if (event.id == KNOB_CTRL_ID) {
        auto msg = std::static_pointer_cast<DcsdKnobControl>(dcsdParser_.parse(event));
        if (msg != nullptr) {
            tuneThinout_.queueKnobData(msg->getTuneValue(), msg->getTuneDirection());
            volumeThinout_.queueKnobData(msg->getVolumeValue(), msg->getVolumeKnobDirection());
        }
        else {
            LOGE(" msg=null");
        }
    }
}

void KnobThinoutManager::registerTuneKnobThinoutListener(
    std::shared_ptr<IDcsdKnobListener> tuneThinoutListener)
{
    tuneThinout_.registerListener(tuneThinoutListener);
}

void KnobThinoutManager::registerVolumeKnobThinoutListener(
    std::shared_ptr<IDcsdKnobListener> volumeThinoutListener)
{
    volumeThinout_.registerListener(volumeThinoutListener);
}

}  // namespace dcsd_daemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
