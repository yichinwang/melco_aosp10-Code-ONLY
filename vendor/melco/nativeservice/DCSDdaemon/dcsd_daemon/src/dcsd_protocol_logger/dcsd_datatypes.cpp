/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "dcsd_datatypes.h"
#include "DcsdLog.h"
#include "dcsd_helpers.h"
#include "debug_logger.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsd_daemon {

enum PAYLOAD_OFFSET {
    OFFSET_COORDINATES = 0x03,
    OFFSET_HEADER = 0x03,
    OFFSET_VELOCITY = 0x04,
    OFFSET_TOUCH_V28 = 0x07,
    OFFSET_TOUCH_V29 = 0x04,
};

DcsdBaseDataType::~DcsdBaseDataType() = default;

DcsdDataTypeCoordinates::DcsdDataTypeCoordinates()
    : DcsdBaseDataType(OFFSET_COORDINATES)
    , touchPresent_{false}
    , x_{}
    , y_{}
{
}

size_t DcsdDataTypeCoordinates::set(const uint8_t* raw_data, size_t size)
{
    (void)size;
    if (raw_data) {
        touchPresent_ = raw_data[0] & 0x01;
        x_ = static_cast<uint16_t>(((raw_data[0] & 0xf0) << 2) | (raw_data[1] & 0x3f));
        y_ = static_cast<uint16_t>(((raw_data[1] & 0xc0) << 2) | raw_data[2]);
    }
    else {
        throw std::invalid_argument("setCoordinates raw_data=null");
    }
    return getShift();
}

uint16_t DcsdDataTypeCoordinates::getX() const { return x_; }

uint16_t DcsdDataTypeCoordinates::getY() const { return y_; }

bool DcsdDataTypeCoordinates::getTouchPresent() const { return touchPresent_; }

size_t DcsdDataTypeCoordinatesElevenBit::set(const uint8_t* raw_data, size_t size)
{
    (void)size;
    if (raw_data) {
        touchPresent_ = raw_data[0] & 0x01;
        x_ = static_cast<uint16_t>(((raw_data[0] & 0xfc) << 3) | (raw_data[1] & 0x1f));
        y_ = static_cast<uint16_t>(((raw_data[1] & 0xe0) << 3) | (raw_data[2] & 0xff));
    }
    else {
        throw std::invalid_argument("setCoordinates11 raw_data=null");
    }
    return getShift();
}

size_t DcsdDataTypeCoordinatesElevenBitV29::set(const uint8_t* raw_data, size_t size)
{
    (void)size;
    if (raw_data) {
        touchPresent_ = raw_data[1] & 0x80;
        x_ = raw_data[0] | static_cast<uint16_t>((raw_data[1] & 0x07) << 8);
        y_ = raw_data[2] | static_cast<uint16_t>((raw_data[3] & 0x07) << 8);
    }
    else {
        throw std::invalid_argument("setCoordinates11v29 raw_data=null");
    }
    return getShift();
}

DcsdDataTypeVelocity::DcsdDataTypeVelocity()
    : DcsdBaseDataType(OFFSET_VELOCITY)
    , x_{}
    , y_{}
{
}

size_t DcsdDataTypeVelocity::set(const uint8_t* raw_data, size_t size)
{
    (void)size;
    if (raw_data) {
        x_ = static_cast<uint16_t>((raw_data[0] << 8) | raw_data[1]);
        y_ = static_cast<uint16_t>((raw_data[2] << 8) | raw_data[3]);
    }
    else {
        throw std::invalid_argument("setVelocity raw_data=null");
    }
    return getShift();
}

uint16_t DcsdDataTypeVelocity::getX() const { return x_; }

uint16_t DcsdDataTypeVelocity::getY() const { return y_; }

DcsdDataTypeTouchTenBits::DcsdDataTypeTouchTenBits()
    : DcsdDataTypeTouch(OFFSET_TOUCH_V28)
{
}

DcsdDataTypeTouchTenBits::DcsdDataTypeTouchTenBits(const DcsdDataTypeCoordinates& coord)
    : DcsdDataTypeTouch{OFFSET_TOUCH_V28}
    , coordinates_{coord}
    , velocity_{}
{
}

size_t DcsdDataTypeTouchTenBits::set(const uint8_t* raw_data, size_t size)
{
    if (raw_data) {
        size_t shift = coordinates_.set(raw_data, size);
        if (CC_LIKELY(shift < size)) {
            velocity_.set(&raw_data[shift], size);
        }
        else {
            log::MLOGW(log::id, log::DcsdDataTypeTouchTenBitsSetShiftIndexOOB);
            LOGE("DcsdDataTypeTouchTenBits set. Shift index is OOB.");
        }
    }
    else {
        throw std::invalid_argument("setTouch raw_data=null");
    }
    return getShift();
}

