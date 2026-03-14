/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VPDEventHandler.h"
#include "ISecNotifier.h"
#include "IAuthDataFactory.h"
#include "AuthDataRaw.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dauth {

VPDEventHandler::VPDEventHandler(std::unique_ptr<IAuthDataFactory> aFactory,
                                 std::shared_ptr<ISecNotifier> aNotifier)
    : m_authDataFactory(std::move(aFactory)),
      m_notifier(aNotifier)
{}

VPDEventHandler::~VPDEventHandler()
{
}

void
VPDEventHandler::on_APP_START_NA_Event()
{
}

void
VPDEventHandler::on_APP_START_COLDBOOT_Event()
{
    m_notifier->resetSequenceId();
    m_notifier->sendNotificationOff();
    if (m_authDataFactory->createAuthData(DAUTH_PATH, m_notifier, true))
    {
        m_notifier->sendNotificationOn();
    }
}

void
VPDEventHandler::on_APP_STOP_Event()
{
    m_notifier->removeAuthData();
}

void
VPDEventHandler::on_APP_RESUME_Event()
{
    m_notifier->loadSequenceId();
    m_notifier->sendNotificationOff();
    if (m_authDataFactory->createAuthData(DAUTH_PATH, m_notifier, true))
    {
        m_notifier->sendNotificationOn();
    }
}

void
VPDEventHandler::on_APP_RESTART_Event()
{
}

void
VPDEventHandler::on_Default()
{
}

} /* namespace dauth */
} /* namespace ahu */
} /* namespace mitsubishielectric */
} /* namespace com */
