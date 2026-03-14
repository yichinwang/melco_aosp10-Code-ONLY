/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DcsdParser.h"
#include "DcsdLog.h"
#include "dcsd_constants.h"
#include "dcsd_helpers.h"
#include "debug_logger.h"
#include "utils.h"
#include <memory>
#include <stdexcept>

using namespace com::mitsubishielectric::ahu::dcsd_daemon;

DcsdTouchLite::DcsdTouchLite(const DcsdEvent& event)
    : DcsdTouch(TOUCH_LITE_ID)
{
    updateWithDcsdEvent(event);
    const size_t dataSize = event.data.size();
    size_t shift = set(event.data.data(), dataSize);
    if (CC_LIKELY(shift < dataSize)) {
        DcsdDataTypeCoordinates coord;
        coord.set(&event.data[shift], dataSize);
        try {
            arr_.emplace_back(new DcsdDataTypeTouchTenBitsLite{coord});
        }
        catch (const std::bad_alloc& ex) {
        }
    }
    else {
        log::MLOGW(log::id, log::DcsdTouchLiteCtorShiftIndexOOB);
        LOGE("DcsdTouchLite constructor. Shift index is OOB.");
    }
}

DcsdTwoMultiTouch::DcsdTwoMultiTouch(const DcsdEvent& event)
    : DcsdTouch(TWO_MULTI_TOUCH_TEN_BITS_ID)
{
    updateWithDcsdEvent(event);
    const size_t dataSize = event.data.size();
    size_t shift = set(event.data.data(), dataSize);
    for (int i = 0; i < ITEMS; i++) {
        if (CC_LIKELY(shift < dataSize)) {
            DcsdDataTypeTouchTenBits touch;
            try {
                size_t touch_shift = touch.set(&event.data[shift], dataSize);
                if (CC_LIKELY((UINTPTR_MAX - shift) > touch_shift)) {
                    shift += touch_shift;
                    arr_.emplace_back(new DcsdDataTypeTouchTenBits{touch});
                }
                else {
                    log::MLOGW(log::id, log::DcsdTwoMultiTouchCtorTouchShiftIndexOOB);
                    LOGE("DcsdTwoMultiTouch constructor. Touch shift index is OOB.");
                    break;
                }
            }
            catch (...) {
            }
        }
        else {
            log::MLOGW(log::id, log::DcsdTwoMultiTouchCtorShiftIndexOOB);
            LOGE("DcsdTwoMultiTouch constructor. Shift index is OOB.");
            break;
        }
    }
}

DcsdFiveMultiTouch::DcsdFiveMultiTouch(const DcsdEvent& event)
    : DcsdTouch(FIVE_MULTI_TOUCH_TEN_BITS_ID)
{
    updateWithDcsdEvent(event);
    const size_t dataSize = event.data.size();
    size_t shift = set(event.data.data(), dataSize);
    for (int i = 0; i < ITEMS; i++) {
        if (CC_LIKELY(shift < dataSize)) {
            DcsdDataTypeTouchTenBits touch;
            try {
                size_t touch_shift = touch.set(&event.data[shift], dataSize);
                if (CC_LIKELY((UINTPTR_MAX - shift) > touch_shift)) {
                    shift += touch_shift;
                    arr_.emplace_back(new DcsdDataTypeTouchTenBits{touch});
                }
                else {
                    log::MLOGW(log::id, log::DcsdFiveMultiTouchCtorTouchShiftIndexOOB);
                    LOGE("DcsdFiveMultiTouch constructor. Touch shift index is OOB.");
                    break;
                }
            }
            catch (...) {
            }
        }
        else {
            log::MLOGW(log::id, log::DcsdFiveMultiTouchCtorShiftIndexOOB);
            LOGE("DcsdFiveMultiTouch constructor. Shift index is OOB.");
            break;
        }
    }
}

VersionData::VersionData(const DcsdEvent& event)
    : DcsdMessageObject(VERSION_DATA_ID)
{
    updateWithDcsdEvent(event);
    set(event.data.data());
}

void VersionData::writeTologData(ILogdogDataAdapter& logData)
{
    logData.put(getErrorStatus())
        .put(getVersionMajor())
        .put(getVersionMinor())
        .put(getVersionPatch())
        .put(getDcsdType())
        .put(getActualTouchData());
}

int VersionData::set(const uint8_t* raw_data)
{
    if (raw_data) {
        errorStatus_ = raw_data[0];
        versionMajor_ = raw_data[1];
        versionMinor_ = raw_data[2];
        versionPatch_ = raw_data[3];
        dcsdType_ = raw_data[4];
        actualTouchData_ = raw_data[5];
    }
    else {
        throw std::invalid_argument("setDcsdDataTrivialHeader raw_data=null");
    }
    return SET_SHIFT;
}

