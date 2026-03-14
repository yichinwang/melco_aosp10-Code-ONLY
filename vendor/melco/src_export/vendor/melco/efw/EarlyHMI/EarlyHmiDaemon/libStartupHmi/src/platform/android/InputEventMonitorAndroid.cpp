/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "InputEventMonitorAndroid.h"

#include "StartupHmiGlobal.h"

#include "EGLWindowManager.h"
#include "EventQueue.h"

#include "EarlyHMIDaemonLog.h"
#include "ExitEvent.h"
#include "TouchEvent.h"

#include "InputListener.h"
#include "utils/SortedVector.h"
#include "utils/String8.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

using ::android::DISPLAY_ORIENTATION_270;
using ::android::DISPLAY_ORIENTATION_90;
using ::android::DisplayViewport;
using ::android::InputDeviceIdentifier;
using ::android::InputDeviceInfo;
using ::android::InputReaderConfiguration;
using ::android::KeyCharacterMap;
using ::android::NotifyConfigurationChangedArgs;
using ::android::NotifyDeviceResetArgs;
using ::android::NotifyKeyArgs;
using ::android::NotifyMotionArgs;
using ::android::NotifySwitchArgs;
using ::android::PointerControllerInterface;
using ::android::String8;
using ::android::TouchAffineTransformation;
using ::android::Vector;
using ::android::ViewportType;

class InputReaderPolicyInterfaceImpl : public InputReaderPolicyInterface {
private:
    InputReaderConfiguration m_Config;

public:
    InputReaderPolicyInterfaceImpl(int32_t displayHeight, int32_t displayWidth)
        : m_Config{}
    {
        // set display Viewport
        DisplayViewport v;
        v.displayId = 0;
        v.orientation = 0;
        v.logicalLeft = 0;
        v.logicalTop = 0;
        v.logicalRight = displayWidth;
        v.logicalBottom = displayHeight;
        v.physicalLeft = 0;
        v.physicalTop = 0;
        v.physicalRight = displayWidth;
        v.physicalBottom = displayHeight;
        v.deviceWidth = displayWidth;
        v.deviceHeight = displayHeight;
        v.uniqueId = "";

        m_Config.setPhysicalDisplayViewport(ViewportType::VIEWPORT_INTERNAL, v);
        m_Config.pointerGesturesEnabled = true;
    }

    virtual ~InputReaderPolicyInterfaceImpl() = default;  // LCOV_EXCL_LINE

    /* Gets the input reader configuration. */
    virtual void getReaderConfiguration(InputReaderConfiguration* outConfig)
    {
        *outConfig = m_Config;
    }

    /* Gets a pointer controller associated with the specified cursor device (ie. a mouse). */
    virtual sp<PointerControllerInterface> obtainPointerController(int32_t /* deviceId */)
    {
        return nullptr;
    }

    /* Notifies the input reader policy that some input devices have changed
     * and provides information about all current input devices.
     */
    virtual void notifyInputDevicesChanged(const Vector<InputDeviceInfo>& /* inputDevices */) {}

    /* Gets the keyboard layout for a particular input device. */
    virtual sp<KeyCharacterMap> getKeyboardLayoutOverlay(
        const InputDeviceIdentifier& /* identifier */)
    {
        return nullptr;
    }

    /* Gets a user-supplied alias for a particular input device, or an empty string if none. */
    virtual String8 getDeviceAlias(const InputDeviceIdentifier& /* identifier */)
    {
        return String8("");
    }

    /* Gets the affine calibration associated with the specified device. */
    virtual TouchAffineTransformation getTouchAffineTransformation(
        const String8& /* inputDeviceDescriptor */,
        int32_t /* surfaceRotation */)
    {
        TouchAffineTransformation t;
        return t;
    }
};

