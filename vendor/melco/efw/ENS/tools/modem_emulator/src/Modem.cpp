/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Modem.h"
#include "CmdAutoAnswer.h"
#include "CmdConfigReset.h"
#include "CmdConfigSave.h"
#include "CmdConnectionCompletionTimeOut.h"
#include "CmdDcdControl.h"
#include "CmdDefinePdpContext.h"
#include "CmdDial.h"
#include "CmdDummy.h"
#include "CmdEcho.h"
#include "CmdGenericExecCommand.h"
#include "CmdHangUpCall.h"
#include "CmdNetworkRegistrationStatus.h"
#include "CmdResponseFormat.h"
#include "CmdResultCode.h"
#include "CmdResultCodeSelection.h"

#include <cstring>
#include <fstream>
#include <iostream>
#include <unistd.h>

#include <system_error>

Modem::Modem(const char* cmdTtyDeviceName)
    : mCmdStarted(false)
    , mCurrLineIndex(0)
    , mCurrLine()
    , mLastCmd()
    , mParity(0)
    , mParityChars{0}
    , mFoundA(false)
    , mSerial(cmdTtyDeviceName, 115200)
    , mResponse()
    , mSRegisters()
    , mAtParser()
    , mAtCommands()
    , mPppDaemon(cmdTtyDeviceName)
{
    // Load configuration from file if exists. Configuration file is created by AT&W command
    AtCommand::loadConfig();
}

Modem::~Modem()
{
    for (auto const& cmd : mAtCommands) {
        delete cmd.second;
    }
}

void Modem::init()
{
    std::cout << "Modem init" << std::endl;

    mSerial.initSerial();

    initModemResponses();

    initSRegister();

    initAtCommands();
}

void Modem::initModemResponses()
{
    mResponse[OK] = "OK";
    mResponse[CONNECT] = "CONNECT";
    mResponse[RING] = "RING";
    mResponse[NO_CARRIER] = "NO CARRIER";
    mResponse[ERROR] = "ERROR";
    mResponse[CONNECT_1200] = "CONNECT 1200";
    mResponse[NO_DIALTONE] = "NO DIALTONE";
    mResponse[BUSY] = "BUSY";
    mResponse[NO_ANSWER] = "NO ANSWER";
    mResponse[CONNECT_0600] = "CONNECT 0600";
    mResponse[CONNECT_2400] = "CONNECT 2400";
    mResponse[CONNECT_4800] = "CONNECT 4800";
    mResponse[CONNECT_9600] = "CONNECT 9600";
    mResponse[CONNECT_7200] = "CONNECT 7200";
    mResponse[CONNECT_12000] = "CONNECT 12000";
    mResponse[CONNECT_14400] = "CONNECT 14400";
    mResponse[CONNECT_19200] = "CONNECT 19200";
    mResponse[CONNECT_38400] = "CONNECT 38400";
    mResponse[CONNECT_57600] = "CONNECT 57600";
    mResponse[CONNECT_115200] = "CONNECT 115200";
    mResponse[CONNECT_230400] = "CONNECT 230400";
}

void Modem::initSRegister()
{
    mSRegisters[SRegisterBreak] = 43;
    mSRegisters[SRegisterCR] = 13;
    mSRegisters[SRegisterLF] = 10;
    mSRegisters[SRegisterBackspace] = 8;
    mSRegisters[SRegisterBlindWait] = 2;
    mSRegisters[SRegisterCarrierWait] = 50;
    mSRegisters[SRegisterCommaPause] = 2;
    mSRegisters[SRegisterCarrierTime] = 6;
    mSRegisters[SRegisterCarrierLoss] = 14;
    mSRegisters[SRegisterDTMFTime] = 95;
    mSRegisters[SRegisterGuardTime] = 50;
}