uint8_t VersionData::getErrorStatus() { return errorStatus_; }
uint8_t VersionData::getVersionMajor() { return versionMajor_; }
uint8_t VersionData::getVersionMinor() { return versionMinor_; }
uint8_t VersionData::getVersionPatch() { return versionPatch_; }
uint8_t VersionData::getDcsdType() { return dcsdType_; }
uint8_t VersionData::getActualTouchData() { return actualTouchData_; }

DcsdTwoMultiTouchElevenBits::DcsdTwoMultiTouchElevenBits(const DcsdEvent& event)
    : DcsdTouch(TWO_MULTI_TOUCH_ELEVEN_BITS_ID)
{
    updateWithDcsdEvent(event);
    const size_t dataSize = event.data.size();
    size_t shift = set(event.data.data(), dataSize);
    for (int i = 0; i < ITEMS; i++) {
        if (CC_LIKELY(shift < dataSize)) {
            DcsdDataTypeTouchElevenBits touch;
            try {
                size_t touch_shift = touch.set(&event.data[shift], dataSize);
                if (CC_LIKELY((UINTPTR_MAX - shift) > touch_shift)) {
                    shift += touch_shift;
                    arr_.emplace_back(new DcsdDataTypeTouchElevenBits{touch});
                }
                else {
                    log::MLOGW(log::id, log::DcsdTwoMultiTouchElevenBitsCtorTouchShiftIndexOOB);
                    LOGE("DcsdTwoMultiTouchElevenBits constructor. Touch shift index is OOB.");
                    break;
                }
            }
            catch (...) {
            }
        }
        else {
            log::MLOGW(log::id, log::DcsdTwoMultiTouchElevenBitsCtorShiftIndexOOB);
            LOGE("DcsdTwoMultiTouchElevenBits constructor. Shift index is OOB.");
            break;
        }
    }
}

DcsdFiveMultiTouchElevenBits::DcsdFiveMultiTouchElevenBits(const DcsdEvent& event,
                                                           DcsdProtocol proto = DCSD_PROTOCOL_V2P8)
    : DcsdTouch(FIVE_MULTI_TOUCH_ELEVEN_BITS_ID)
{
    updateWithDcsdEvent(event);
    const size_t dataSize = event.data.size();
    size_t shift = set(event.data.data(), dataSize);
    for (int i = 0; i < ITEMS; i++) {
        std::unique_ptr<DcsdDataTypeTouch> touch;
        if (proto == DCSD_PROTOCOL_V2P9) {
            touch = std::make_unique<DcsdDataTypeTouchElevenBitsV29>();
        }
        else if (proto == DCSD_PROTOCOL_V2P8) {
            touch = std::make_unique<DcsdDataTypeTouchElevenBits>();
        }
        else {
            throw std::invalid_argument(
                formatMsg("Incompatible DCSD protocol type for 5MT11Bit event: %u", proto));
        }
        if (CC_LIKELY(shift < dataSize)) {
            size_t touch_shift = touch->set(&event.data[shift], dataSize);
            if (CC_LIKELY((UINTPTR_MAX - shift) > touch_shift)) {
                shift += touch->set(&event.data[shift], dataSize);
                arr_.push_back(std::move(touch));
            }
            else {
                log::MLOGW(log::id, log::DcsdFiveMultiTouchElevenBitsCtorTouchShiftIndexOOB);
                LOGE("DcsdFiveMultiTouchElevenBits constructor. Touch shift index is OOB.");
                break;
            }
        }
        else {
            log::MLOGW(log::id, log::DcsdFiveMultiTouchElevenBitsCtorShiftIndexOOB);
            LOGE("DcsdFiveMultiTouchElevenBits constructor. Shift index is OOB.");
            break;
        }
    }
}

DcsdINTType::DcsdINTType(const DcsdEvent& event)
    : DcsdMessageObject(INT_TYPE_ID)
{
    updateWithDcsdEvent(event);
    set(event.data.data());
}

void DcsdINTType::writeTologData(ILogdogDataAdapter& logData) { logData.put(getINTType()); }

uint8_t DcsdINTType::getINTType() { return INTType_; }

int DcsdINTType::set(const uint8_t* raw_data)
{
    if (raw_data) {
        INTType_ = raw_data[0];
    }
    else {
        throw std::invalid_argument("setDcsdDataTrivialHeader raw_data=null");
    }
    return SET_SHIFT;
}

DcsdButtonControl::DcsdButtonControl(const DcsdEvent& event)
    : DcsdMessageObject(BUTTON_CTRL_ID)
{
    updateWithDcsdEvent(event);
    set(event.data.data());
}

void DcsdButtonControl::writeTologData(ILogdogDataAdapter& logData)
{
    logData.put(getBrowiseEnterButtonDown()).put(getScreenOffButtonDown()).put(getMuteButtonDown());
}

