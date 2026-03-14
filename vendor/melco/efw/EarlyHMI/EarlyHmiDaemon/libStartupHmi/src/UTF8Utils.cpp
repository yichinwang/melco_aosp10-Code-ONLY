/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "UTF8Utils.h"
#include "OperationOverflow.h"
#include <codecvt>
#include <locale>

namespace overflow = com::mitsubishielectric::ahu::earlyhmi::lib::overflow;

namespace UTF8Utils {
static bool utf8_byte_is_valid(uint8_t c) { return c < 0xF5 && (c & 0xFE) != 0xC0; }
static bool utf8_byte_is_continuation(uint8_t c) { return (c & 0xC0) == 0x80; }
static bool utf8_byte_is_leading_byte(uint8_t c)
{
    return utf8_byte_is_valid(c) && !utf8_byte_is_continuation(c);
}

static inline int32_t LeftShift(int32_t value, int32_t shift)
{
    int32_t res = 0;
    overflow::isLShift((int32_t)value, (int32_t)shift, res);
    return (int32_t)res;
}

UniChar ToUnichar(const char utf8[])
{
    auto p = (const uint8_t*)utf8;
    int c = *p;
    int hic = c << 24;

    if (!utf8_byte_is_leading_byte(c))
        return -1;

    if (hic < 0) {
        uint32_t mask = (uint32_t)~0x3F;
        overflow::isLShift(hic, 1, hic);
        do {
            c = LeftShift(c, 6) | (*++p & 0x3F);
            mask <<= 5;
        } while ((hic = LeftShift(hic, 1)) < 0);
        c &= ~mask;
    }
    return c;
}

UniChar NextUnichar(const char** ptr)
{
    const uint8_t* p = (const uint8_t*)*ptr;
    int c = *p;
    int hic = c << 24;

    if (!utf8_byte_is_leading_byte(c))
        return -1;

    if (hic < 0) {
        uint32_t mask = (uint32_t)~0x3F;
        hic = LeftShift(hic, 1);
        do {
            c = LeftShift(c, 6) | (*++p & 0x3F);
            mask <<= 5;
        } while ((hic = LeftShift(hic, 1)) < 0);
        c &= ~mask;
    }
    *ptr = ((const char*)(p)) + 1;
    return c;
}

// Converts a UTF-8 encoded string to upper case
std::string UTF8ToUpper(std::string const& s)
{
    std::wstring_convert<std::codecvt_utf8<wchar_t>> conv;
    std::locale const utf8("en_US.UTF-8");

    auto ss = conv.from_bytes(s);
    for (auto& c : ss) {
        c = std::toupper(c, utf8);
    }
    return conv.to_bytes(ss);
}
};  // namespace UTF8Utils
