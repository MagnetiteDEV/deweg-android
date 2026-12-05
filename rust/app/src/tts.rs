// German text-to-speech through Android's TextToSpeech engine (JNI).
// TTS is created lazily on first use and every JNI step is guarded:
// a TTS failure must never take the app down.
// On non-Android targets this is a no-op so host builds keep working.

#[cfg(target_os = "android")]
mod imp {
    use jni::objects::{JObject, JValue};
    use jni::{JNIEnv, JavaVM};
    use std::sync::OnceLock;

    static VM: OnceLock<Option<JavaVM>> = OnceLock::new();
    static TTS: OnceLock<Option<jni::objects::GlobalRef>> = OnceLock::new();

    fn clear(env: &mut JNIEnv) {
        let _ = env.exception_clear();
    }

    fn vm() -> Option<&'static JavaVM> {
        VM.get_or_init(|| {
            let vm_ptr = ndk_context::android_context().vm();
            if vm_ptr.is_null() {
                None
            } else {
                unsafe { JavaVM::from_raw(vm_ptr as *mut jni::sys::JavaVM).ok() }
            }
        })
        .as_ref()
    }

    fn ensure_looper(env: &mut JNIEnv) {
        // TextToSpeech creates a Handler; the native thread has no Java Looper.
        if let Ok(cls) = env.find_class("android/os/Looper") {
            if let Ok(looper) = env.call_static_method(&cls, "myLooper", "()Landroid/os/Looper;", &[]) {
                if looper.l().map(|o| o.is_null()).unwrap_or(true) {
                    let _ = env.call_static_method(&cls, "prepare", "()V", &[]);
                }
            }
        }
        clear(env);
    }

    fn create_tts(env: &mut JNIEnv) -> Option<jni::objects::GlobalRef> {
        ensure_looper(env);
        let ctx = ndk_context::android_context();
        let act_ptr = ctx.context();
        if act_ptr.is_null() {
            return None;
        }
        let activity = unsafe { JObject::from_raw(act_ptr as jni::sys::jobject) };
        let cls = env.find_class("android/speech/tts/TextToSpeech").ok()?;
        clear(env);
        let tts = env
            .new_object(
                &cls,
                "(Landroid/content/Context;Landroid/speech/tts/TextToSpeech$OnInitListener;)V",
                &[JValue::Object(&activity), JValue::Object(&JObject::null())],
            )
            .ok()?;
        clear(env);
        let global = env.new_global_ref(&tts).ok()?;
        clear(env);
        Some(global)
    }

    pub fn speak(text: &str) {
        let Some(vm) = vm() else { return };
        let text = text.to_string();
        let Ok(mut env) = vm.attach_current_thread() else { return };
        let tts = TTS.get_or_init(|| create_tts(&mut env));
        let Some(tts) = tts else { return };
        if let Ok(locale_cls) = env.find_class("java/util/Locale") {
            if let Ok(german) = env.get_static_field(&locale_cls, "GERMAN", "Ljava/util/Locale;") {
                let _ = env.call_method(
                    tts.as_obj(),
                    "setLanguage",
                    "(Ljava/util/Locale;)I",
                    &[JValue::Object(&german.l().unwrap_or(JObject::null()))],
                );
            }
        }
        clear(&mut env);
        let _ = env.call_method(tts.as_obj(), "setSpeechRate", "(F)I", &[JValue::Float(0.9)]);
        clear(&mut env);
        if let Ok(jtext) = env.new_string(&text) {
            let _ = env.call_method(
                tts.as_obj(),
                "speak",
                "(Ljava/lang/CharSequence;ILandroid/os/Bundle;Ljava/lang/String;)I",
                &[
                    JValue::Object(&JObject::from(jtext)),
                    JValue::Int(0),
                    JValue::Object(&JObject::null()),
                    JValue::Object(&JObject::null()),
                ],
            );
        }
        clear(&mut env);
    }
}

#[cfg(target_os = "android")]
pub use imp::speak;

#[cfg(not(target_os = "android"))]
pub fn speak(_text: &str) {}
