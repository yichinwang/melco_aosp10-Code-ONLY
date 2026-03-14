#include "DCSDCallback.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsdinterface {
namespace V1_0 {
namespace implementation {

// Methods from IDCSDCallback follow.
Return<void> DCSDCallback::notifyKnobControl(uint8_t volumeValue_,
                                             uint8_t volumeDirection_,
                                             uint8_t tuneValue_,
                                             uint8_t tuneDirection_)
{
    return Void();
}

Return<void> DCSDCallback::notifyLinkStatus(bool linkStatus) { return Void(); }

}  // namespace implementation
}  // namespace V1_0
}  // namespace dcsdinterface
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
