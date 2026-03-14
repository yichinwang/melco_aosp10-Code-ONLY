/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VPDEventListener.h"
#include "IVPDEventHandler.h"
#include "DAuthDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dauth {

VPDEventListener::VPDEventListener(std::unique_ptr<IVPDEventHandler> aHandler,
                                   std::unique_ptr<INativeClient> aNativeClient)
    : m_nativeClient(std::move(aNativeClient))
    , m_eventHandler(std::move(aHandler))
{
}

void VPDEventListener::start()
{
    m_nativeClient->subscribe(this);
    MLOGD(LogFuncId::DAUTH, SubscribedToVPDEvents);
}

void VPDEventListener::stop()
{
    m_nativeClient->unsubscribe();
}

void VPDEventListener::onSystemStateChange(EVpdState state)
{
    switch (state)
    {
        case EVpdState::APP_START_NA:
        {
            MLOGD(LogFuncId::DAUTH, VPDOnEvent, "APP_START_NA");
            m_eventHandler->on_APP_START_NA_Event();
            break;
        }

        case EVpdState::APP_START_COLDBOOT:
        {
            MLOGD(LogFuncId::DAUTH, VPDOnEvent, "APP_START_COLDBOOT");
            m_eventHandler->on_APP_START_COLDBOOT_Event();
            break;
        }

        case EVpdState::APP_STOP:
        {
            MLOGD(LogFuncId::DAUTH, VPDOnEvent, "APP_STOP");
            m_eventHandler->on_APP_STOP_Event();
            m_nativeClient->stopProcessingComplete();
            break;
        }

        case EVpdState::APP_RESUME:
        {
            MLOGD(LogFuncId::DAUTH, VPDOnEvent, "APP_RESUME");
            m_eventHandler->on_APP_RESUME_Event();
            break;
        }

        case EVpdState::APP_RESTART:
        {
            MLOGD(LogFuncId::DAUTH, VPDOnEvent, "APP_RESTART");
            m_eventHandler->on_APP_RESTART_Event();
            break;
        }

        default:
        {
            m_eventHandler->on_Default();
        }
    }
}

} /* namespace dauth */
} /* namespace ahu */
} /* namespace mitsubishielectric */
} /* namespace com */
