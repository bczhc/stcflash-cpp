stcflash-cpp
==

A command line programmer for STC 8051/8052 microcontroller.

This is a C++ port of https://github.com/laborer/stcflash, plus an Android app which makes it possible to program STC
chips via Android OTG.

---

## CLI

### Building

```shell
mkdir build
cd build
cmake .. -G Ninja
ninja
```

### Programming Demonstration for STC89C52RC

Create a demo C file:

```c
#include <mcs51/8051.h>

static void delay(unsigned int t) {
  while (t--);
}

void main(void) {
  for(;;) {
    P2_0 = 0;
    delay(30000);
    P2_0 = 1;
    delay(30000);
  }
}
```

Then:
```shell
sdcc demo.c
packihx demo.ihx > demo.hex
stcflash demo.hex
```

Meanwhile, power on the STC chip, and... it's done.

## Android

Screenshot

TODO
