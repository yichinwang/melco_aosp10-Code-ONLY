/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include "DebugAuthNotifier.h"
#include "SamFunctionController.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {

DebugAuthNotifier* DebugAuthNotifier::m_instance = nullptr;
uint32_t DebugAuthNotifier::m_counter = 0;

/**
 * Constructor
 */
DebugAuthNotifier::DebugAuthNotifier()
{
}

/**
 * Destructor
 */
DebugAuthNotifier::~DebugAuthNotifier()
{
}

DebugAuthNotifier& DebugAuthNotifier::getInstance()
{
    LDD_INFO_LOG("[DebugAuthNotifier::%s(%d)] start", __FUNCTION__, __LINE__);
    if (m_instance == nullptr)
    {
        LDD_INFO_LOG("[DebugAuthNotifier::%s(%d)] creating instance", __FUNCTION__, __LINE__);
        m_instance = new DebugAuthNotifier();
    }

    return *m_instance;
}

void DebugAuthNotifier::notify(bool enableFeature, uint32_t counter)
{
    LDD_INFO_LOG("[DebugAuthNotifier::%s(%d)] start", __FUNCTION__, __LINE__);
#ifdef LDD_DEBUGAUTH_ON

    if (counter >= m_counter)
    {
        LDD_INFO_LOG("[DebugAuthNotifier::%s(%d)] counter increased", __FUNCTION__, __LINE__);
        m_counter = counter;

        std::vector<int> samFunction;
        if (enableFeature)
        {
            samFunction.push_back(LDD_SAM_FUNCTION_GETALLLOG);
            samFunction.push_back(LDD_SAM_FUNCTION_USBMOVE);
        }

        LDD_INFO_LOG("[DebugAuthNotifier::%s(%d)] accepted %s", __FUNCTION__, __LINE__, enableFeature?"true":"false");
        controlSam(samFunction);
    }

#endif
}

void DebugAuthNotifier::controlSam(const std::vector<int>& samFunction)
{
#ifdef LDD_DEBUGAUTH_ON
    SamFunctionController::getInstance().extMemExportEnable(samFunction);
#endif
}

}
}
}
