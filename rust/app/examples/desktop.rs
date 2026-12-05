fn main() {
    #[cfg(not(target_os = "android"))]
    deweg_app::desktop_main();
}
