#[allow(unused)]
mod ffi;

use crate::ffi::Opts;
use clap::{Parser, ValueEnum};
use libc::c_char;
use std::ffi::CString;
use std::path::PathBuf;
use std::ptr;

#[cfg(target_os = "windows")]
const DEFAULT_PORT: &str = "COM3";
#[cfg(target_os = "macos")]
const DEFAULT_PORT: &str = "/dev/tty.usbserial";
#[cfg(not(any(target_os = "windows", target_os = "macos")))]
const DEFAULT_PORT: &str = "/dev/ttyUSB0";

#[derive(Copy, Clone, PartialEq, Eq, PartialOrd, Ord, ValueEnum, Debug)]
#[allow(non_camel_case_types)]
enum Protocol {
    #[value(name = "89")]
    P89,
    #[value(name = "12c5a")]
    P12c5a,
    #[value(name = "12c52")]
    P12c52,
    #[value(name = "12cx052")]
    P12cx052,
    #[value(name = "auto")]
    Auto,
}

#[derive(Parser, Debug)]
#[command(
    name = "stcflash",
    about = "Stcflash, a command line programmer for STC 8051 microcontroller.\n\
    https://github.com/laborer/stcflash\n\
    https://github.com/bczhc/stcflash-cpp"
)]
struct Args {
    /// Serial port device
    #[arg(short = 'p', long = "port", default_value = DEFAULT_PORT)]
    port: String,

    /// Initial baud rate
    #[arg(short = 'l', long = "lowbaud", default_value_t = 2400)]
    lowbaud: u32,

    /// Protocol to use for programming
    #[arg(short = 'r', long = "protocol", value_enum, default_value_t = Protocol::Auto)]
    protocol: Protocol,

    /// Baud rate for AutoISP
    #[arg(short = 'a', long = "aispbaud", default_value_t = 4800)]
    aispbaud: u32,

    /// Magic word for AutoISP
    #[arg(short = 'm', long = "aispmagic")]
    aispmagic: Option<String>,

    /// Be verbose
    #[arg(short = 'v', long = "verbose", action = clap::ArgAction::Count)]
    verbose: u8,

    /// Erase data eeprom during next download(experimental)
    #[arg(short = 'e', long = "erase_eeprom", action = clap::ArgAction::SetTrue, overrides_with = "not_erase_eeprom")]
    erase_eeprom: bool,

    /// Do not erase data eeprom next download(experimental)
    #[arg(short = 'n', long = "not_erase_eeprom", action = clap::ArgAction::SetTrue, overrides_with = "erase_eeprom")]
    not_erase_eeprom: bool,

    /// Code image (bin/hex)
    #[arg(value_name = "image")]
    image: Option<PathBuf>,
}

trait IntoRawPtr {
    fn into_raw_ptr(self) -> *mut c_char;
}

impl IntoRawPtr for &str {
    fn into_raw_ptr(self) -> *mut c_char {
        CString::new(self).expect("Contains null byte").into_raw()
    }
}

impl IntoRawPtr for Option<String> {
    fn into_raw_ptr(self) -> *mut c_char {
        self.map(|s| CString::new(s).expect("Contains null byte").into_raw())
            .unwrap_or(ptr::null_mut())
    }
}

impl IntoRawPtr for Option<PathBuf> {
    fn into_raw_ptr(self) -> *mut c_char {
        #[cfg(unix)]
        use std::os::unix::ffi::OsStrExt;
        #[cfg(windows)]
        use std::os::windows::ffi::OsStrExt;

        let path = match self {
            Some(p) => p,
            None => return ptr::null_mut(),
        };

        #[cfg(unix)]
        let bytes = path.as_os_str().as_bytes();

        #[cfg(windows)]
        let bytes_vec = path.to_str().map(|s| s.as_bytes().to_vec());

        #[cfg(windows)]
        let bytes = match &bytes_vec {
            Some(b) => b.as_slice(),
            None => return ptr::null_mut(), // 或者根据业务逻辑 panic
        };

        CString::new(bytes)
            .expect("Path contains interior null byte")
            .into_raw()
    }
}

trait FreeCstrRawPtr {
    fn free_c_str(self);
}

impl FreeCstrRawPtr for *mut std::os::raw::c_char {
    fn free_c_str(self) {
        if !self.is_null() {
            unsafe {
                drop(CString::from_raw(self));
            }
        }
    }
}

#[unsafe(no_mangle)]
pub extern "C" fn parse_cli() -> *mut Opts {
    let args = Args::parse();
    let c_opts = Opts {
        aispbaud: args.aispbaud,
        aispmagic: args.aispmagic.into_raw_ptr(),
        erase_eeprom: args.erase_eeprom.into(),
        image: args.image.into_raw_ptr(),
        lowbaud: args.lowbaud,
        not_erase_eeprom: args.not_erase_eeprom.into(),
        port: args.port.into_raw_ptr(),
        protocol: args
            .protocol
            .to_possible_value()
            .as_ref()
            .map(|x| x.get_name())
            .expect("Unknown protocol")
            .into_raw_ptr(),
        loglevel: args.verbose as _,
    };
    Box::into_raw(Box::new(c_opts))
}

#[unsafe(no_mangle)]
pub extern "C" fn free_opts(opts: *mut Opts) {
    unsafe {
        let opts = Box::from_raw(opts);
        opts.aispmagic.free_c_str();
        opts.image.free_c_str();
        opts.port.free_c_str();
        opts.protocol.free_c_str();
        drop(opts);
    }
}