int DcsdButtonControl::set(const uint8_t* raw_data)
{
    if (raw_data) {
        browseEnterButtonDown_ = raw_data[0] & 0x01;
        screenOffButtonDown_ = raw_data[0] & 0x02;
        muteButtonDown_ = raw_data[0] & 0x04;
    }
    else {
        throw std::invalid_argument("setDcsdDataTrivialHeader raw_data=null");
    }
    return SET_SHIFT;
}

bool DcsdButtonControl::getBrowiseEnterButtonDown() { return browseEnterButtonDown_; }
bool DcsdButtonControl::getScreenOffButtonDown() { return screenOffButtonDown_; }
bool DcsdButtonControl::getMuteButtonDown() { return muteButtonDown_; }

DcsdKnobControl::DcsdKnobControl(const DcsdEvent& event)
    : DcsdMessageObject(KNOB_CTRL_ID)
{
    updateWithDcsdEvent(event);
    set(event.data.data());
}

void DcsdKnobControl::writeTologData(ILogdogDataAdapter& logData)
{
    logData.put(getVolumeValue())
        .put(getVolumeKnobDirection())
        .put(getTuneValue())
        .put(getTuneDirection());
}

int DcsdKnobControl::set(const uint8_t* raw_data)
{
    if (raw_data) {
        volumeValue_ = raw_data[0] & 0x3F;
        volumeDirection_ = static_cast<DcsdKnobDirection>((raw_data[0] & 0xC0) >> 6);
        tuneValue_ = raw_data[1] & 0x3F;
        tuneDirection_ = static_cast<DcsdKnobDirection>((raw_data[1] & 0xC0) >> 6);
    }
    else {
        throw std::invalid_argument("setDcsdDataTrivialHeader raw_data=null");
    }
    return SET_SHIFT;
}

uint8_t DcsdKnobControl::getVolumeValue() { return volumeValue_; }
DcsdKnobDirection DcsdKnobControl::getVolumeKnobDirection() { return volumeDirection_; }
uint8_t DcsdKnobControl::getTuneValue() { return tuneValue_; }
DcsdKnobDirection DcsdKnobControl::getTuneDirection() { return tuneDirection_; }

const DcsdTouch::TouchArray& DcsdTouch::getTouch() const { return arr_; }

void DcsdTouch::writeTologData(ILogdogDataAdapter& logData)
{
    logData.put(getMessageCounter()).put(getErrorStatus()).put(getGestureId());
    writeTouch(logData);
}

void DcsdTouch::writeTouch(ILogdogDataAdapter& log)
{
    for (const auto& touch : getTouch()) {
        log.put(touch->getCoordinates()->getTouchPresent());
        log.put(touch->getCoordinates()->getX());
        log.put(touch->getCoordinates()->getY());
        if (touch->getVelocity()) {
            log.put(touch->getVelocity()->getX());
            log.put(touch->getVelocity()->getY());
        }
    }
}

std::shared_ptr<DcsdMessageObject> DcsdParser::parse(const DcsdEvent& event) const
{
    std::shared_ptr<DcsdMessageObject> result = nullptr;
    std::exception_ptr ex_ptr;
    try {
        switch (event.id) {
        case TOUCH_LITE_ID:
            result = std::make_shared<DcsdTouchLite>(event);
            break;

        case TWO_MULTI_TOUCH_TEN_BITS_ID:
            result = std::make_shared<DcsdTwoMultiTouch>(event);
            break;

        case FIVE_MULTI_TOUCH_TEN_BITS_ID:
            result = std::make_shared<DcsdFiveMultiTouch>(event);
            break;

        case VERSION_DATA_ID:
            result = std::make_shared<VersionData>(event);
            break;

        case TWO_MULTI_TOUCH_ELEVEN_BITS_ID:
            result = std::make_shared<DcsdTwoMultiTouchElevenBits>(event);
            break;

        case FIVE_MULTI_TOUCH_ELEVEN_BITS_ID:
            result = std::make_shared<DcsdFiveMultiTouchElevenBits>(event, desc_->getProtocol());
            break;

        case INT_TYPE_ID:
            result = std::make_shared<DcsdINTType>(event);
            break;

        case BUTTON_CTRL_ID:
            result = std::make_shared<DcsdButtonControl>(event);
            break;

        case KNOB_CTRL_ID:
            result = std::make_shared<DcsdKnobControl>(event);
            break;

        default:
            result = std::shared_ptr<DcsdMessageObject>(nullptr);
        }
    }
    catch (...) {
        ex_ptr = std::current_exception();
    }
    try {
        if (ex_ptr) {
            std::rethrow_exception(ex_ptr);
        }
    }
    catch (const std::exception& e) {
        log::MLOGW(log::id, log::DcsdParserFailedToParseEvent, e.what());
        LOGE("%s", e.what());
    }

    return result;
}
