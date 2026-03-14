#include "DCSDNotifyer.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsdinterface {
namespace V1_0 {
namespace implementation {

// Methods from IDCSDNotifyer follow.
Return<bool> DCSDNotifyer::registerListener(const sp<IDCSDCallback>& callback)
{
    impl_->registerListener(callback);
    return bool{};
}

Return<bool> DCSDNotifyer::unregisterListener(const sp<IDCSDCallback>& callback)
{
    impl_->unregisterListener(callback);
    return bool{};
}

Return<void> DCSDNotifyer::notify(uint8_t volumeValue_,
                                  uint8_t volumeDirection_,
                                  uint8_t tuneValue_,
                                  uint8_t tuneDirection_)
{
    impl_->notify(volumeValue_, volumeDirection_, tuneValue_, tuneDirection_);
    return Void();
}

Return<void> DCSDNotifyer::notifyLinkStatus(bool linkStatus)
{
    impl_->notifyLinkStatus(linkStatus);
    return Void();
}

Return<void> DCSDNotifyer::notifyDcsdType(uint8_t dcsdType)
{
    impl_->notifyDcsdType(dcsdType);
    return Void();
}

Return<bool> DCSDNotifyer::getLinkStatus() { return impl_->getLinkStatus(); }

Return<uint8_t> DCSDNotifyer::getDcsdType() { return impl_->getDcsdType(); }

IDCSDNotifyer* DCSDNotifyer::notifyer_ = new DCSDNotifyer(std::make_unique<DCSDNotifyerImpl>());

IDCSDNotifyer* DCSDNotifyer::getInstance() { return notifyer_; }

DCSDNotifyer::DCSDNotifyer(std::unique_ptr<DCSDNotifyerImpl> impl) { impl_ = std::move(impl); }

}  // namespace implementation
}  // namespace V1_0
}  // namespace dcsdinterface
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
