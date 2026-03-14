/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "helpers/environment/environment.h"
#include "common/dcsd_constants.h"
#include "dcsd_hal_wrapper.h"
#include "helpers/substitutor/cable_link_imitator.h"
#include "helpers/substitutor/i2c_register_imitator.h"
#include "helpers/substitutor/me_devinfo_imitatator.h"
#include <memory>

using envir = com::mitsubishielectric::ahu::dcsd_daemon::DcsdDaemonEnvironment;

envir::DcsdDaemonEnvironment()
    : system_(SystemCallsSubstitutor::getInstance(
          {std::make_shared<I2CDeviceImitator>(RawVersion(VER_28, 2, 3, FIVE_TOUCH, DCSD_8_4L_MT)),
           std::make_shared<TouchDeviceImitator>(),
           std::make_shared<IrqGpioDeviceImitator>(),
           std::make_shared<IrqGpioEdgeDeviceImitator>(),
           std::make_shared<IrqGpioValueDeviceImitator>(),
           std::make_shared<CableLinkImitator>(),
           std::make_shared<I2CRegisterImitator>(I2C_REGISTER_I2C_DEVICEID),
           std::make_shared<I2CRegisterImitator>(I2C_REGISTER_GENERAL_CONFIGURATION),
           std::make_shared<I2CRegisterImitator>(I2C_REGISTER_DES_ID),
           std::make_shared<I2CRegisterImitator>(I2C_REGISTER_SLAVE_ID_0),
           std::make_shared<I2CRegisterImitator>(I2C_REGISTER_SLAVE_ALIAS_0),
           std::make_shared<I2CRegisterImitator>(I2C_REGISTER_GENERAL_STS),
           std::make_shared<I2CRegisterImitator>(I2C_REGISTER_GPIO_0_CONFIG),
           std::make_shared<I2CRegisterImitator>(I2C_REGISTER_BIST_CTRL),
           std::make_shared<I2CRegisterImitator>(I2C_REGISTER_BCC_WATCHDOG_CTRL),
           std::make_shared<I2CRegisterImitator>(I2C_REGISTER_TRANSMITTER_PORT_SELECT),
           std::make_shared<I2CRegisterImitator>(I2C_REGISTER_DESERIALIZER_CAPS_1),
           std::make_shared<I2CRegisterImitator>(I2C_REGISTER_EN_STAT_MACHINE),
           std::make_shared<I2CRegisterImitator>(I2C_REGISTER_STATUS_STAT_MACHINE),
           std::make_shared<I2CRegisterImitator>(I2C_REGISTER_DUAL_STS),
           std::make_shared<I2CRegisterImitator>(I2C_REGISTER_DUAL_CTL1),
           std::make_shared<I2CRegisterImitator>(I2C_REGISTER_TX_ID4),
           std::make_shared<MeDevinfoImitatator>()}))
    , reader_(std::static_pointer_cast<DcsdEventReader>(std::make_shared<DcsdEventReaderImpl>()))
    , adapter_(reader_)
{
    system_->apply();

    logdogAdapterImpl = std::make_shared<MockLogdogAdapterImpl>();
    logdogRegistersAdapterImpl = std::make_shared<MockLogdogAdapterImpl>();
}

envir::~DcsdDaemonEnvironment() { system_->misuse(); }

void envir::preInitializationDone() { preInitThread_.release(); }

void envir::listenersSetupFinished()
{
    std::this_thread::sleep_for(std::chrono::milliseconds(5));
    registerListeners_.release();
}

void envir::waitTillSetupDone() { initThread_.wait(); }

void envir::runDaemonThread()
{
    threadTestDaemon_ = std::thread{&DcsdDaemonEnvironment::runDaemonThreadBody, this};
    imitLinkInt();
    threadTestDaemon_.detach();
}

void envir::stopDaemonThread()
{
    testDone_.release();
    std::this_thread::sleep_for(std::chrono::milliseconds(102));
}

void envir::addSubstitutedDataToRegister(uint8_t registerID, uint8_t value)
{
    auto reg = std::dynamic_pointer_cast<I2CRegisterImitator>(
        system_->getImplementationByName(I2CRegisterImitator::makeFileName(registerID)));
    if (reg != nullptr) {
        reg->setReadData(value);
    }
    else {
        fprintf(stderr, "addSubstitutedDataToRegister ERR can't open reg %x queue\n", registerID);
    }
}

