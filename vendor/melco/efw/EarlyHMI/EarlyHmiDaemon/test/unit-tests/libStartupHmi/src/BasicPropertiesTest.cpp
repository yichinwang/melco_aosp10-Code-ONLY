/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "BasicProperties.h"
#include "json/value.h"
#include <fstream>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

class BasicPropertiesTest : public ::testing::Test {
};

TEST_F(BasicPropertiesTest, basicPropertiesOverrideWith)
{
    BasicProperties properties, additionalProperties;
    properties.readFrom("{\"a\":1, \"b\":2}");
    additionalProperties.readFrom("{\"b\":3,\"c\":4}");
    properties.overrideWith(additionalProperties);
    EXPECT_EQ(1U, properties.getUIntParam("a", 0));
    EXPECT_EQ(3U, properties.getUIntParam("b", 0));
    EXPECT_EQ(4U, properties.getUIntParam("c", 0));
}

TEST_F(BasicPropertiesTest, basicPropertiesOverrideRecursively)
{
    BasicProperties properties, additionalProperties;
    properties.readFrom("{\"a\":1, \"r\":{\"b\":2}}");
    additionalProperties.readFrom("{\"r\":{\"b\":3},\"c\":4}");
    properties.overrideWith(additionalProperties);
    EXPECT_EQ(1U, properties.getUIntParam("a", 0));
    EXPECT_EQ(3U, properties.getCompoundParam<BasicProperties>("r")->getUIntParam("b", 0));
    EXPECT_EQ(4U, properties.getUIntParam("c", 0));
}

TEST_F(BasicPropertiesTest, basicPropertiesOverrideBySimple)
{
    BasicProperties properties, additionalProperties;
    properties.readFrom("{\"r\":{\"b\":2}}");
    additionalProperties.readFrom("{\"r\":7}");
    properties.overrideWith(additionalProperties);
    EXPECT_EQ(7U, properties.getUIntParam("r", 0));
}

TEST_F(BasicPropertiesTest, readFrom_GoodStream)
{
    BasicProperties properties;
    std::stringstream file("{\"a\":1}");
    properties.readFrom(file);
    EXPECT_EQ(1U, properties.getUIntParam("a", 0));
}

TEST_F(BasicPropertiesTest, readFrom_NotGoodStream)
{
    BasicProperties properties;
    std::ifstream file("");
    properties.readFrom(file);
    EXPECT_EQ(0U, properties.getUIntParam("a", 0));
}

TEST_F(BasicPropertiesTest, readFrom_NotGoodString)
{
    BasicProperties properties;
    std::string line;
    properties.readFrom(line);
    EXPECT_EQ(0U, properties.getUIntParam("a", 0));
}

TEST_F(BasicPropertiesTest, getUIntParam_Return100)
{
    BasicProperties properties;
    properties.readFrom("{\"textHeight\":100}");
    uint32_t defaultValue = 13;
    EXPECT_EQ(100U, properties.getUIntParam("textHeight", defaultValue));
}

TEST_F(BasicPropertiesTest, getUIntParam_ReturnDefaultValue)
{
    BasicProperties properties;
    properties.readFrom("{\"textHeight\":100}");
    uint32_t defaultValue = 13;
    EXPECT_EQ(defaultValue, properties.getUIntParam("textWidth", defaultValue));
}

TEST_F(BasicPropertiesTest, getUIntParam_ReturnDefaultValue2)
{
    BasicProperties properties;
    properties.readFrom("{\"titleFont\":\"The Font\"}");
    uint32_t defaultValue = 13;
    EXPECT_EQ(defaultValue, properties.getUIntParam("titleFont", defaultValue));
}

TEST_F(BasicPropertiesTest, getFloatParam_ReturnValue)
{
    BasicProperties properties;
    properties.readFrom("{\"textHeight\":100.8}");
    float defaultValue = 13;
    EXPECT_EQ((float)100.8, properties.getFloatParam("textHeight", defaultValue));
}

TEST_F(BasicPropertiesTest, getFloatParam_ReturnDefaultValue)
{
    BasicProperties properties;
    properties.readFrom("{\"titleFont\":\"The Font\"}");
    float defaultValue = 13;
    EXPECT_EQ(defaultValue, properties.getFloatParam("titleFont", defaultValue));
}

TEST_F(BasicPropertiesTest, getStringParam_ReturnCorrectString)
{
    BasicProperties properties;
    properties.readFrom("{\"textFont\":\"The Font\"}");
    std::string defaultValue = "defaultValue";
    EXPECT_EQ("The Font", properties.getStringParam("textFont", defaultValue));
}

TEST_F(BasicPropertiesTest, getStringParam_ReturnDefaultValue)
{
    BasicProperties properties;
    properties.readFrom("{\"textLineSpacing\": 7}");
    std::string defaultValue = "defaultValue";
    EXPECT_EQ(defaultValue, properties.getStringParam("textLineSpacing", defaultValue));
}

TEST_F(BasicPropertiesTest, basicPropertiesGetARGBColorParam)
{
    BasicProperties properties;
    properties.readFrom("{\"bgFillColor\": \"0x12345678\"}");
    uint32_t defaultValue = 13;
    EXPECT_EQ(0x12345678U, properties.getARGBColorParam("bgFillColor", defaultValue));
}

TEST_F(BasicPropertiesTest, basicPropertiesGetARGBColorParamOutOfRange1)
{
    BasicProperties properties;
    properties.readFrom("{\"textFont\": \"-1\"}");
    uint64_t defaultValue = 0xffffffff;
    EXPECT_EQ(defaultValue, properties.getARGBColorParam("textFont", defaultValue));
}

TEST_F(BasicPropertiesTest, basicPropertiesGetARGBColorParamOutOfRange2)
{
    BasicProperties properties;
    properties.readFrom("{\"textFont\": \"184467440737095516150\"}");
    uint64_t defaultValue = 0xff000000;
    EXPECT_EQ(defaultValue, properties.getARGBColorParam("textFont", defaultValue));
}

TEST_F(BasicPropertiesTest, basicPropertiesGetARGBColorParamUncorrect)
{
    BasicProperties properties;
    properties.readFrom("{\"textFont\":\"The Font\"}");
    uint32_t defaultValue = 0xff000000;
    EXPECT_EQ(defaultValue, properties.getARGBColorParam("textFont", defaultValue));
}

TEST_F(BasicPropertiesTest, basicPropertiesGetCompoundParam)
{
    BasicProperties properties;
    properties.readFrom("{\"text1\": {\"textName\": \"textname1\"}}");
    EXPECT_EQ("textname1", properties.getCompoundParam<BasicProperties>("text1")->getStringParam(
                               "textName", ""));
}

TEST_F(BasicPropertiesTest, basicProperties_ReadAllRealJsonProperties)
{
    BasicProperties properties;
    std::vector<std::string> v;

    {
        system("find $ANDROID_BUILD_TOP/vendor/melco/efw/EarlyHMI/content/assets/properties/"
               " -name \"*json\" > /tmp/listPaths.txt");
        std::ifstream inFile("/tmp/listPaths.txt");
        v.reserve(10);
        {
            std::string line;
            while (std::getline(inFile, line)) {
                v.push_back(line);
            }
        }
        system("rm -f /tmp/listPaths.txt");
    }

    ASSERT_FALSE(v.empty());
    for (auto& it : v) {
        ASSERT_FALSE(it.empty());
        std::ifstream ifs(it);
        properties.readFrom(ifs);
        EXPECT_TRUE(properties.isValid());
    }
}

}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com