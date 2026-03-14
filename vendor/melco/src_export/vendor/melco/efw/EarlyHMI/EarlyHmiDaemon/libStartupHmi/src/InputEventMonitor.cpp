/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "InputEventMonitor.h"
#include "EarlyHMIDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

InputEventMonitor::InputEventMonitor(std::shared_ptr<EventQueue> eventQueue)
    : m_eventQueue(eventQueue)
    , m_StartedFlag(false)
{
}

// LCOV_EXCL_START
InputEventMonitor::~InputEventMonitor()
{
    MLOGD(impl::LogFuncId::EARLYHMI, impl::LogId::InputEventMonitor_destructor_debug);
}
// LCOV_EXCL_STOP

void InputEventMonitor::startMonitoring()
{
    if (m_StartedFlag) {
        MLOGW(impl::LogFuncId::EARLYHMI, impl::LogId::InputEventMonitor_monitoralready_error);
        return;
    }
    doStartMonitoring();
    m_StartedFlag = true;
    MLOGD(impl::LogFuncId::EARLYHMI, impl::LogId::InputEventMonitor_startMonitoring_debug);
}

void InputEventMonitor::stopMonitoring()
{
    if (!m_StartedFlag) {
        MLOGW(impl::LogFuncId::EARLYHMI, impl::LogId::InputEventMonitor_stopthread_error);
        return;
    }
    doStopMonitoring();
    m_StartedFlag = false;
    MLOGD(impl::LogFuncId::EARLYHMI, impl::LogId::InputEventMonitor_stopMonitoring_debug);
}

bool InputEventMonitor::isStarted() { return m_StartedFlag; }

bool InputEventMonitor::initialize()
{
    bool ret = initializePlatform();

    if (!ret) {
        return false;
    }

    return true;
}

}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