void envir::addSubstitutedDataToI2C(const std::vector<uint8_t>& data)
{
    auto i2c = std::dynamic_pointer_cast<I2CDeviceImitator>(
        system_->getImplementationByName(I2C_DEVICE_NAME));
    if (i2c) {
        i2c->addSubstData(SubstituteQueue::ioctl, data);
    }
    else {
        fprintf(stderr, "addSubstitutedDataToI2C ERR invalid imitator for i2c\n");
    }
}

void envir::setupi2cVersion(const com::mitsubishielectric::ahu::dcsd_daemon::RawVersion& raw)
{
    auto i2c = std::dynamic_pointer_cast<I2CDeviceImitator>(
        system_->getImplementationByName(I2C_DEVICE_NAME));
    if (i2c) {
        i2c->setRawVersion(raw);
    }
    else {
        fprintf(stderr, "setupi2cVersion ERR invalid imitator for i2c\n");
    }
}

void envir::queueI2cVersion(const com::mitsubishielectric::ahu::dcsd_daemon::RawVersion& raw)
{
    auto i2c = std::dynamic_pointer_cast<I2CDeviceImitator>(
        system_->getImplementationByName(I2C_DEVICE_NAME));
    if (i2c) {
        i2c->queueRawVersion(raw);
    }
    else {
        fprintf(stderr, "setupi2cVersion ERR invalid imitator for i2c\n");
    }
}

void envir::imitInterrupt()
{
    auto gpio = system_->getImplementationByName(GPIO_DEVICE_NAME_VALUE);
    if (gpio) {
        gpio->addSubstData(SubstituteQueue::read, {'0'});
    }
    else {
        fprintf(stderr, "imitInterrupt ERR invalid imitator for i2c\n");
    }
    imitLinkInt();
}

void envir::imitLinkInt()
{
    auto link = std::static_pointer_cast<CableLinkImitator>(
        system_->getImplementationByName(SYSFS_SER_LINK_DET_PATH));
    if (link) {
        link->setRead();
    }
    else {
        fprintf(stderr, "interruptCableLink ERR invalid imitator for link\n");
    }
}

void envir::imitLinkTerminate()
{
    auto link = std::static_pointer_cast<CableLinkImitator>(
        system_->getImplementationByName(SYSFS_SER_LINK_DET_PATH));
    if (link) {
        link->terminate();
    }
    else {
        fprintf(stderr, "interruptCableLink ERR invalid imitator for link\n");
    }
}

const com::mitsubishielectric::ahu::dcsd_daemon::DcsdDescriptor& envir::getProtoDescriptor() const
{
    return protoHandler_->getDescriptor();
}

void envir::addExtraListener(std::shared_ptr<IDcsdEventListener> listener)
{
    listeners_.push_back(listener);
}

const com::mitsubishielectric::ahu::dcsd_daemon::DcsdVersion& envir::getVersion() const
{
    return protoHandler_->getVersion();
}

const com::mitsubishielectric::ahu::dcsd_daemon::DcsdDescriptor& envir::getDescriptor() const
{
    return protoHandler_->getDescriptor();
}

const std::string envir::getSlavePath() const { return i2cHandler_->getSlavePath(); }

void envir::runDaemonThreadBody()
{
    preInitThread_.wait();
    DcsdTypeReader reader;
    DevinfoUpdater updater(reader);
    InterruptHandler::waitForCableLinkDetect();
    LVDSSerializer lvds_serializer(logdogRegistersAdapterImpl);
    std::shared_ptr<DcsdHalWrapper> halWrapper = std::make_shared<DcsdHalWrapper>();
    reader_->registerListener(halWrapper);
    i2cHandler_ = std::make_unique<I2cHandler>();
    protoHandler_ = std::make_unique<ProtocolHandler>(adapter_, *i2cHandler_, updater);
    intHandler_ = std::make_unique<InterruptHandler>(DCSD_TS_IRQ_GPIO_NUM,
                                                     [&]() { return protoHandler_->handleEvent(); },
                                                     [&]() { lvds_serializer.onInitialization(); });

    initThread_.release();
    registerListeners_.wait();
    for (size_t i = 0; i < listeners_.size(); i++) {
        reader_->registerListener(listeners_[i]);
    }
    testDone_.wait();
}
