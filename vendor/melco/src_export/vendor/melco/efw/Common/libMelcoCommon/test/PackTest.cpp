/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Pack.h"
#include "gtest/gtest.h"

#include <algorithm>
#include <utility>
#include <vector>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace common {

enum Enum8 : int8_t {
    enum8 = 2,
};

enum Enum32 : uint32_t {
    enum321 = 4,
    enum322 = 6,
};

enum class EnumClass16 : uint16_t {
    enumclass16 = 9,
};

struct TrivialStruct {
    float m_f;
    int m_i;
};

namespace custom {
struct CustomType {
    CustomType()
        : m_c1(0)
        , m_c2(0)
        , m_c3(0)
    {
    }

    CustomType(uint8_t c1, uint8_t c2, uint8_t c3)
        : m_c1(c1)
        , m_c2(c2)
        , m_c3(c3)
    {
    }

    uint8_t m_c1;
    uint8_t m_c2;
    uint8_t m_c3;
};

std::vector<uint8_t> toByteArray(const CustomType& t)
{
    std::vector<uint8_t> result;
    result.push_back(t.m_c1);
    result.push_back(t.m_c2);
    result.push_back(t.m_c3);
    return result;
}

std::size_t fromByteArray(const std::vector<uint8_t>& data, CustomType& t)
{
    auto i = data.begin();
    t.m_c1 = *i++;
    t.m_c2 = *i++;
    t.m_c3 = *i++;
    return sizeof(uint8_t) * 3;
}
}  // namespace custom

TEST(PackTest, packUnpack)
{
    uint8_t inA = 7;
    uint16_t inB = 9;
    int32_t inC = -5;
    bool inD = true;
    Enum8 inE = enum8;
    Enum32 inF = enum321;
    EnumClass16 inG = EnumClass16::enumclass16;
    std::vector<uint8_t> inH = {9, 8, 7, 6, 5};
    std::pair<Enum32, bool> inI = std::make_pair(enum322, false);
    std::pair<uint8_t, uint8_t> inJ = std::make_pair(1, 2);

    std::pair<Enum32, custom::CustomType> inelemA =
        std::make_pair(enum322, custom::CustomType{1, 2, 3});
    std::pair<Enum32, custom::CustomType> inelemB =
        std::make_pair(enum321, custom::CustomType{4, 5, 6});
    std::pair<Enum32, custom::CustomType> inelemC =
        std::make_pair(enum322, custom::CustomType{7, 8, 9});
    std::pair<Enum32, custom::CustomType> inelemD =
        std::make_pair(enum321, custom::CustomType{10, 11, 12});
    std::vector<std::pair<Enum32, custom::CustomType>> inK = {inelemA, inelemB, inelemC, inelemD};

    custom::CustomType inL = {3, 4, 5};

    float inM = 42.42;
    double inN = 21.21;
    TrivialStruct inO = {21.7, 3};

    std::string inP = "hello, pack test";

    std::vector<uint8_t> d =
        pack(inA, inB, inC, inD, inE, inF, inG, inH, inI, inJ, inK, inL, inM, inN, inO, inP);

    uint8_t outA = 0;
    uint16_t outB = 0;
    int32_t outC = 0;
    bool outD = false;
    Enum8 outE = enum8;
    Enum32 outF = enum321;
    EnumClass16 outG = EnumClass16::enumclass16;
    std::vector<uint8_t> outH;
    std::pair<Enum32, bool> outI = std::make_pair(enum321, true);
    std::pair<uint8_t, uint8_t> outJ = std::make_pair(2, 1);
    std::vector<std::pair<Enum32, custom::CustomType>> outK;
    custom::CustomType outL = {5, 4, 3};
    float outM = 0.0;
    double outN = 0.0;
    TrivialStruct outO = {3.1, 21};
    std::string outP;

    auto i = unpack(d, outA, outB, outC, outD, outE, outF, outG, outH, outI, outJ, outK, outL, outM,
                    outN, outO, outP);

    EXPECT_EQ(i, d.end());

    EXPECT_EQ(inA, outA);
    EXPECT_EQ(inB, outB);
    EXPECT_EQ(inC, outC);
    EXPECT_EQ(inD, outD);
    EXPECT_EQ(inE, outE);
    EXPECT_EQ(inF, outF);
    EXPECT_EQ(inG, outG);
    EXPECT_EQ(true, std::equal(inH.begin(), inH.end(), outH.begin()));
    EXPECT_EQ(inI, outI);
    EXPECT_EQ(inJ, outJ);

    EXPECT_EQ(inK.size(), outK.size());
    for (std::size_t i = 0; i < outK.size(); ++i) {
        EXPECT_EQ(inK[i].first, outK[i].first);
        EXPECT_EQ(inK[i].second.m_c1, outK[i].second.m_c1);
        EXPECT_EQ(inK[i].second.m_c2, outK[i].second.m_c2);
        EXPECT_EQ(inK[i].second.m_c3, outK[i].second.m_c3);
    }
    EXPECT_EQ(inL.m_c1, outL.m_c1);
    EXPECT_EQ(inL.m_c2, outL.m_c2);
    EXPECT_EQ(inL.m_c3, outL.m_c3);
    EXPECT_FLOAT_EQ(inM, outM);
    EXPECT_DOUBLE_EQ(inN, outN);
    EXPECT_FLOAT_EQ(inO.m_f, outO.m_f);
    EXPECT_EQ(inO.m_i, outO.m_i);
    EXPECT_EQ(inP, outP);
}

}  // namespace common
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
