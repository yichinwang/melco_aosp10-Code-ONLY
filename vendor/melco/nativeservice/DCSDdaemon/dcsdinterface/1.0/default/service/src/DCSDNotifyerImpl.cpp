#include "DCSDNotifyerImpl.h"
#include "DCSDNotifyerlog.h"

using com::mitsubishielectric::ahu::dcsdinterface::DCSDNotifyerImpl;

void DCSDNotifyerImpl::registerListener(const sp<IDCSDCallback>& callback)
{
    std::lock_guard<std::mutex> lock(registerListenerLock_);
    listeners_.push_back(callback);
    LOGI("registerListener %p", &(*callback));
}

void DCSDNotifyerImpl::unregisterListener(const sp<IDCSDCallback>& callback)
{
    std::lock_guard<std::mutex> lock(registerListenerLock_);
    listeners_.remove(callback);
    LOGI("unregisterListener %p", &(*callback));
}

void DCSDNotifyerImpl::notify(uint8_t volumeValue_,
                              uint8_t volumeDirection_,
                              uint8_t tuneValue_,
                              uint8_t tuneDirection_)
{
    std::lock_guard<std::mutex> lock(registerListenerLock_);
    for (sp<IDCSDCallback> p : listeners_) {
        LOGI("notify %p", &(*p));
        try {
            p->notifyKnobControl(volumeValue_, volumeDirection_, tuneValue_, tuneDirection_);
        }
        catch (std::exception& ex) {
            LOGE("notify ex %s", ex.what());
            listeners_.remove(p);
        }
    }
}

void DCSDNotifyerImpl::notifyLinkStatus(bool status)
{
    std::lock_guard<std::mutex> lock(registerListenerLock_);
    linkStatus_ = status;
    for (sp<IDCSDCallback> p : listeners_) {
        LOGI("notifyLinkStatus %p", &(*p));
        try {
            p->notifyLinkStatus(status);
        }
        catch (std::exception& ex) {
            LOGE("notifyLinkStatus ex %s", ex.what());
            listeners_.remove(p);
        }
    }
}

void DCSDNotifyerImpl::notifyDcsdType(uint8_t dcsdType)
{
    std::lock_guard<std::mutex> lock(registerListenerLock_);
    dcsdType_ = dcsdType;
    for (sp<IDCSDCallback> p : listeners_) {
        LOGI("notifyDcsdType %p", &(*p));
        try {
            p->notifyDcsdType(dcsdType);
        }
        catch (std::exception& ex) {
            LOGE("notifyDcsdType ex %s", ex.what());
            listeners_.remove(p);
        }
    }
}

bool DCSDNotifyerImpl::getLinkStatus() { return linkStatus_; }

uint8_t DCSDNotifyerImpl::getDcsdType() { return dcsdType_; }

void DCSDNotifyerImpl::serviceDied(uint64_t /* cookie */, const wp<IBase>& /* who */)
{
    LOGI("serviceDied ");
    std::lock_guard<std::mutex> lock(registerListenerLock_);
    for (sp<IDCSDCallback> p : listeners_) {
        listeners_.remove(p);
        p = nullptr;
    }
}
