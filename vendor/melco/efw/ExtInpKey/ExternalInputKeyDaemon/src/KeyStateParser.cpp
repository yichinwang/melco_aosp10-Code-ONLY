/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "KeyStateParser.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {
namespace impl {

HuKeyStateParser::HuKeyStateParser(KeyUniqueId key, uint8_t byte, uint8_t bit)
    : KeyStateParser(key)
    , mByte(byte)
    , mBit(bit)
{
}

auto HuKeyStateParser::parse(const std::vector<uint8_t>& keysState) -> KeyStateData
{
    KeyState keyState = KeyState::Released;
    if (mByte < keysState.size()) {
        bool pressed = (keysState[mByte] >> mBit) & 0x01;  // get single bit value
        keyState = pressed ? KeyState::Pressed : KeyState::Released;
    }
    return {keyState, 0};
}

CanKeyStateParser::CanKeyStateParser(KeyUniqueId key, uint8_t byte, uint8_t bit)
    : KeyStateParser(key)
    , mByte(byte)
    , mBit(bit)
{
}

auto CanKeyStateParser::parse(const std::vector<uint8_t>& keysState) -> KeyStateData
{
    static KeyState stateMap[] = {KeyState::Released, KeyState::Pressed, KeyState::Unknown,
                                  KeyState::Unknown};

    KeyState keyState = KeyState::Released;
    if (mByte < keysState.size()) {
        auto canKeyState = CanKeyState((keysState[mByte] >> mBit) & 0x03);  // get two-bit value
        keyState = stateMap[canKeyState];
    }
    return {keyState, 0};
}

KnobStateParser::KnobStateParser(KeyUniqueId key, uint8_t byte)
    : KeyStateParser(key)
    , mByte(byte)
{
}

auto KnobStateParser::parse(const std::vector<uint8_t>& keysState) -> KeyStateData
{
    static KeyState keyStateMap[] = {KeyState::Unknown, KeyState::Turned, KeyState::Turned,
                                     KeyState::Unknown};

    KeyState keyState = KeyState::Released;
    int knobTurnValue = 0;
    if (mByte < keysState.size()) {
        auto knobState = KnobState(keysState[mByte] >> 6);  // get highest two bits
        knobTurnValue = keysState[mByte] & ~(0x03 << 6);    // remove highest two bits
        if (knobState == Decrement) {
            knobTurnValue = -knobTurnValue;
        }
        keyState = keyStateMap[knobState];
    }
    return {keyState, knobTurnValue};
}

}  // namespace impl
}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
