/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TransparentScreenBuilder.h"
#include "ComponentList.h"
#include "CpuCom.h"
#include "EarlyHMIDaemonLog.h"
#include "ExitEvent.h"
#include "TouchEvent.h"
#include "app_consts.h"
#include "utils/String16.h"
#include "utils/StrongPointer.h"
#include <Point.h>
#include <binder/IServiceManager.h>
#include <com/mitsubishielectric/ahu/normalrvc/INormalRVCService.h>
#include <com/mitsubishielectric/ahu/normalrvc/ITouchEventManager.h>
#include <vector>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace impl {

using ::com::mitsubishielectric::ahu::cpucom::ICpuCom;

using ::android::IBinder;
using ::android::IServiceManager;
using ::android::sp;
using ::com::mitsubishielectric::ahu::earlyhmi::lib::TouchEvent;
using ::com::mitsubishielectric::ahu::normalrvc::INormalRVCService;
using ::com::mitsubishielectric::ahu::normalrvc::ITouchEventManager;
using ::com::mitsubishielectric::ahu::normalrvc::Point;

/**
 * @defgroup TransparentScreen Transparent screen
 * @ingroup EarlyHMIDaemon
 */

/**
 * @ingroup TransparentScreen
 */
namespace transparentconsts {
static const uint32_t COLOR = 0x00000000;
static const char* NORMAL_RVC_SERVICE_NAME =
    "com.mitsubishielectric.ahu.normalrvc.NormalRVCService";
static const common::CpuCommand TOUCH_EVENT_COMMAND = {0x11, 0x06};
static const uint8_t TCH_NOT_PSD = 0x0;
static const uint8_t TCH_PSD = 0x1;
};  // namespace transparentconsts

class TransparentTouchEventListener {
public:
    TransparentTouchEventListener() { mCpuCom = ICpuCom::create(); }

    /**
     * Notifies V-CPU that transparent screen was clicked
     * @param event - touch event information
     */
    void onClick(std::shared_ptr<TouchEvent> event)
    {
        MLOGD(LogFuncId::EARLYHMI, LogId::TransparentTouchEventListener_onClick);
        if (mTouchEventManager == nullptr) {
            requestTouchEventManager();
        }

        if (mTouchEventManager != nullptr) {
            Point point;
            point.set(event->getX(), event->getY());
            mTouchEventManager->convertToCameraCoords(point, &point);

            std::vector<uint8_t> data(5);
            if (event->getAction() == TouchEvent::ACTION_BUTTON_PRESS) {
                data[0] = transparentconsts::TCH_PSD;
            }
            else {
                data[0] = transparentconsts::TCH_NOT_PSD;
            }
            data[1] = (point.getX() >> 8) & 0xFF;
            data[2] = point.getX() & 0xFF;
            data[3] = (point.getY() >> 8) & 0xFF;
            data[4] = point.getY() & 0xFF;
            mCpuCom->send(transparentconsts::TOUCH_EVENT_COMMAND, data);
        }
        else {
            MLOGW(LogFuncId::EARLYHMI,
                  LogId::TransparentTouchEventListener_mTouchEventManager_nullptr);
        }
    }

private:
    sp<ITouchEventManager> mTouchEventManager;

    std::unique_ptr<ICpuCom> mCpuCom = nullptr;

    /**
     * Get NormalRvcService from android service manager
     * @return pointer to NormalRVCService
     */
    sp<INormalRVCService> getNormalRvcService()
    {
        MLOGI(LogFuncId::EARLYHMI, LogId::TransparentTouchEventListener_getNormalRvcService);
        sp<IBinder> binder = nullptr;

        sp<IServiceManager> serviceManager = ::android::defaultServiceManager();
        if (serviceManager != nullptr) {
            binder = serviceManager->getService(
                ::android::String16(transparentconsts::NORMAL_RVC_SERVICE_NAME));
        }
        else {
            MLOGW(LogFuncId::EARLYHMI, LogId::TransparentTouchEventListener_serviceManager_nullptr);
        }
        return ::android::interface_cast<INormalRVCService>(binder);
    }

    /**
     * Request TouchEventManager from VehicleCameraDaemon
     */
    void requestTouchEventManager()
    {
        MLOGI(LogFuncId::EARLYHMI, LogId::TransparentTouchEventListener_requestTouchEventManager);
        sp<INormalRVCService> service = getNormalRvcService();
        if (service != nullptr) {
            ::android::binder::Status status = service->getTouchEventManager(&mTouchEventManager);
            MLOGD(LogFuncId::EARLYHMI,
                  LogId::TransparentTouchEventListener_getTouchEventManager_status,
                  status.exceptionCode());
        }
        else {
            MLOGW(LogFuncId::EARLYHMI, LogId::TransparentTouchEventListener_service_nullptr);
        }
    }
};

/**
 * @return ID of this screen
 */
uint32_t TransparentScreenBuilder::getId() { return appconsts::SCREEN_ID_TRANSPARENT; }

/**
 * Build ScreenEntity for Transparent Screen
 * @param platform type of platform
 * @param eventQueue lib::EventQueue for events from ISMDaemonConnector
 * @param eventQueueExternal lib::EventQueue for events to ISMDaemonConnector
 * @return ScreenEntity for Transparent Screen
 */
std::shared_ptr<ScreenEntity> TransparentScreenBuilder::build(
    PlatformType_t platform,
    std::shared_ptr<EventQueue> eventQueue,
    std::shared_ptr<EventQueue> eventQueueExternal)
{
    (void)eventQueueExternal;
    auto componentList = std::make_shared<ComponentList>();
    componentList->add(createScreenComponent());

    auto screen = createScreenEntity(platform, eventQueue, componentList);
    return screen;
}

/**
 * Create component for this screen
 * @return ColorLayerComponent with transparent color
 */
std::shared_ptr<ColorLayerComponent> TransparentScreenBuilder::createScreenComponent()
{
    std::shared_ptr<ColorLayerComponent> screenColorComponent =
        std::make_shared<ColorLayerComponent>(getId(), 0, 0, true, transparentconsts::COLOR);
    return screenColorComponent;
}  // LCOV_EXCL_LINE

/**
 * Create HmiScreenEntity
 * @param platform platform type
 * @param eventQueue event queue for this platform
 * @param componentList list of components
 * @return HmiScreenEntity for this screen
 */
std::shared_ptr<HmiScreenEntity> TransparentScreenBuilder::createScreenEntity(
    PlatformType_t platform,
    std::shared_ptr<EventQueue> eventQueue,
    std::shared_ptr<ComponentList> componentList)
{
    std::shared_ptr<HmiScreenEntity> screen =
        std::make_shared<HmiScreenEntity>(platform, getId(), componentList, eventQueue);

    std::shared_ptr<TransparentTouchEventListener> listener =
        std::make_shared<TransparentTouchEventListener>();

    screen->registerClickListener(getId(), &TransparentTouchEventListener::onClick, listener);
    screen->setTouchHandlingEnabled(true);
    return screen;
}  // LCOV_EXCL_LINE

// LCOV_EXCL_START
}  // namespace impl
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
// LCOV_EXCL_STOP
