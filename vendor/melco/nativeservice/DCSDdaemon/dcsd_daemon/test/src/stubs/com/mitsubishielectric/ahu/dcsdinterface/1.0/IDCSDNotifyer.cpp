#include "IDCSDNotifyer.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsdinterface {
namespace V1_0 {

android::sp<IDCSDNotifyer> IDCSDNotifyer::notifier_ = new IDCSDNotifyer();

void IDCSDNotifyer::reinit() { IDCSDNotifyer::notifier_ = new IDCSDNotifyer(); }

void IDCSDNotifyer::registerListener(const android::sp<IDCSDCallback>& callback)
{
    std::lock_guard<std::mutex> lock(notifier_->registerListenerLock_);
    notifier_->listeners_.push_back(callback);
}

void IDCSDNotifyer::unregisterListener(const android::sp<IDCSDCallback>& callback)
{
    std::lock_guard<std::mutex> lock(notifier_->registerListenerLock_);
    notifier_->listeners_.remove(callback);
}

void IDCSDNotifyer::notifyDcsdType(uint8_t dcsdType)
{
    std::lock_guard<std::mutex> lock(notifier_->registerListenerLock_);
    for (android::sp<IDCSDCallback> p : notifier_->listeners_) {
        try {
            p->notifyDcsdType(dcsdType);
        }
        catch (std::exception&) {
            notifier_->listeners_.remove(p);
        }
    }
}

void IDCSDNotifyer::notifyLinkStatus(bool status)
{
    std::lock_guard<std::mutex> lock(notifier_->registerListenerLock_);
    for (android::sp<IDCSDCallback> p : notifier_->listeners_) {
        try {
            p->notifyLinkStatus(status);
        }
        catch (std::exception&) {
            notifier_->listeners_.remove(p);
        }
    }
}

void IDCSDNotifyer::notify(uint8_t a, uint8_t b, uint8_t c, uint8_t d)
{
    std::lock_guard<std::mutex> lock(notifier_->registerListenerLock_);
    for (android::sp<IDCSDCallback> p : notifier_->listeners_) {
        try {
            p->notifyKnobControl(a, b, c, d);
        }
        catch (std::exception&) {
            notifier_->listeners_.remove(p);
        }
    }
}

}  // namespace V1_0
}  // namespace dcsdinterface
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
