//
// Created by bczhc on 04/02/26.
//

#include <iostream>
#include "stc_flash/stc_flash_lib.h"
#include "stc_flash/serial_linux.h"
#include "cli_parser.hpp"

using namespace std;
using namespace bczhc;

int main() {
    auto opts = parse_cli();

    class LogPrinter: public EchoCallback {
    public:
        void print(const char *s) override {
            cout << s;
        }

        void flush() override {
            cout.flush();
        }
    } log_printer;

    int status = 1;
    try {
        SerialLinux serial_impl(opts->port);
        status = run(*opts, &log_printer, &serial_impl);
    } catch (const String &e) {
        cerr << e.getCString() << endl;
        goto end;
    } catch (const Exception &e) {
        cerr << e.what() << endl;
        goto end;
    }

    end:
    free_opts(opts);
    return status;
}