/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SystemStatusNotifier.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

void SystemStatusNotifier::addCommunicationsTimeoutHandler(ICommunicationsTimeoutListener& handler)
{
    addListener<ICommunicationsTimeoutListener>(handler);
}

void SystemStatusNotifier::removeCommunicationsTimeoutHandler(
    ICommunicationsTimeoutListener& handler)
{
    removeListener<ICommunicationsTimeoutListener>(handler);
}

void SystemStatusNotifier::addStaticGridStsHandler(IStaticGridStsListener& handler)
{
    addListener<IStaticGridStsListener>(handler);
}

void SystemStatusNotifier::removeStaticGridStsHandler(IStaticGridStsListener& handler)
{
    removeListener<IStaticGridStsListener>(handler);
}

void SystemStatusNotifier::addDynamicGridStsHandler(IDynamicGridStsListener& handler)
{
    addListener<IDynamicGridStsListener>(handler);
}

void SystemStatusNotifier::removeDynamicGridStsHandler(IDynamicGridStsListener& handler)
{
    removeListener<IDynamicGridStsListener>(handler);
}

void SystemStatusNotifier::addExternalErrorStatusHandler(IErrorStatusListener& handler)
{
    addListener<IErrorStatusListener>(handler);
}

void SystemStatusNotifier::removeExternalErrorStatusHandler(IErrorStatusListener& handler)
{
    removeListener<IErrorStatusListener>(handler);
}

void SystemStatusNotifier::addInternalErrorStatusHandler(IErrorStatusListener& handler)
{
    addListener<IErrorStatusListener>(handler);
}

void SystemStatusNotifier::removeInternalErrorStatusHandler(IErrorStatusListener& handler)
{
    removeListener<IErrorStatusListener>(handler);
}

void SystemStatusNotifier::addZoomViewRespHandler(IZoomViewRespListener& handler)
{
    addListener<IZoomViewRespListener>(handler);
}

void SystemStatusNotifier::removeZoomViewRespHandler(IZoomViewRespListener& handler)
{
    removeListener<IZoomViewRespListener>(handler);
}

void SystemStatusNotifier::onSystemStatus(SystemStatusData& data)
{
    using CommunicationsTimeout = Notifier<void (ICommunicationsTimeoutListener::*)(bool)>;
    using DynamicGridSts = Notifier<void (IDynamicGridStsListener::*)(EDynamicGridSts)>;
    using StaticGridSts = Notifier<void (IStaticGridStsListener::*)(EStaticGridSts)>;
    using ErrorStatus = Notifier<void (IErrorStatusListener::*)(bool)>;
    using ZoomViewResp = Notifier<void (IZoomViewRespListener::*)(EZoomViewResp)>;

    CommunicationsTimeout::notifyListeners<
        &ICommunicationsTimeoutListener::onCommunicationsTimeout>(data.CommunicationsTimeout);
    DynamicGridSts::notifyListeners<&IDynamicGridStsListener::onDynamicGridSts>(
        data.DynamicGridSts);
    StaticGridSts::notifyListeners<&IStaticGridStsListener::onStaticGridSts>(
        data.StaticGridSts);
    ErrorStatus::notifyListeners<&IErrorStatusListener::onExternalErrorStatus>(
        data.ExternalErrorStatus);
    ErrorStatus::notifyListeners<&IErrorStatusListener::onInternalErrorStatus>(
        data.InternalErrorStatus);
    ZoomViewResp::notifyListeners<&IZoomViewRespListener::onZoomViewResp>(data.ZoomViewResp);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
