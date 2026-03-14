/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "QCarCamEventMonitor.h"
#include "Log/VehicleCameraDaemonLog.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

QCarCamEventMonitor::~QCarCamEventMonitor() {}

QCarCamEventMonitor& QCarCamEventMonitor::getInstance()
{
    static QCarCamEventMonitor instance{};
    return instance;
}

void QCarCamEventMonitor::addEventListener(const std::shared_ptr<IQCarCamWrapper> qCarCamWrapper,
                                           IQCarCamEventListener& qCarCamEventListener)
{
    if (qCarCamWrapper) {
        std::lock_guard<std::mutex> lock(mSubscriptionGuard);

        bool present{false};
        auto itpair = mListeners.equal_range(qCarCamWrapper);
        for (auto it = itpair.first; !present && it != itpair.second; ++it) {
            if (&it->second == &qCarCamEventListener) {
                present = true;
                MLOGD(LogFuncId::NRVC,
                      LogId::QCarCamEventMonitor_addEventListener_already_present_qcarcam_listener,
                      reinterpret_cast<uint64_t>(qCarCamWrapper.get()),
                      reinterpret_cast<uint64_t>(&qCarCamEventListener));
            }
        }
        if (!present) {
            mListeners.insert({qCarCamWrapper, qCarCamEventListener});
            MLOGD(LogFuncId::NRVC,
                  LogId::QCarCamEventMonitor_addEventListener_insert_qcarcam_listener,
                  reinterpret_cast<uint64_t>(qCarCamWrapper.get()),
                  reinterpret_cast<uint64_t>(&qCarCamEventListener));
        }
    }
    else {
        MLOGD(LogFuncId::NRVC,
              LogId::QCarCamEventMonitor_addEventListener_invalid_parameters_qcarcam_eventListener,
              reinterpret_cast<uint64_t>(qCarCamWrapper.get()),
              reinterpret_cast<uint64_t>(&qCarCamEventListener));
    }
}

void QCarCamEventMonitor::removeEventListener(const std::shared_ptr<IQCarCamWrapper> qCarCamWrapper,
                                              IQCarCamEventListener& qCarCamEventListener)
{
    if (qCarCamWrapper) {
        std::lock_guard<std::mutex> lock(mSubscriptionGuard);
        auto itpair = mListeners.equal_range(qCarCamWrapper);

        auto it = itpair.first;
        while (it != itpair.second) {
            if (&it->second == &qCarCamEventListener) {
                MLOGD(LogFuncId::NRVC,
                      LogId::QCarCamEventMonitor_removeEventListener_qcarcam_listener,
                      reinterpret_cast<uint64_t>(qCarCamWrapper.get()),
                      reinterpret_cast<uint64_t>(&qCarCamEventListener));
                it = mListeners.erase(it);
            }
            else {
                ++it;
            }
        }
    }
    else {
        MLOGD(
            LogFuncId::NRVC,
            LogId::QCarCamEventMonitor_removeEventListener_invalid_parameters_qcarcam_eventListener,
            reinterpret_cast<uint64_t>(qCarCamWrapper.get()),
            reinterpret_cast<uint64_t>(&qCarCamEventListener));
    }
}

void QCarCamEventMonitor::subscribe(const std::weak_ptr<IQCarCamWrapper> QCarCamWrapper)
{
    MLOGD(LogFuncId::NRVC, LogId::QCarCamEventMonitor_subscribe);

    auto qCarCamWrapper = QCarCamWrapper.lock();
    if (qCarCamWrapper) {
        qcarcam_param_value_t callbackParam, maskParam;
        callbackParam.ptr_value = reinterpret_cast<void*>(onQCarCamEvent);
        maskParam.uint_value =
            QCARCAM_EVENT_FRAME_READY | QCARCAM_EVENT_INPUT_SIGNAL | QCARCAM_EVENT_ERROR;

        auto ret = qCarCamWrapper->setParam(QCARCAM_PARAM_EVENT_CB, callbackParam);
        if (ret == QCARCAM_RET_OK) {
            ret = qCarCamWrapper->setParam(QCARCAM_PARAM_EVENT_MASK, maskParam);
            if (ret == QCARCAM_RET_OK) {
                MLOGD(LogFuncId::NRVC,
                      LogId::QCarCamEventMonitor_subscribe_InputSignalMonitoringStarted);
            }
            else {
                MLOGW(LogFuncId::NRVC, LogId::QCarCamEventMonitor_subscribe_SetCallbackMaskFailed,
                      static_cast<uint32_t>(ret));
                unsubscribe(qCarCamWrapper);
            }
        }
        else {
            MLOGW(LogFuncId::NRVC, LogId::QCarCamEventMonitor_subscribe_SubscribeFailed,
                  static_cast<uint32_t>(ret));
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::QCarCamEventMonitor_subscribe_NotInitialized);
    }
}

void QCarCamEventMonitor::unsubscribe(const std::weak_ptr<IQCarCamWrapper> QCarCamWrapper)
{
    MLOGD(LogFuncId::NRVC, LogId::QCarCamEventMonitor_unsubscribe);

    auto qCarCamWrapper = QCarCamWrapper.lock();
    if (qCarCamWrapper) {
        qcarcam_param_value_t callbackParam;
        callbackParam.ptr_value = nullptr;
        auto ret = qCarCamWrapper->setParam(QCARCAM_PARAM_EVENT_CB, callbackParam);
        if (ret != QCARCAM_RET_OK) {
            MLOGW(LogFuncId::NRVC, LogId::QCarCamEventMonitor_unsubscribe_UnsubscribeFailed,
                  static_cast<uint32_t>(ret));
        }

        qcarcam_param_value_t maskParam;
        maskParam.uint_value = 0;
        ret = qCarCamWrapper->setParam(QCARCAM_PARAM_EVENT_MASK, maskParam);
        if (ret != QCARCAM_RET_OK) {
            MLOGW(LogFuncId::NRVC, LogId::QCarCamEventMonitor_unsubscribe_ResettingMaskFailed);
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::QCarCamEventMonitor_unsubscribe_NotInitialized);
    }
}

void QCarCamEventMonitor::processEvent(qcarcam_hndl_t handle,
                                       qcarcam_event_t eventId,
                                       qcarcam_event_payload_t* payload)
{
    std::unique_lock<std::mutex> lock(mSubscriptionGuard);

    for (auto& pair : mListeners) {
        auto qCarCamWrapper = pair.first.lock();
        if (qCarCamWrapper && qCarCamWrapper->isEqual(handle)) {
            if (payload) {
                pair.second.onQCarCamEvent(eventId, payload->uint_payload);
            }
        }
    }
}

void QCarCamEventMonitor::onQCarCamEvent(qcarcam_hndl_t handle,
                                         qcarcam_event_t eventId,
                                         qcarcam_event_payload_t* payload)
{
    QCarCamEventMonitor::getInstance().processEvent(handle, eventId, payload);
}
