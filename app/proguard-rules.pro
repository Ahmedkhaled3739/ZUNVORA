# ZUNVORA R8 / ProGuard Keep Rules for libGDX, Ashley ECS, KTX, Room & Compose
-dontwarn com.badlogic.gdx.**
-dontwarn box2dLight.**
-dontwarn org.lwjgl.**
-dontwarn com.google.errorprone.annotations.**
-dontwarn javax.annotation.**

-keep class com.badlogic.gdx.** { *; }
-keep class box2dLight.** { *; }
-keep class com.badlogic.ashley.** { *; }
-keep class ktx.** { *; }
-keep class com.github.quillraven.quillysadventure.** { *; }
-keep class com.gamestudio24.martianrun.** { *; }
-keep class com.cargame.** { *; }
-keep class com.badlogic.superjumper.** { *; }
-keep class com.badlogic.gdx.invaders.** { *; }
-keep class com.zunvora.app.MainActivity { *; }
-keep class com.zunvora.app.ZunvoraFirebaseMessagingService { *; }
-keep class com.zunvora.app.games.** { *; }
-keep class com.zunvora.app.data.local.** { *; }
-keep class com.zunvora.app.ui.navigation.** { *; }
-keep @kotlinx.serialization.Serializable class com.zunvora.app.** { *; }
-keep @kotlinx.serialization.Serializable class org.arhan.solitaire.** { *; }
-keep @kotlinx.serialization.Serializable class com.arkivanov.minesweeper.** { *; }
-keep @kotlinx.serialization.Serializable class com.sanskar.sudokunova.** { *; }
-keep @kotlinx.serialization.Serializable class com.vlibrovs.twentyfortyeight.** { *; }
-keep @kotlinx.serialization.Serializable class com.jetgame.tetris.** { *; }
-keep @kotlinx.serialization.Serializable class com.mukeshsolanki.snake.** { *; }

-keepclassmembers class * extends com.badlogic.gdx.scenes.scene2d.Actor { *; }
-keepclassmembers class * implements com.badlogic.ashley.core.Component { *; }

-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-keep,allowobfuscation,allowshrinking interface kotlinx.serialization.KSerializer
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
