<h2>Overview</h2>
<p>
    This library provides a Timber-based implementation of the Keyple logging API.
    It allows Keyple components to integrate seamlessly with Timber (a popular wrapper 
    around android.util.Log), enabling applications to leverage Timber's enhanced logging 
    infrastructure including Logcat for debugging, crash reporting integration, and 
    customizable logging trees for production monitoring.
</p>

<h2>Purpose</h2>
<p>
    The Keyple Logging Timber library serves as a bridge between the Keyple logging framework and Timber.
    By using this implementation, developers can leverage Timber's powerful features to configure and manage
    logging across their Keyple-based Android applications. This includes better debugging trees for development,
    crash reporting integration for production, and the ability to customize logging behavior through Timber's
    extensible tree system.
</p>

<h2>Usage</h2>
<p>
    To use this library, include it as a dependency in your Android project along with Timber.
    Initialize Timber in your Application class before using Keyple components:
</p>

```kotlin
class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        } else {
            // Plant production trees (e.g., CrashlyticsTree)
        }
    }
}
```

<p>
    The Keyple logging framework will automatically detect and use this Timber implementation.
    Logs will be visible in Logcat and routed through your configured Timber trees.
</p>

<h2>Tag Management</h2>
<p>
    This implementation automatically handles Android's 23-character tag limit by intelligently compressing
    fully qualified class names. For example, <code>com.mycompany.android.data.repository.UserRepository</code>
    is transformed to <code>cmadr.UserRepository</code>, preserving both package context and class identification.
    These tags are passed to Timber, which can further process them through custom trees if needed.
</p>

<h2>Package Structure</h2>
<p>
    This library contains a single internal package:
</p>
<ul>
    <li><code>org.eclipse.keyple.logging.android.timber.internal</code> - Internal implementation classes for Timber integration</li>
</ul>

<h2>Important Notes</h2>
<p>
    <strong>Internal API:</strong> The classes in this library are internal implementation details and should
    not be used directly by client applications. They are subject to change without notice. Applications should
    interact with the Keyple logging framework through the public API provided by the core Keyple logging module.
</p>
<p>
    <strong>Timber Initialization:</strong> Ensure that Timber is properly initialized (planted) before any
    Keyple logging occurs, typically in your Application's <code>onCreate()</code> method. Without Timber
    initialization, logs will not be output.
</p>
<p>
    <strong>ProGuard/R8:</strong> Ensure that logging-related classes are properly configured in your ProGuard/R8
    rules to maintain tag generation accuracy in release builds. Add the following rules to your <code>proguard-rules.pro</code> file:
</p>

```bash
# ============================================================================
# Keyple Logging Timber - ProGuard/R8 Configuration
# ============================================================================

# Service Provider Interface (SPI) - REQUIRED
-keep interface org.eclipse.keyple.core.util.logging.spi.LoggerProvider
-keep class * implements org.eclipse.keyple.core.util.logging.spi.LoggerProvider {
public <init>();
}

# Preserve class names for correct tag generation - CRITICAL
-keepnames class org.eclipse.keyple.**

# If you use logging in your own classes, preserve their names too
# -keepnames class com.yourpackage.** {
#     # Replace with your actual package name
# }

# Timber-specific rules
-dontwarn org.jetbrains.annotations.**
-keep class timber.log.Timber { *; }
-keep class timber.log.Timber$Tree { *; }

# Required attributes
-keepattributes *Annotation*
-keepattributes Signature
-keepattributes InnerClasses
-keepattributes SourceFile,LineNumberTable

# ============================================================================
# Important notes:
# - Do not use -keep instead of -keepnames as it prevents optimization
# - -keepnames only preserves names, not dead code
# - Test in release mode to verify tags are readable
# - Ensure Timber is initialized before any logging occurs
# ============================================================================
```