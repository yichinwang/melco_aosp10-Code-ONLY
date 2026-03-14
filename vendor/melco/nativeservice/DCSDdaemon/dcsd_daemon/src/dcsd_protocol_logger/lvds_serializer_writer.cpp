/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "lvds_serializer_writer.h"
#include "common/dcsd_constants.h"

using namespace com::mitsubishielectric::ahu::dcsd_daemon;
using namespace ::mitsubishielectric::ahu::logdoglib;
using logdCyclic = mitsubishielectric::ahu::logdoglib::LogdogCyclic;

LVDSSerializerWriter::LVDSSerializerWriter(std::weak_ptr<LogdogAdapterImpl> logger)
    : logger_(logger)
{
}

void LVDSSerializerWriter::setLogger(std::weak_ptr<LogdogAdapterImpl> logger) { logger_ = logger; }

void LVDSSerializerWriter::onInitialization(const std::vector<I2CRegValue>& rg)
{
    writeRegisters(rg);
}

void LVDSSerializerWriter::onStateChanged(const I2CRegValue& value) { write(value); }

void LVDSSerializerWriter::writeRegisters(const std::vector<I2CRegValue>& rg) const
{
    for (std::pair<I2CRegister, uint8_t> key : rg) {
        write(key);
    }
}

void LVDSSerializerWriter::write(const I2CRegValue& value) const
{
    auto lg = logger_.lock();
    if (lg) {
        auto record = lg->createData(value.first + SHIFT_TO_REGISTER_IN_CSV);
        record->put(value.second);
        record->write(LOG_LEVEL_DEBUG);
    }
}
