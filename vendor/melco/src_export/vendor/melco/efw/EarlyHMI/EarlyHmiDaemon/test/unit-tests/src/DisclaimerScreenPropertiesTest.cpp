/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DisclaimerScreenProperties.h"
#include "BasicProperties.h"
#include <gtest/gtest.h>
#include <sstream>
#include <string>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace impl {

TEST(Early_HMI_Daemon_Disclaimer_screen_properties, testGetBgFillColor)
{
    BasicProperties basicProperties;
    DisclaimerScreenProperties disclmProp(basicProperties);
    disclmProp.readFrom("{\"bgFillColor\": \"0x12345678\"}");
    ASSERT_EQ(0x12345678U, disclmProp.getBgFillColor());
}

TEST(Early_HMI_Daemon_Disclaimer_screen_properties, testGetBgFillColorDefault)
{
    BasicProperties basicProperties;
    DisclaimerScreenProperties disclmProp(basicProperties);
    ASSERT_EQ(0xff000000U, disclmProp.getBgFillColor());
}

TEST(Early_HMI_Daemon_Disclaimer_screen_properties, testGetBgImageX)
{
    BasicProperties basicProperties;
    DisclaimerScreenProperties disclmProp(basicProperties);
    disclmProp.readFrom("{\"bgImageX\": 10}");
    ASSERT_EQ(10U, disclmProp.getBgImageX());
}

TEST(Early_HMI_Daemon_Disclaimer_screen_properties, testGetBgImageXDefault)
{
    BasicProperties basicProperties;
    DisclaimerScreenProperties disclmProp(basicProperties);
    ASSERT_EQ(0U, disclmProp.getBgImageX());
}

TEST(Early_HMI_Daemon_Disclaimer_screen_properties, testGetBgImageY)
{
    BasicProperties basicProperties;
    DisclaimerScreenProperties disclmProp(basicProperties);
    disclmProp.readFrom("{\"bgImageY\": 10}");
    ASSERT_EQ(10U, disclmProp.getBgImageY());
}

TEST(Early_HMI_Daemon_Disclaimer_screen_properties, testGetBgImageYDefault)
{
    BasicProperties basicProperties;
    DisclaimerScreenProperties disclmProp(basicProperties);
    ASSERT_EQ(0U, disclmProp.getBgImageY());
}

TEST(Early_HMI_Daemon_Disclaimer_screen_properties, testGetLogoImageX)
{
    BasicProperties basicProperties;
    DisclaimerScreenProperties disclmProp(basicProperties);
    disclmProp.readFrom("{\"logoImageX\": 10}");
    ASSERT_EQ(10U, disclmProp.getLogoImageX());
}

TEST(Early_HMI_Daemon_Disclaimer_screen_properties, testGetLogoImageXDefault)
{
    BasicProperties basicProperties;
    DisclaimerScreenProperties disclmProp(basicProperties);
    ASSERT_EQ(0U, disclmProp.getLogoImageX());
}

TEST(Early_HMI_Daemon_Disclaimer_screen_properties, getLogoImageY)
{
    BasicProperties basicProperties;
    DisclaimerScreenProperties disclmProp(basicProperties);
    disclmProp.readFrom("{\"logoImageY\": 10}");
    ASSERT_EQ(10U, disclmProp.getLogoImageY());
}

TEST(Early_HMI_Daemon_Disclaimer_screen_properties, testGetLogoImageYDefault)
{
    BasicProperties basicProperties;
    DisclaimerScreenProperties disclmProp(basicProperties);
    ASSERT_EQ(0U, disclmProp.getLogoImageY());
}

TEST(Early_HMI_Daemon_Disclaimer_screen_properties, testGetTitle)
{
    BasicProperties basicProperties;
    DisclaimerScreenProperties disclmProp(basicProperties);
    disclmProp.readFrom("{\"title\": {\"textName\": \"theTitle\"}}");
    ASSERT_EQ("theTitle", disclmProp.getTitle()->getTextName());
}

TEST(Early_HMI_Daemon_Disclaimer_screen_properties, testGetText1)
{
    BasicProperties basicProperties;
    DisclaimerScreenProperties disclmProp(basicProperties);
    disclmProp.readFrom("{\"text1\": {\"textName\": \"theText\"}}");
    ASSERT_EQ("theText", disclmProp.getText1()->getTextName());
}

TEST(Early_HMI_Daemon_Disclaimer_screen_properties, testGetText2)
{
    BasicProperties basicProperties;
    DisclaimerScreenProperties disclmProp(basicProperties);
    disclmProp.readFrom("{\"text2\": {\"textName\": \"theText\"}}");
    ASSERT_EQ("theText", disclmProp.getText2()->getTextName());
}

TEST(Early_HMI_Daemon_Disclaimer_screen_properties, testGetText3)
{
    BasicProperties basicProperties;
    DisclaimerScreenProperties disclmProp(basicProperties);
    disclmProp.readFrom("{\"text3\": {\"textName\": \"theText\"}}");
    ASSERT_EQ("theText", disclmProp.getText3()->getTextName());
}

TEST(Early_HMI_Daemon_Disclaimer_screen_properties, testGetAcceptText)
{
    BasicProperties basicProperties;
    DisclaimerScreenProperties disclmProp(basicProperties);
    disclmProp.readFrom("{\"acceptText\": {\"textName\": \"theAcceptText\"}}");
    ASSERT_EQ("theAcceptText", disclmProp.getAcceptText()->getTextName());
}

TEST(Early_HMI_Daemon_Disclaimer_screen_properties, testGetAcceptPushedText)
{
    BasicProperties basicProperties;
    DisclaimerScreenProperties disclmProp(basicProperties);
    disclmProp.readFrom("{\"acceptPushedText\": {\"textName\": \"theAcceptText\"}}");
    ASSERT_EQ("theAcceptText", disclmProp.getAcceptPushedText()->getTextName());
}

TEST(Early_HMI_Daemon_Disclaimer_screen_properties, testGetLoadingText)
{
    BasicProperties basicProperties;
    DisclaimerScreenProperties disclmProp(basicProperties);
    disclmProp.readFrom("{\"loadingText\": {\"textName\": \"theLoadingText\"}}");
    ASSERT_EQ("theLoadingText", disclmProp.getLoadingText()->getTextName());
}

TEST(Early_HMI_Daemon_Disclaimer_screen_properties, testGetTextLineSpacing)
{
    BasicProperties basicProperties;
    DisclaimerScreenProperties disclmProp(basicProperties);
    disclmProp.readFrom("{\"textLineSpacing\": 10.5}");
    ASSERT_EQ(10.5F, disclmProp.getTextLineSpacing());
}

}  // namespace impl
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
