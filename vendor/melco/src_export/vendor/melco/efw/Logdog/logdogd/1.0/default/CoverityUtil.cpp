/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <limits>

#include "CoverityUtil.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {
namespace coverity {

unsigned int summUInt_s(const unsigned int lhs, const unsigned int rhs)
{
    unsigned int res = lhs;
    if ((std::numeric_limits<unsigned int>::max() == res) ||
         (std::numeric_limits<unsigned int>::max() - rhs <= res)) {
        res = std::numeric_limits<unsigned int>::max();
    } else {
        res += rhs;
    }
    return res;
}

unsigned int subUInt_s(const unsigned int lhs, const unsigned int rhs)
{
    unsigned int res = lhs;
    if (res <= rhs) {
        res = 0U;
    } else {
        res -= rhs;
    }
    return res;
}

unsigned char xorUChar_s(const unsigned char lhs, const unsigned int rhs)
{
    unsigned char res = lhs;
    const unsigned int tmpRes = (static_cast<unsigned int>(lhs) ^ rhs)
        & std::numeric_limits<unsigned char>::max();

    if (tmpRes >= std::numeric_limits<unsigned char>::max()) {
        res = std::numeric_limits<unsigned char>::max();
    } else {
        res = static_cast<unsigned char>(tmpRes);
    }
    return res;
}

std::string::size_type summStringSizeType_s(
    const std::string::size_type lhs, const std::string::size_type rhs)
{
    std::string::size_type res = lhs;
    if ((std::numeric_limits<std::string::size_type>::max() == res) ||
         (std::numeric_limits<std::string::size_type>::max() - rhs <= res)) {
        res = std::numeric_limits<std::string::size_type>::max();
    } else {
        res += rhs;
    }
    return res;
}

int summInt_s(const int lhs, const int rhs)
{
    int res = lhs;
    if ((lhs < 0) && (rhs < 0)) {
        if ((std::numeric_limits<int>::min() == res) ||
             (std::numeric_limits<int>::min() - rhs >= res)) {
            res = std::numeric_limits<int>::min();
        } else {
            res += rhs;
        }
    } else if ((lhs > 0) && (rhs > 0)) {
        if ((std::numeric_limits<int>::max() == res) ||
             (std::numeric_limits<int>::max() - rhs <= res)) {
            res = std::numeric_limits<int>::max();
        } else {
            res += rhs;
        }
    } else {
        res += rhs;
    }
    return res;
}

}
}
}
}
