# ============================================================
# Connect RAT - ProGuard Configuration
# ============================================================

# Optimization
-optimizationpasses 3
-overloadaggressively
-allowaccessmodification
-mergeinterfacesaggressively
-repackageclasses ''

# Remove debug info
-renamesourcefileattribute ''
-keepattributes SourceFile,LineNumberTable,*Annotation*,Signature,InnerClasses,EnclosingMethod

# ===== ENTRY POINTS =====

# Main class
-keep public class br.com.introcdc.connect.Connect {
    public static void main(java.lang.String[]);
}

# Minecraft Plugin Entry Points
-keep public class br.com.introcdc.connect.client.server.BukkitMain {
    public <init>(...);
    public <methods>;
}
-keep public class br.com.introcdc.connect.client.server.BungeeMain {
    public <init>(...);
    public <methods>;
}
-keep public class br.com.introcdc.connect.client.server.FabricMain {
    public <init>(...);
    public <methods>;
}
-keep public class br.com.introcdc.connect.client.server.SpongeMain {
    public <init>(...);
    public <methods>;
}
-keep public class br.com.introcdc.connect.client.server.VelocityMain {
    public <init>(...);
    public <methods>;
}

# ===== ENUMS (accessed via valueOf/values) =====
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
    **[] $VALUES;
}

# ===== COMMAND SYSTEM (loaded via reflection from enum) =====
-keep class br.com.introcdc.connect.client.command.ClientCommand { *; }
-keep class br.com.introcdc.connect.server.command.ServerCommand { *; }
-keep class * extends br.com.introcdc.connect.client.command.ClientCommand {
    public <init>(...);
    public <methods>;
}
-keep class * extends br.com.introcdc.connect.server.command.ServerCommand {
    public <init>(...);
    public <methods>;
}
-keep class br.com.introcdc.connect.client.command.ClientCommandEnum { *; }
-keep class br.com.introcdc.connect.server.command.ServerCommandEnum { *; }

# ===== NATIVE METHODS (JNI requires original names) =====
-keepclasseswithmembernames class * {
    native <methods>;
}

# ===== JNATIVEHOOK (native callbacks + JNI bridge) =====
-keep class com.github.kwhat.jnativehook.** { *; }
-keep class * implements com.github.kwhat.jnativehook.keyboard.NativeKeyListener {
    public <methods>;
}
-keep class * implements com.github.kwhat.jnativehook.mouse.NativeMouseListener {
    public <methods>;
}

# ===== ANNOTATIONS =====
-keep @com.velocitypowered.api.plugin.Plugin class *
-keep @org.spongepowered.plugin.builtin.jvm.Plugin class *
-keepclassmembers class * {
    @com.velocitypowered.api.event.Subscribe <methods>;
    @org.spongepowered.api.event.Listener <methods>;
    @javax.inject.Inject <init>(...);
}

# ===== SERIALIZATION =====
-keepclassmembers class * implements java.io.Serializable {
    static final long serialVersionUID;
    private void writeObject(java.io.ObjectOutputStream);
    private void readObject(java.io.ObjectInputStream);
}

# RemoteEvent — sent via ObjectOutputStream across network, class+field names must match
-keep class br.com.introcdc.connect.client.remote.RemoteEvent { *; }
-keep class br.com.introcdc.connect.client.remote.RemoteEvent$* { *; }

# ===== GUI (Swing reflection) =====
-keep class br.com.introcdc.connect.server.gui.ServerGUI { *; }
-keep class br.com.introcdc.connect.server.gui.ServerGUI$* { *; }

# ===== LIBRARIES (don't process provided dependencies) =====
-dontwarn org.spigotmc.**
-dontwarn net.md_5.**
-dontwarn com.velocitypowered.**
-dontwarn org.spongepowered.**
-dontwarn net.fabricmc.**
-dontwarn com.github.kwhat.**
-dontwarn org.slf4j.**
-dontwarn com.github.sarxos.**
-dontwarn com.sun.jna.**
-dontwarn oshi.**
-dontwarn javax.servlet.**
-dontwarn com.bridj.**
-dontwarn org.checkerframework.**
-dontwarn com.google.errorprone.**

# Keep JNA classes
-keep class com.sun.jna.** { *; }
-keep class * implements com.sun.jna.Library { *; }
-keep class * implements com.sun.jna.Callback { *; }

# Keep OSHI
-keep class oshi.** { *; }

# Keep SQLite JDBC (loaded via Class.forName / DriverManager)
-keep class org.sqlite.** { *; }

# Keep Gson (runtime reflection for type adapters and JSON parsing)
-keep class com.google.gson.** { *; }
-keep class * implements com.google.gson.TypeAdapterFactory { *; }
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# Keep SLF4J service provider discovery (but not all classes — API 1.7 / Simple 2.0 mismatch)
-keep class org.slf4j.LoggerFactory { *; }
-keep class org.slf4j.impl.StaticLoggerBinder { *; }
-keep class * implements org.slf4j.spi.SLF4JServiceProvider { *; }

# Keep BridJ (native bridge used by webcam-capture, heavy reflection + JNI)
-keep class org.bridj.** { *; }

# Keep webcam-capture (uses BridJ + reflection for driver discovery)
-keep class com.github.sarxos.** { *; }

# BridJ / OSGi (webcam-capture transitive)
-dontwarn org.bridj.**
-dontwarn org.osgi.**

# Adventure / Kyori (Minecraft libraries referencing Gson)
-dontwarn net.kyori.**

# Ignore library-depends-on-program warnings
-ignorewarnings

# Suppress notes
-dontnote **
