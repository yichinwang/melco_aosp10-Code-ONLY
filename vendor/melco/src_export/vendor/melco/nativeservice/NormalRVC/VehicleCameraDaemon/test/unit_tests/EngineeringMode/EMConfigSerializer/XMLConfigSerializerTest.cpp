/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EngineeringMode/EMConfigSerializer/XMLConfigSerializer.h"
#include "EngineeringMode/EMConfigSerializer/Export/MockIConfigExporter.h"
#include "EngineeringMode/EMConfigSerializer/Import/MockIConfigImporter.h"
#include "gtest/gtest.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using ::testing::_;
using testing::Return;

class XMLConfigSerializerTest : public ::testing::Test {
protected:
    MockIConfigImporter<ConfigData> mMockIInternalCfgImporter;
    MockIConfigImporter<ConfigData> mMockIExternalCfgImporter;
    MockIConfigImporter<CurrentConfigData> mMockIDefaultCfgImporter;
    MockIConfigExporter<ConfigData> mMockIInternalCfgExporter;
    MockIConfigExporter<ConfigData> mMockIExternalCfgExporter;
    MockIConfigExporter<CurrentConfigData> mMockIDefaultCfgExporter;
    XMLConfigSerializer mXMLConfigSerializer{mMockIInternalCfgImporter, mMockIExternalCfgImporter,
                                             mMockIDefaultCfgImporter,  mMockIInternalCfgExporter,
                                             mMockIExternalCfgExporter, mMockIDefaultCfgExporter};
};

TEST_F(XMLConfigSerializerTest, exportConfig)
{
    ConfigData configData;
    bool isExternal{true};
    EXPECT_CALL(mMockIExternalCfgExporter, exportConfig(_)).WillOnce(Return(true));
    EXPECT_TRUE(mXMLConfigSerializer.exportConfig(configData, isExternal));
    isExternal = false;
    EXPECT_CALL(mMockIInternalCfgExporter, exportConfig(_)).WillOnce(Return(false));
    EXPECT_FALSE(mXMLConfigSerializer.exportConfig(configData, isExternal));
}

TEST_F(XMLConfigSerializerTest, importConfig)
{
    ConfigData configData;
    bool isExternal{true};
    EXPECT_CALL(mMockIExternalCfgImporter, importConfig(_)).WillOnce(Return(true));
    EXPECT_TRUE(mXMLConfigSerializer.importConfig(configData, isExternal));
    isExternal = false;
    EXPECT_CALL(mMockIInternalCfgImporter, importConfig(_)).WillOnce(Return(false));
    EXPECT_FALSE(mXMLConfigSerializer.importConfig(configData, isExternal));
}

TEST_F(XMLConfigSerializerTest, exportCurrentConfig)
{
    CurrentConfigData curCfgData;
    EXPECT_CALL(mMockIDefaultCfgExporter, exportConfig(_)).WillOnce(Return(true));
    EXPECT_TRUE(mXMLConfigSerializer.exportCurrentConfig(curCfgData));
}

TEST_F(XMLConfigSerializerTest, importCurrentConfig)
{
    CurrentConfigData curCfgData;
    EXPECT_CALL(mMockIDefaultCfgImporter, importConfig(_)).WillOnce(Return(true));
    EXPECT_TRUE(mXMLConfigSerializer.importCurrentConfig(curCfgData));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
