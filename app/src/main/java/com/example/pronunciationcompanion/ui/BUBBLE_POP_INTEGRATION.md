# BubblePopGameScreen — Integration Guide

## 1. ফাইল রাখুন

`BubblePopGameScreen.kt` এই path-এ রাখুন:
```
app/src/main/java/com/example/pronunciationcompanion/ui/BubblePopGameScreen.kt
```

---

## 2. AppNavigation.kt পরিবর্তন

### Import যোগ করুন:
```kotlin
import com.example.pronunciationcompanion.ui.BubblePopGameScreen
```

### Placeholder বদলান:

**আগে:**
```kotlin
composable(Routes.BUBBLE_POP_GAME_SCREEN) {
    Text(text = "Bubble Pop Game Screen") // Placeholder
}
```

**পরে:**
```kotlin
composable(Routes.BUBBLE_POP_GAME_SCREEN) {
    BubblePopGameScreen(navController = navController, words = words)
}
```

---

## গেমের ফিচার সমূহ

- 🫧 **৩টি Game Mode:**
  - **Listen & Pop** — TTS শুনে সঠিক শব্দের বাবল পপ করো
  - **Word → Meaning** — ইংরেজি শব্দ দেখে বাংলা অর্থের বাবল পপ করো
  - **Meaning → Word** — বাংলা অর্থ দেখে ইংরেজি শব্দের বাবল পপ করো

- 🎮 **Gameplay:**
  - ৫টি বাবল একসাথে ভেসে বেড়ায়
  - সঠিক বাবল পপ করলে +10 পয়েন্ট
  - ভুল পপ করলে ❤️ জীবন কমে
  - ৩টি জীবন শেষ হলে Game Over
  - ১০ রাউন্ড শেষ করলে জয়

- ✨ **Visual:**
  - বাবল pop হলে sparkle animation
  - Gradient background
  - Shine effect সহ bubble
