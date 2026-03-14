/**
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ClientCreator.h"
#include "DcsdLog.h"
#include "DirectoryChecker.h"
#include "Executors.h"
#include "IVehicleConfigReader.h"
#include "IoDevice.h"
#include "LibVehiclePwrLog.h"
#include "MutexWrapper.h"
#include "PeriodicTaskExecutor.h"
#include "WaitWrapper.h"
#include "dcsd_constants.h"
#include "dcsd_event_reader.h"
#include "dcsd_logger.h"
#include "dcsd_protocol_logger/lvds_serializer_writer.h"
#include "dcsd_type_reader.h"
#include "debug_logger.h"
#include "devinfo_partition_config.h"
#include "devinfo_updater.h"
#include "event_adapter.h"
#include "gpio_interrupt_handler.h"
#include "i2c_handler.h"
#include "inputdevice.h"
#include "knob_thinout_manager.h"
#include "libVehicleConfig.h"
#include "logdog_adapter_impl.h"
#include "lvds_serializer/lvds_serializer.h"
#include "notification_socket_server.h"
#include "protocol_handler.h"
#include "vcpu_informer.h"
#include "vpd_receiver.h"

#include <cstdlib>

using namespace com::mitsubishielectric::ahu::dcsd_daemon;
using namespace com::mitsubishielectric::ahu::common;
using namespace com::mitsubishielectric::ahu::vehicleconfig;
using namespace com::mitsubishielectric::ahu::vehiclepwrmgr::lib;
using com::mitsubishielectric::ahu::dcsd_daemon::notification_socket_server::
    DCSD_NOTIFICATION_SOCKET_SERVER_NAME;
using com::mitsubishielectric::ahu::vehiclepwrmgr::lib::ClientCreator;

/**
 * Native daemon lifecycle.
 */
int main()
{
    log::initializeCommonLogdog();
    InitializeLibVehiclePwrLogMessages();
    InitializeLibVehicleConfigLogMessages();
    IoDevice ioDevice;
    WaitWrapper waitWrapper;
    MutexWrapper mutexWrapper;
    DirectoryChecker directoryChecker;
    /*THREAD_COUNT Number of created threads. Used in ThreadPoolExecutor for DevinfoUpdater
    and in PeriodicTaskExecutor for LVDSSerializer, TouchesWatchDog, InterruptHandler.*/
    constexpr uint32_t THREAD_COUNT = 4;
    ThreadPoolExecutor threadPoolExecutor{THREAD_COUNT};
    PeriodicTaskExecutor periodicTaskExecutor{threadPoolExecutor};

    auto eventReader = std::make_shared<DcsdEventReaderImpl>();
    EventAdapter adapter{eventReader};
    DevinfoPartitionConfig partitionConfig{ioDevice};
    DcsdTypeReader typeReader{directoryChecker};
    DevinfoUpdater updater(ioDevice, threadPoolExecutor, typeReader, partitionConfig);
    std::unique_ptr<INativeClient> native_client{ClientCreator::CreateNativeClient()};
    VpdReceiver vpdReceiver{*native_client};
    InterruptHandler::waitForCableLinkDetect(ioDevice, waitWrapper, mutexWrapper);

    try {
        I2cHandler i2cHandler(ioDevice);
        DcsdParser dcsdParser;
        DcsdKnobThinout tuneThinout;
        DcsdKnobThinout volumeThinout;
        std::shared_ptr<KnobThinoutManager> thinoutManager =
            std::make_shared<KnobThinoutManager>(dcsdParser, tuneThinout, volumeThinout);

        std::shared_ptr<LogdogAdapterImpl> logdogAdapterImpl =
            std::make_shared<LogdogAdapterImpl>(DCSD_LOGDOG_ID);
        std::shared_ptr<LogdogAdapterImpl> logdogRegistersAdapterImpl =
            std::make_shared<LogdogAdapterImpl>(DCSD_REG_LOGDOG_ID);
        eventReader->registerListener(thinoutManager);

        std::shared_ptr<DcsdVCpuInformer> vcpuInformer = DcsdVCpuInformer::getInformer();

        thinoutManager->registerVolumeKnobThinoutListener(vcpuInformer);

        auto configReader = IVehicleConfigReader::create();

        auto protoHandler = std::make_shared<ProtocolHandler>(
            waitWrapper, mutexWrapper, adapter, i2cHandler, updater, std::move(configReader));
        vpdReceiver.addProtocolHandler(protoHandler);
        protoHandler->init();

        auto logger = std::make_shared<DcsdLogger>(protoHandler->getDescriptor(), logdogAdapterImpl,
                                                   logdogRegistersAdapterImpl);
        auto lvds_serializer = std::make_shared<LVDSSerializer>(
            ioDevice, periodicTaskExecutor, waitWrapper, mutexWrapper, logdogRegistersAdapterImpl);
        vpdReceiver.addLVDSSerializer(lvds_serializer);

        auto incomingExecutor = std::make_unique<common::SingleThreadExecutor>();
        auto outcomingExecutor = std::make_unique<common::SingleThreadExecutor>();
        auto started = [] {
            LOGI("DCSD Server started");
            MLOGI(id, DcsdNotificationServerStarted);
        };
        auto stopped = [] {
            LOGI("DCSD Server stopped");
            MLOGI(id, DcsdNotificationServerStopped);
        };
        auto notificationServer = std::make_shared<common::MessageServer<Commands>>(
            DCSD_NOTIFICATION_SOCKET_SERVER_NAME, std::move(incomingExecutor),
            std::move(outcomingExecutor), started, stopped);
        std::shared_ptr<NotificationServer> notification_socket_server =
            std::make_shared<NotificationServer>(notificationServer);

        notification_socket_server->initializeAndStart();
        lvds_serializer->registerListener(notification_socket_server);

        lvds_serializer->start();

        eventReader->registerListener(logger);
        eventReader->registerListener(vcpuInformer);
        constexpr uint32_t DELAY_SEC = 60;
        TouchesWatchDog touchesWatchDog{periodicTaskExecutor, waitWrapper,
                                        protoHandler->getVersion(), DELAY_SEC};
        auto input_touch_device = std::make_shared<InputTouchDevice>(
            ioDevice, protoHandler->getVersion(), protoHandler->getDescriptor(),
            i2cHandler.getSlavePath(), touchesWatchDog);
        auto touchDevice = std::static_pointer_cast<IDcsdEventListener>(input_touch_device);
        eventReader->registerListener(touchDevice);
        InterruptHandler intHandler{ioDevice,
                                    periodicTaskExecutor,
                                    waitWrapper,
                                    mutexWrapper,
                                    DCSD_TS_IRQ_GPIO_NUM,
                                    [&]() { return protoHandler->handleEvent(); },
                                    [&]() { lvds_serializer->onInitialization(); }};

        input_touch_device->registerWatchDogListener(notification_socket_server);

        MLOGD(id, DcsdDaemonStarted);
        sleep(UINT32_MAX);
        MLOGD(id, DcsdDaemonDied);
        TerminateLibVehicleConfigLogMessages();
        TerminateLibVehiclePwrLogMessages();
    }
    catch (std::logic_error& er) {
        LOGE("%s", er.what());
        MLOGW(id, DcsdDaemonWasForcedToDie, er.what());
        TerminateLibVehicleConfigLogMessages();
        TerminateLibVehiclePwrLogMessages();
    }

    log::terminateCommonLogdog();
    exit(EXIT_SUCCESS);
}