void Modem::initAtCommands()
{
    mAtCommands["E"] = new CmdEcho();
    mAtCommands["Q"] = new CmdResultCode();
    mAtCommands["V"] = new CmdResponseFormat();
    mAtCommands["+CGSN"] = new CmdGenericExecCommand(
        "+CGSN", "AT+CGSN - Display serial number command", "123456789012345");
    // Do the same for ATZ and AT&F
    mAtCommands["Z"] = new CmdConfigReset("Z", "ATZ - Reset to default configuration command");
    mAtCommands["&F"] = new CmdConfigReset("&F", "AT&F - Set to Factory-defined Configuration");
    mAtCommands["I"] = new CmdGenericExecCommand(
        "I", "I - Request identification information command", "+CGSM,+DS,+ES");
    mAtCommands["+GMI"] = new CmdGenericExecCommand(
        "+GMI", "+GMI - Request Manufacturer Identification command", "KAGA");
    mAtCommands["+GMM"] = new CmdGenericExecCommand(
        "+GMM", "+GMM - Request Model Identification command", "HSK-600G");
    mAtCommands["+GMR"] = new CmdGenericExecCommand(
        "+GMR", "+GMR - Request Revision Identification command", "2.0.9");
    mAtCommands["+CNUM"] =
        new CmdGenericExecCommand("+CNUM", "+CNUM - Get subscriber number command",
                                  "+CNUM: \"My number\",\"08034556661\",129");
    mAtCommands["+CGREG"] = new CmdNetworkRegistrationStatus();
    mAtCommands["+CGDCONT"] = new CmdDefinePdpContext();
    mAtCommands["D"] = new CmdDial();

    mAtCommands["H"] = new CmdHangUpCall("H", "ATH - HangUp the current call command");
    mAtCommands["+CHUP"] = new CmdHangUpCall("+CHUP", "AT+CHUP - HangUp the current call command");

    mAtCommands["&W"] = new CmdConfigSave();

    // Dummy commands
    std::vector<int> k_allowed_params{0, 3, 4};
    mAtCommands["&K"] = new CmdDummy("&K", "AT&K - Dummy command", k_allowed_params);
    std::vector<int> d_allowed_params{0, 1, 2, 3};
    mAtCommands["&D"] = new CmdDummy("&D", "AT&D - Dummy command", d_allowed_params);
    std::vector<int> x_allowed_params{0, 1};
    mAtCommands["\\X"] = new CmdDummy("\\X", "AT\\X - Dummy command", x_allowed_params);
    // AT\\Vn command. Just return OK for now.
    std::vector<int> v_allowed_params{0, 1};
    mAtCommands["\\V"] =
        new CmdDummy("\\V", "AT\\V - Display of extended result code in response to a data call",
                     v_allowed_params);

    mAtCommands["X"] = new CmdResultCodeSelection();

    mAtCommands["S0"] = new CmdAutoAnswer();
    mAtCommands["S7"] = new CmdConnectionCompletionTimeOut();
    mAtCommands["&C"] = new CmdDcdControl();

    for (auto const& cmd : mAtCommands) {
        mAtParser.registerAtCommand(cmd.first, cmd.second);
    }
}

void Modem::setDsrDcdFlags(bool dsr, bool dcd)
{
    const AtCommandsState state = AtCommand::getState();
    while (true) {
        try {
            // set DCD=ON in case AT&C1 command was called
            if (state.dcd_always_on == true) {
                mSerial.setDcdState(true);
            }
            else {
                mSerial.setDcdState(dcd);
            }

            mSerial.setDsrState(dsr);
            break;
        }
        catch (std::system_error& e) {
            // Ignore flag errors. Can get here when device is not connected to the modem.
            std::cerr << "Exception: " << e.what() << std::endl;
            if (errno == EIO) {
                mSerial.restartSerial();
            }
            usleep(500 * 1000);  // 500ms
        }
    }
}

void Modem::getDtrRtsFlags(bool& dtr, bool& rts)
{
    while (true) {
        try {
            dtr = mSerial.getDtrState();
            rts = mSerial.getRtsState();
            break;
        }
        catch (std::system_error& e) {
            std::cerr << "Exception: " << e.what() << std::endl;
            if (errno == EIO) {
                mSerial.restartSerial();
            }
            usleep(500 * 1000);  // 500ms
        }
    }
}
void Modem::start()
{
    int n_bytes;
    char command_buffer[256];
    bool dtr = false, rts = false;

    // Modem is able to receive data, so set DSR=ON, DCD=OFF
    setDsrDcdFlags(true, false);

    for (;;) {
        if (!mPppDaemon.isRunning()) {
            getDtrRtsFlags(dtr, rts);
            if (dtr && rts) {
                // DTE is ready to send data. So, start reading commands from serial...
                n_bytes = mSerial.readFromSerial(command_buffer, sizeof(command_buffer));
                std::cout << "Read " << n_bytes << " byte(s) from serial port" << std::endl;
                if (n_bytes > 0) {
                    parseData(command_buffer, n_bytes);
                } else if (n_bytes == 0 && errno == ENOENT) {
                    std::cout << "Read data from terminal errno: " << std::strerror(errno) << std::endl;
                    mSerial.restartSerial();
                }
            }
            else {
                usleep(1000);
            }
        }
        else {
            usleep(500 * 1000);
        }
    }
}

void Modem::parseData(char* command, int length)
{
    for (int i = 0; i < length; i++) {
        handleChar(command[i]);
    }
}

