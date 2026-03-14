/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Serial.h"
#include <errno.h>
#include <fcntl.h>
#include <iostream>
#include <stdio.h>
#include <string.h>
#include <sys/file.h>
#include <sys/ioctl.h>
#include <system_error>
#include <termios.h>
#include <unistd.h>

Serial::Serial(std::string ttyDeviceName, int baudRate)
    : mTtyDeviceName(ttyDeviceName)
    , mBaudRate(baudRate)
    , mFd(-1)
{
}

Serial::~Serial()
{
    closeSerial();
}

void Serial::initSerial()
{
    int fd = -1;
    struct termios tio;
    int bps_rate = 0;

    bps_rate = getBpsConst(mBaudRate);

    std::cout << "Opening serial device" << std::endl;

    fd = open(mTtyDeviceName.data(), O_RDWR | O_NOCTTY | O_NONBLOCK);
    if (fd < 0) {
        throw std::system_error(errno, std::generic_category(), mTtyDeviceName);
    }

    std::cout << "Opened serial device  " << mTtyDeviceName << " at speed  " << mBaudRate
              << " as fd " << fd << std::endl;

    /* Make the file descriptor asynchronous (the manual page says only
     * O_APPEND and O_NONBLOCK, will work with F_SETFL...) */
    fcntl(fd, F_SETFL, FASYNC);

    tio.c_cflag = CS8 | CLOCAL | CREAD | CRTSCTS;
    tio.c_iflag = IGNBRK;
    tio.c_oflag = 0;
    tio.c_lflag = 0;
    cfsetispeed(&tio, bps_rate);
    cfsetospeed(&tio, bps_rate);

    tio.c_cc[VMIN] = 1;
    tio.c_cc[VTIME] = 0;

    tcflush(fd, TCIFLUSH);
    tcsetattr(fd, TCSANOW, &tio);
    mFd = fd;
    std::cout << "serial device configured" << std::endl;
}

// this is needed when terminal fd is no longer valid
void Serial::restartSerial()
{
    closeSerial();
    initSerial();
}

void Serial::closeSerial()
{
    if (mFd != -1) {
        close(mFd);
        mFd = -1;
    }
}

int Serial::getBpsConst(int speed)
{
    int bps_rate = 0;

    std::cout << "Checking speed: " << speed << std::endl;

    switch (speed) {
    case 230400:
        bps_rate = B230400;
        break;
    case 115200:
        bps_rate = B115200;
        break;
    case 57600:
        bps_rate = B57600;
        break;
    case 38400:
        bps_rate = B38400;
        break;
    case 19200:
        bps_rate = B19200;
        break;
    case 9600:
        bps_rate = B9600;
        break;
    case 4800:
        bps_rate = B4800;
        break;
    case 2400:
        bps_rate = B2400;
        break;
    case 1200:
        bps_rate = B1200;
        break;
    case 600:
        bps_rate = B600;
        break;
    case 300:
        bps_rate = B300;
        break;
    case 150:
        bps_rate = B150;
        break;
    case 134:
        bps_rate = B134;
        break;
    case 110:
        bps_rate = B110;
        break;
    case 75:
        bps_rate = B75;
        break;
    case 50:
        bps_rate = B50;
        break;
    case 0:
        bps_rate = B0;
        break;
    default:
        throw std::invalid_argument("Unknown baud rate");
    }

    return bps_rate;
}

void Serial::setFlowControl(int status)
{
    struct termios tio;

    if (0 != tcgetattr(mFd, &tio)) {
        std::cout << "Could not get serial port attributes: " << strerror(errno) << std::endl;
        throw std::system_error(errno, std::generic_category(),
                                "Could not get serial port attributes");
    }
    // turn all off.
    tio.c_cflag &= ~(IXON | IXOFF | CRTSCTS);
    tio.c_cflag |= status;
    if (0 != tcsetattr(mFd, TCSANOW, &tio)) {
        throw std::system_error(errno, std::generic_category(),
                                "Could not set serial port attributes");
    }
}

int Serial::getControlLines()
{
    int status;

    if (0 > ioctl(mFd, TIOCMGET, &status)) {
        throw std::system_error(errno, std::generic_category(),
                                "Could not obtain serial port status");
        return -1;
    }

    return status;
}

bool Serial::getDtrState()
{
    int status = getControlLines();
    return status & TIOCM_DTR;
}
bool Serial::getRtsState()
{
    int status = getControlLines();
    return status & TIOCM_RTS;
}

void Serial::setControlLines(int state)
{
    int status;

    status = getControlLines();
    status &= ~(TIOCM_RTS | TIOCM_DTR);
    status |= state;
    if (0 > ioctl(mFd, TIOCMSET, &status)) {
        throw std::system_error(errno, std::generic_category(), "Could not set serial port status");
    }
}

void Serial::setDsrState(bool state)
{
    int status = getControlLines();

    std::cout << "READ FLAGS: " << status << std::endl;

    if (state == true) {
        status |= TIOCM_DSR;
    }
    else {
        status &= ~TIOCM_DSR;
    }

    std::cout << "WRITE FLAGS: " << status << std::endl;

    if (0 > ioctl(mFd, TIOCMSET, &status)) {
        throw std::system_error(errno, std::generic_category(), "Could not set serial port status");
    }
}

void Serial::setDcdState(bool state)
{
    int status = getControlLines();

    if (state == true) {
        status |= TIOCM_CD;
    }
    else {
        status &= ~TIOCM_CD;
    }
    if (0 > ioctl(mFd, TIOCMSET, &status)) {
        throw std::system_error(errno, std::generic_category(), "Could not set serial port status");
    }
}

int Serial::writeToSerial(const char* data, int lenght) { return write(mFd, data, lenght); }

int Serial::readFromSerial(char* data, int lenght) { return read(mFd, data, lenght); }