class InputListenerInterfaceImpl : public InputListenerInterface {
private:
    std::shared_ptr<EventQueue> m_eventQueue;

public:
    InputListenerInterfaceImpl(std::shared_ptr<EventQueue> eventQueue)
        : m_eventQueue(eventQueue)
    {
    }

    virtual ~InputListenerInterfaceImpl() = default;  // LCOV_EXCL_LINE

    virtual void notifyConfigurationChanged(const NotifyConfigurationChangedArgs* /* args */) {}

    virtual void notifyKey(const NotifyKeyArgs* /* args */) {}

    virtual void notifyMotion(const NotifyMotionArgs* args)
    {
        switch (args->action) {
        case AMOTION_EVENT_ACTION_DOWN:
            m_eventQueue->postEvent(Event::create<TouchEvent>(
                TouchEvent::ACTION_BUTTON_PRESS, (int)args->pointerCoords[0].getX(),
                (int)args->pointerCoords[0].getY(), args->downTime));
            break;

        case AMOTION_EVENT_ACTION_UP:
            m_eventQueue->postEvent(Event::create<TouchEvent>(
                TouchEvent::ACTION_BUTTON_RELEASE, (int)args->pointerCoords[0].getX(),
                (int)args->pointerCoords[0].getY(), args->downTime));
            break;

        default:
            break;
        }
    }

    virtual void notifySwitch(const NotifySwitchArgs* /* args */) {}

    virtual void notifyDeviceReset(const NotifyDeviceResetArgs* /* args */) {}
};

InputEventMonitorAndroid::InputEventMonitorAndroid(std::shared_ptr<EventQueue> eventQueue,
                                                   int32_t displayHeight,
                                                   int32_t displayWidth)
    : InputEventMonitor(eventQueue)
    , m_EventHub(nullptr)
    , m_InputReaderPolicyInterface(nullptr)
    , m_InputListenerInterface(nullptr)
    , m_InputReader(nullptr)
    , m_ExitPending(false)
    , m_DisplayHeight(displayHeight)
    , m_DisplayWidth(displayWidth)
{
}

InputEventMonitorAndroid::~InputEventMonitorAndroid()
{
    MLOGD(impl::LogFuncId::EARLYHMI, impl::LogId::InputEventMonitorAndroid_destructor_debug);
}  // LCOV_EXCL_LINE

bool InputEventMonitorAndroid::initializePlatform()
{
    m_EventHub = new EventHub();
    m_InputReaderPolicyInterface =
        new InputReaderPolicyInterfaceImpl(m_DisplayHeight, m_DisplayWidth);
    m_InputListenerInterface = new InputListenerInterfaceImpl(getEventQueue());
    m_InputReader =
        new InputReader(m_EventHub, m_InputReaderPolicyInterface, m_InputListenerInterface);
    MLOGI(impl::LogFuncId::EARLYHMI,
          impl::LogId::InputEventMonitorAndroid_initializePlatform_debug);

    return true;
}

void InputEventMonitorAndroid::doStartMonitoring()
{
    m_ExitPending = false;
    m_Thread = std::thread([this] { run(); });
}

void InputEventMonitorAndroid::doStopMonitoring()
{
    MLOGD(impl::LogFuncId::EARLYHMI,
          impl::LogId::InputEventMonitorAndroid_doStopMonitoring_start_debug);
    m_ExitPending = true;

    if (m_Thread.joinable()) {
        m_EventHub->wake();
        MLOGD(impl::LogFuncId::EARLYHMI,
              impl::LogId::InputEventMonitorAndroid_doStopMonitoring_join_debug);
        m_Thread.join();
    }
    MLOGI(impl::LogFuncId::EARLYHMI, impl::LogId::InputEventMonitorAndroid_doStopMonitoring_end);
}

void InputEventMonitorAndroid::run()
{
    MLOGI(impl::LogFuncId::EARLYHMI, impl::LogId::InputEventMonitorAndroid_startthread_info);

    while (!m_ExitPending) {
        m_InputReader->loopOnce();
    }
}

}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