void Modem::handleChar(char ch)
{
    int parbit = ch & 0x80;
    const AtCommandsState state = AtCommand::getState();

    ch &= 0x7f;  // ignore parity

    if (state.echo == true) {
        // Write single char bypassing parity generation since this mirrors input
        mSerial.writeToSerial(&ch, 1);
    }

    if (mCmdStarted == true) {
        if (ch == mSRegisters.at(SRegisterBackspace)) {
            if (mCurrLineIndex == 0 && state.echo == true) {
                modemWrite("T");
            }
            else {
                mCurrLineIndex--;
                mCurrLine.pop_back();
            }
        }
        else if (ch == mSRegisters.at(SRegisterCR)) {
            // we have a line, process.
            mParityChars[2] = ch | parbit;
            mParity = detectParity();

            std::cout << "Detect parity: " << mParity << std::endl;

            mLastCmd = mCurrLine;
            parseCommand();
            mFoundA = false;
            mCmdStarted = false;
            mCurrLineIndex = 0;
        }
        else {
            mCurrLineIndex++;
            mCurrLine.push_back(ch);
        }
    }
    else if (mFoundA == true) {
        if (ch == 't' || ch == 'T') {
            mCmdStarted = true;
            std::cout << "'T' parsed in serial stream, switching to command parse mode"
                      << std::endl;
            mParityChars[1] = ch | parbit;
        }
        else if (ch == '/') {
            std::cout << "'/' parsed in the serial stream, replaying last command" << std::endl;
            mCurrLine = mLastCmd;
            parseCommand();
            mCmdStarted = false;
            mCurrLineIndex = 0;
        }
        else if (ch != 'a' && ch != 'A') {
            mFoundA = false;
        }
    }
    else if (ch == 'a' || ch == 'A') {
        std::cout << "'A' parsed in serial stream" << std::endl;
        mFoundA = true;
        mParityChars[0] = ch | parbit;
    }
}

int Modem::detectParity()
{
    int parity, eobits;
    int charA, charT;

    charA = mParityChars[0];
    charT = mParityChars[1];

    parity = (charA & 0x80) >> 7;
    parity |= (charT & 0x80) >> 6;

    eobits = genParity(charA & 0x7f);
    eobits |= genParity(charT & 0x7f) << 1;

    if (parity == eobits)
        return 2;

    if (parity && (parity ^ eobits) == (parity | eobits))
        return 1;

    return parity & 0x3;
}

inline int Modem::genParity(int val)
{
    return (((((val)*0x0101010101010101ULL) & 0x8040201008040201ULL) % 0x1FF) & 1);
}

void Modem::parseCommand()
{
    Response ret = ERROR;
    const AtCommandsState state = AtCommand::getState();

    std::cout << "Evaluating AT";

    for (auto i = mCurrLine.begin(); i != mCurrLine.end(); ++i) {
        std::cout << *i;
    }
    std::cout << std::endl;

    std::string response;

    ret = mAtParser.parseAtCommand(mCurrLine, response);

    if (ret == OK) {
        if (response.size() > 0) {
            std::vector<char> crlf{mSRegisters.at(SRegisterCR), mSRegisters.at(SRegisterLF)};
            mSerial.writeToSerial(crlf.data(), crlf.size());
            modemWrite(response);
        }
    }
    else if (ret == CONNECT || (ret >= CONNECT_0600 && ret <= CONNECT_230400)) {
        // Dial command is correct. Start pppd daemon now...
        if (mPppDaemon.isRunning() == true) {
            // PPP daemon is already running. BUSY message is responded in case of appropriate level
            // is set
            if (state.response_code_level >= 3) {
                ret = BUSY;
            }
            else {
                ret = ERROR;
            }
        }
        else {
            try {
                // Set DCD=ON when modem is connected to network
                setDsrDcdFlags(true, true);
                mPppDaemon.startDaemon(state);
            }
            catch (std::system_error& e) {
                std::cerr << "Exception: " << e.what() << std::endl;
                if (state.response_code_level == 2 || state.response_code_level == 4) {
                    ret = NO_DIALTONE;
                }
                else {
                    ret = ERROR;
                }
            }
        }
    }
    else if (ret == NO_CARRIER) {
        // HangUp command requested
        if (mPppDaemon.isRunning()) {
            mPppDaemon.killDaemon();
            // Set DCD=OFF when modem is disconnected from the network
            setDsrDcdFlags(true, false);
        }
    }
    modemSendResponse(ret);

    mCurrLine.clear();
}

void Modem::modemSendResponse(const Response response)
{
    std::vector<char> crlf{mSRegisters.at(SRegisterCR), mSRegisters.at(SRegisterLF)};
    std::string response_str = mResponse.at(response);
    const AtCommandsState state = AtCommand::getState();

    std::cout << "Sending response " << response_str << std::endl;

    if (state.send_responses == true) {
        mSerial.writeToSerial(crlf.data(), crlf.size());

        if (state.text_responses == true) {
            std::cout << "Sending text response" << std::endl;

            mSerial.writeToSerial(response_str.data(), response_str.length());
        }
        else {
            std::cout << "Sending numeric response" << std::endl;
            std::string num = std::to_string(response);
            mSerial.writeToSerial(num.data(), num.length());
        }

        mSerial.writeToSerial(crlf.data(), crlf.size());
    }
}

void Modem::modemWrite(const std::string& data)
{
    std::string buffer;

    if (mParity) {
        buffer = std::string(data);
        for (char& c : buffer) {
            int v;
            c &= 0x7f;
            v = c;
            v = genParity(v);
            c |= (((mParity >> v)) & 1) << 7;
        }

        mSerial.writeToSerial(buffer.data(), buffer.length());
    }
    else {
        mSerial.writeToSerial(data.data(), data.length());
    }
}
