plugins {
    java
    id("org.teavm") version "0.11.0"
}

repositories {
    mavenCentral()
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

dependencies {
    implementation("org.teavm:teavm-classlib:0.11.0")
    implementation("org.teavm:teavm-jso-apis:0.11.0")
}

val sharedJavaDir = layout.buildDirectory.dir("generated/sharedJava")

val syncSharedJava by tasks.registering(Sync::class) {
    from("../XCJ/app/src/main/java")
    into(sharedJavaDir)
    exclude(
        "com/android/**",
        "com/nokia/**",
        "com/cwa/xcj/**",
        "javax/microedition/io/**",
        "javax/wireless/**",
        "javax/microedition/lcdui/Canvas.java",
        "javax/microedition/lcdui/CwaActivity.java",
        "javax/microedition/lcdui/Display.java",
        "javax/microedition/lcdui/Font.java",
        "javax/microedition/lcdui/Graphics.java",
        "javax/microedition/lcdui/Image.java",
        "javax/microedition/lcdui/MainView.java",
        "javax/microedition/media/Manager.java",
        "javax/microedition/media/Player.java",
        "javax/microedition/media/SoundP.java",
        "javax/microedition/media/control/VolumeControl.java",
        "javax/microedition/midlet/MIDlet.java",
        "javax/microedition/midlet/MIDletManager.java",
        "javax/microedition/rms/RecordEnumeration.java",
        "javax/microedition/rms/RecordStore.java"
    )
}

sourceSets {
    main {
        java {
            srcDir("src/main/java")
            srcDir(sharedJavaDir)
        }
    }
}

tasks.withType<JavaCompile>().configureEach {
    dependsOn(syncSharedJava)
    options.encoding = "UTF-8"
}

teavm.js {
    addedToWebApp.set(false)
    mainClass.set("com.ios.IosMain")
    targetFileName.set("xcj-game.js")
    outputDir.set(file("../XCJ_iOS/Resources/WebApp"))
    relativePathInOutputDir.set("js")
    obfuscated.set(false)
}
