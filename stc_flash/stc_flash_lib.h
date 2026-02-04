//
// Created by zhc on 1/31/21.
//

#ifndef BCZHC_STC_FLASH_LIB_H
#define BCZHC_STC_FLASH_LIB_H

#include <termios.h>
#include "mylib/string.hpp"
#include "mylib/file.hpp"
#include "mylib/io.hpp"
#include "mylib/utils.hpp"
#include "mylib/array.hpp"
#include <fcntl.h>
#include <unistd.h>
#include "mylib/concurrent.hpp"
#include <cstdarg>
#include <cerrno>
#include "mylib/symbol_table.hpp"
#include <cassert>
#include <cmath>
#include "serial.h"
#include "opts.h"

using namespace bczhc;

namespace bczhc {
    class EchoCallback {
    public:
        virtual void print(const char *s) = 0;

        virtual void flush() = 0;
    };

    int run(Opts &opts, EchoCallback *echoCallback, Serial *serialImpl);
}

#endif //BCZHC_STC_FLASH_LIB_H
