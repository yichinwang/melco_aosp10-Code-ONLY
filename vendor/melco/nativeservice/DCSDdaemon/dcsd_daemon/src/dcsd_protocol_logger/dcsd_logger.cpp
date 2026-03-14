/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "dcsd_logger.h"
#include "DcsdLog.h"
#include "dcsd_constants.h"  // DCSD_LOGDOG_ID
#include "utils.h"

using namespace com::mitsubishielectric::ahu::dcsd_daemon;

constexpr int DCSD5MT11BITV29_LOGDOG_ID = 0x79;
constexpr int DCSD_INFO_LOGDOG_ID = 0x80;

DcsdLogger::DcsdLogger(const DcsdDescriptor& desc,
                       std::shared_ptr<ILogdogAdapter> logdogAdapter,
                       std::shared_ptr<ILogdogAdapter> logdogRegisters)
    : desc_{desc}
    , logdogAdapter_{logdogAdapter}
    , logdogRegisters_{logdogRegisters}
{
    if (logdogAdapter_ != nullptr) {
        logdogAdapter_->initialize();
    }
    else {
        LOGE("Couldn't initialise logdog");
    }

    if (logdogRegisters_ != nullptr) {
        logdogRegisters_->initialize();
    }
    else {
        LOGE("Couldn't initialise logdog registers file");
    }
    writeDCSDInfo();
}

DcsdLogger::~DcsdLogger()
{
    if (logdogAdapter_ != nullptr) {
        logdogAdapter_->terminate();
    }
    else {
        LOGE("Couldn't terminate logdog");
    }

    if (logdogRegisters_ != nullptr) {
        logdogRegisters_->terminate();
    }
    else {
        LOGE("Couldn't terminate logdog registers file");
    }
}

void DcsdLogger::notify(const DcsdEvent& event)
{
    std::lock_guard<std::mutex> lock(lock_);
    writeRecords(event);
}

void DcsdLogger::writeDCSDInfo()
{
    using namespace ::mitsubishielectric::ahu::logdoglib;
    if (logdogAdapter_ != nullptr) {
        std::shared_ptr<ILogdogDataAdapter> logdogRecord;
        logdogRecord = logdogAdapter_->createData(DCSD_INFO_LOGDOG_ID);

        logdogRecord->put(desc_.getDcsdType());
        logdogRecord->put(desc_.getProtocol());
        logdogRecord->put(desc_.getMaxX());
        logdogRecord->put(desc_.getMaxY());

        logdogRecord->write(LOG_LEVEL_DEBUG);
    }
    else {
        LOGE("Couldn't write data to logdog");
    }
}

void DcsdLogger::writeRecords(const DcsdEvent& ev)
{
    using namespace ::mitsubishielectric::ahu::logdoglib;
    if (logdogAdapter_ != nullptr) {
        std::shared_ptr<ILogdogDataAdapter> logdogRecord;
        if (ev.id == MSG_TYPE_MT5_11BIT && desc_.getProtocol() == DCSD_PROTOCOL_V2P9) {
            logdogRecord = logdogAdapter_->createData(DCSD5MT11BITV29_LOGDOG_ID);
        }
        else {
            logdogRecord = logdogAdapter_->createData(ev.id);
        }

        DcsdParser parser{desc_};
        MessagePtr p = parser.parse(ev);
        if (p) {
            logdogRecord->put(ev.timestamp).put(ev.id);
            p->writeTologData(*logdogRecord);
            logdogRecord->put(static_cast<unsigned short>(ev.crc));
            logdogRecord->write(LOG_LEVEL_DEBUG);
        }
        else {
            LOGE("Couldn't parse event: %s", DcsdEvent::dumpData(ev).data());
        }
    }
    else {
        LOGE("Couldn't write data to logdog");
    }
}
