/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TbonValidation.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

TEST(TbonValidationTest, validateTbonTypes_different_sizes)
{
    const std::vector<TbonParameter> data1{
        {TbonParamType::BOOL, {}},
    };
    const std::vector<TbonParamType> data2{
        TbonParamType::BOOL,
        TbonParamType::UINT16,
    };

    EXPECT_FALSE(validateTbonTypes(data1, data2));
}

TEST(TbonValidationTest, validateTbonTypes_different_types)
{
    const std::vector<TbonParameter> data1{
        {TbonParamType::BOOL, {}},
        {TbonParamType::OBJECT, {}},
    };
    const std::vector<TbonParamType> data2{
        TbonParamType::BOOL,
        TbonParamType::UINT16,
    };

    EXPECT_FALSE(validateTbonTypes(data1, data2));
}

TEST(TbonValidationTest, validateTbonTypes)
{
    const std::vector<TbonParameter> data1{
        {TbonParamType::BOOL, {}},
        {TbonParamType::UINT16, {}},
    };
    const std::vector<TbonParamType> data2{
        TbonParamType::BOOL,
        TbonParamType::UINT16,
    };

    EXPECT_TRUE(validateTbonTypes(data1, data2));
}

TEST(TbonValidationTest, validateTbonTypes_InvalidTypes)
{
    const std::vector<TbonParameter> data1{
        {TbonParamType::BOOL, {}},
        {TbonParamType::BOOL, {}},
    };
    const std::vector<TbonParamType> data2{
        TbonParamType::UINT16,
        TbonParamType::UINT16,
    };

    EXPECT_FALSE(validateTbonTypes(data1, data2));
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