const DcsdDataTypeVelocity* DcsdDataTypeTouchTenBits::getVelocity() const noexcept
{
    return &velocity_;
}

const DcsdDataTypeCoordinates* DcsdDataTypeTouchTenBits::getCoordinates() const
{
    return &coordinates_;
}

DcsdDataTypeTouchTenBitsLite::DcsdDataTypeTouchTenBitsLite()
    : DcsdDataTypeTouch(OFFSET_TOUCH_V28)
{
}

DcsdDataTypeTouchTenBitsLite::DcsdDataTypeTouchTenBitsLite(const DcsdDataTypeCoordinates& coord)
    : DcsdDataTypeTouch{OFFSET_TOUCH_V28}
    , coordinates_{coord}
{
}

size_t DcsdDataTypeTouchTenBitsLite::set(const uint8_t* raw_data, size_t size)
{
    (void)size;
    if (raw_data) {
        coordinates_.set(raw_data, size);
    }
    else {
        throw std::invalid_argument("setTouch raw_data=null");
    }
    return getShift();
}

const DcsdDataTypeVelocity* DcsdDataTypeTouchTenBitsLite::getVelocity() const noexcept
{
    return nullptr;
}

const DcsdDataTypeCoordinates* DcsdDataTypeTouchTenBitsLite::getCoordinates() const
{
    return &coordinates_;
}

DcsdDataTypeTouchElevenBits::DcsdDataTypeTouchElevenBits()
    : DcsdDataTypeTouch(OFFSET_TOUCH_V28)
{
}

size_t DcsdDataTypeTouchElevenBits::set(const uint8_t* raw_data, size_t size)
{
    if (raw_data) {
        size_t shift = coordinates_.set(raw_data, size);
        if (CC_LIKELY(shift < size)) {
            velocity_.set(&raw_data[shift], size);
        }
        else {
            log::MLOGW(log::id, log::DcsdDataTypeTouchElevenBitsSetShiftIndexOOB);
            LOGE("DcsdDataTypeTouchElevenBits set. Shift index is OOB.");
        }
    }
    else {
        throw std::invalid_argument("setTouch11 raw_data=null");
    }
    return getShift();
}

const DcsdDataTypeCoordinates* DcsdDataTypeTouchElevenBits::getCoordinates() const
{
    return &coordinates_;
}

const DcsdDataTypeVelocity* DcsdDataTypeTouchElevenBits::getVelocity() const noexcept
{
    return &velocity_;
}

DcsdDataTypeTouchElevenBitsV29::DcsdDataTypeTouchElevenBitsV29()
    : DcsdDataTypeTouch(OFFSET_TOUCH_V29)
{
}

size_t DcsdDataTypeTouchElevenBitsV29::set(const uint8_t* raw_data, size_t size)
{
    (void)size;
    if (raw_data) {
        auto coordOffset = coordinates_.set(raw_data, size);
        (void)coordOffset;
    }
    else {
        throw std::invalid_argument("setTouch11 raw_data=null");
    }
    return getShift();
}

const DcsdDataTypeCoordinates* DcsdDataTypeTouchElevenBitsV29::getCoordinates() const
{
    return &coordinates_;
}

const DcsdDataTypeVelocity* DcsdDataTypeTouchElevenBitsV29::getVelocity() const noexcept
{
    return nullptr;
}

DcsdDataTrivialHeader::DcsdDataTrivialHeader()
    : DcsdBaseDataType(OFFSET_HEADER)
    , messageCounter_{}
    , errorStatus_{}
    , gestureId_{}
{
}

size_t DcsdDataTrivialHeader::set(const uint8_t* raw_data, size_t size)
{
    (void)size;
    if (raw_data) {
        messageCounter_ = raw_data[0];
        errorStatus_ = raw_data[1];
        gestureId_ = raw_data[2];
    }
    else {
        throw std::invalid_argument("setDcsdDataTrivialHeader raw_data=null");
    }
    return getShift();
}

uint8_t DcsdDataTrivialHeader::getMessageCounter() const { return messageCounter_; }

uint8_t DcsdDataTrivialHeader::getErrorStatus() const { return errorStatus_; }

uint8_t DcsdDataTrivialHeader::getGestureId() const { return gestureId_; }

}  // namespace dcsd_daemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
