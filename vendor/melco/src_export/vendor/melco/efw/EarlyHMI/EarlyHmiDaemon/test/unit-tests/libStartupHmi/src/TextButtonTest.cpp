/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TextButton.h"
#include "ComponentTypes.h"
#include "ExternalEvent.h"
#include "TouchEvent.h"
#include "VehicleConfigReader.h"
#include <cutils/properties.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace test {

using ahu::vehicleconfig::impl::VehicleConfigReader;
using earlyhmi::lib::AssetProvider;
using earlyhmi::lib::ComponentTypes;
using earlyhmi::lib::Event;
using earlyhmi::lib::ExternalEvent;
using earlyhmi::lib::TextButton;
using earlyhmi::lib::TextProperties;
using earlyhmi::lib::TouchEvent;

static const std::string ASSETS_ROOT = "/tmp/hmiassets";

static const std::string FONT_PATH = ASSETS_ROOT + "/fonts/default/default/default";
static const std::string IMAGE_PATH = ASSETS_ROOT + "/images/default/default/default";
static const std::string STRINGS_PATH = ASSETS_ROOT + "/strings/default/default/default";

static const std::string BUTTON_IMAGE = "Test.png";
static const std::string BUTTON__PRESSED_IMAGE = "PressedTest.png";
static const std::string BUTTON_TEXT = "Test.txt";
static const std::string BUTTON_FONT = "Test.ttf";

static const int POSITION_X = 123;
static const int POSITION_Y = 321;
static const int VISIBLE_FLAG = true;
static const unsigned int ID = 777;

static const std::string TEXT_JSON =
    "{\"textName\":\"" + BUTTON_TEXT + "\"," + "\"fontName\":\"" + BUTTON_FONT + "\"," +
    "\"x\":123,\"y\":321,\"fontSize\":5.5,\"textColor\":\"0x12345678\"}";
static const std::string PRESSED_TEXT_JSON =
    "{\"textName\":\"" + BUTTON_TEXT + "\"," + "\"fontName\":\"" + BUTTON_FONT + "\"," +
    "\"x\":123,\"y\":321,\"fontSize\":5.5,\"textColor\":\"0x87654321\"}";

TEST(libStartupHMI, testMakeTextButton)
{
    // prepare build environment
    AssetProvider::getInstance().setBaseDir(ASSETS_ROOT);
    ::com::mitsubishielectric::ahu::vehicleconfig::impl::VehicleConfigReader::setReaderEnabled(
        true);

    system(("mkdir -p " + FONT_PATH).c_str());
    system(("mkdir -p " + IMAGE_PATH).c_str());
    system(("mkdir -p " + STRINGS_PATH).c_str());

    system(("touch " + FONT_PATH + "/" + BUTTON_FONT).c_str());
    system(("touch " + STRINGS_PATH + "/" + BUTTON_TEXT).c_str());
    system(("touch " + IMAGE_PATH + "/" + BUTTON_IMAGE).c_str());
    system(("touch " + IMAGE_PATH + "/" + BUTTON__PRESSED_IMAGE).c_str());

    TextProperties normalText, pressedText;
    normalText.readFrom(TEXT_JSON);
    pressedText.readFrom(PRESSED_TEXT_JSON);

    // run test
    auto buttonObject = std::make_unique<TextButton>(
        ID, VISIBLE_FLAG, BUTTON_IMAGE, BUTTON__PRESSED_IMAGE, normalText, pressedText);

    ASSERT_EQ(buttonObject->getId(), ID);
    ASSERT_EQ(buttonObject->getX(), POSITION_X);
    ASSERT_EQ(buttonObject->getY(), POSITION_Y);
    ASSERT_EQ(buttonObject->isVisible(), true);
    ASSERT_EQ(buttonObject->getPath(), IMAGE_PATH + "/" + BUTTON_IMAGE);
    ASSERT_EQ(buttonObject->getPushedPath(), IMAGE_PATH + "/" + BUTTON__PRESSED_IMAGE);
    ASSERT_EQ(buttonObject->getText(), normalText);
    ASSERT_EQ(buttonObject->getPushedText(), pressedText);

    // clear build environment
    system(("rm -rf " + ASSETS_ROOT).c_str());
}

TEST(libStartupHMI, testGetType)
{
    TextProperties text;
    text.readFrom(TEXT_JSON);

    auto buttonObject = std::make_unique<TextButton>(ID, VISIBLE_FLAG, BUTTON_IMAGE,
                                                     BUTTON__PRESSED_IMAGE, text, text);

    ASSERT_EQ(buttonObject->getType(), static_cast<int>(ComponentTypes::TextButtonType));
}

TEST(libStartupHMI, testNotifyTouchEventSuccessfully)
{
    TextProperties text;
    text.readFrom(TEXT_JSON);

    auto buttonObject = std::make_unique<TextButton>(ID, VISIBLE_FLAG, BUTTON_IMAGE,
                                                     BUTTON__PRESSED_IMAGE, text, text);

    std::shared_ptr<Event> event =
        Event::create<TouchEvent>(TouchEvent::ACTION_BUTTON_PRESS, 0, 1, 0);

    buttonObject->notifyEvent(event, false);

    ASSERT_EQ(buttonObject->isPressedState(), true);
}

TEST(libStartupHMI, testNotifyNotTouchEvent)
{
    TextProperties text;
    text.readFrom(TEXT_JSON);

    auto buttonObject = std::make_unique<TextButton>(ID, VISIBLE_FLAG, BUTTON_IMAGE,
                                                     BUTTON__PRESSED_IMAGE, text, text);

    std::shared_ptr<Event> event = Event::create<ExternalEvent>(777);

    buttonObject->notifyEvent(event, false);

    ASSERT_NE(buttonObject->isPressedState(), true);
}

}  // namespace test
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com