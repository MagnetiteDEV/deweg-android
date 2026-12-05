// German text-to-speech through Android's TextToSpeech engine (JNI).
// On non-Android targets this is a no-op so host builds keep working.

#[cfg(target_os = "android")]
mod imp {
    use jni::objects::{JObject, JValue};
    use jni::JavaVM;
    use std::sync::OnceLock;

    static VM: OnceLock<JavaVM> = OnceLock::new();
    static ACTIVITY: OnceLock<jni::objects::GlobalRef> = OnceLock::new();
    static TTS: OnceLock<jni::objects::GlobalRef> = OnceLock::new();

    pub fn init(app: &slint::android::AndroidApp) {
        let vm_ptr = app.vm_as_ptr();
        let act_ptr = app.activity_as_ptr();
        if vm_ptr.is_null() || act_ptr.is_null() { return; }
        let Ok(vm) = (unsafe { JavaVM::from_raw(vm_ptr as *mut jni::sys::JavaVM) }) else { return };
        let _ = VM.set(vm);
        if let Ok(mut env) = VM.get().unwrap().attach_current_thread() {
            let activity = unsafe { JObject::from_raw(act_ptr as jni::sys::jobject) };
            if let Ok(global) = env.new_global_ref(&activity) {
                let _ = ACTIVITY.set(global);
            }
            // new TextToSpeech(context, null)
            if let Ok(cls) = env.find_class("android/speech/tts/TextToSpeech") {
                if let Ok(tts) = env.new_object(&cls, "(Landroid/content/Context;Landroid/speech/tts/TextToSpeech$OnInitListener;)V",
                    &[JValue::Object(&activity), JValue::Object(&JObject::null())]) {
                    if let Ok(global) = env.new_global_ref(&tts) {
                        let _ = TTS.set(global);
                    }
                }
            }
        }
    }

    pub fn speak(text: &str) {
        let (Some(vm), Some(tts)) = (VM.get(), TTS.get()) else { return };
        let text = text.to_string();
        let _ = vm.attach_current_thread().map(|mut env| {
            // Locale.GERMAN
            if let Ok(locale_cls) = env.find_class("java/util/Locale") {
                if let Ok(german) = env.get_static_field(&locale_cls, "GERMAN", "Ljava/util/Locale;") {
                    let _ = env.call_method(tts.as_obj(), "setLanguage", "(Ljava/util/Locale;)I", &[JValue::Object(&german.l().unwrap_or(JObject::null()))]);
                }
            }
            let _ = env.call_method(tts.as_obj(), "setSpeechRate", "(F)I", &[JValue::Float(0.9)]);
            if let Ok(jtext) = env.new_string(&text) {
                let _ = env.call_method(tts.as_obj(), "speak", "(Ljava/lang/CharSequence;ILandroid/os/Bundle;Ljava/lang/String;)I",
                    &[JValue::Object(&JObject::from(jtext)), JValue::Int(0), JValue::Object(&JObject::null()), JValue::Object(&JObject::null())]);
            }
            let _ = env.exception_clear();
        });
    }
}

#[cfg(target_os = "android")]
pub use imp::{init, speak};

#[cfg(not(target_os = "android"))]
pub fn speak(_text: &str) {}
