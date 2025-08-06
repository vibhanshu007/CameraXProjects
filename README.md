# 📷 Demo 1: Simple Camera App using CameraX + Jetpack Compose

## ✅ Objective

This demo shows how to:

- Display a **live camera preview** using CameraX
- Capture a photo and save it to storage
- Switch between **front and back camera**
- Implement the entire UI using **Jetpack Compose**

---

## 🚀 Features Covered

- Live camera preview
- Photo capture
- Flip between front and back camera
- Compose UI + CameraX interop
- Lifecycle-aware camera management

---

## 🔧 Technologies Used

| Technology         | Purpose |
|--------------------|---------|
| **CameraX API**     | Simplifies camera interaction across Android devices |
| **Jetpack Compose** | Declarative UI framework |
| **PreviewView**     | Renders the camera feed |
| **AndroidView**     | Embeds traditional Views in Compose |
| **ImageCapture**    | Captures still images |
| **CameraSelector**  | Lets you choose front or back camera |
| **ProcessCameraProvider** | Core class that manages the camera lifecycle and use cases |
| **LifecycleOwner**  | Ensures CameraX releases resources as per Activity/Fragment lifecycle |

---

## 📱 App Screens

1. **Live camera preview**
2. **📸 Capture button** – saves the photo to internal storage
3. **Flip camera** – switch between front and back lenses

---

## 🔐 Permissions Required

```xml
<uses-permission android:name="android.permission.CAMERA" />
<uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" />
<uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" />
```

---

## 📸 Core Concepts Explained

### 🔹 What is `ProcessCameraProvider`?

Think of it as the **camera manager**. It gives you access to:

- The available cameras on the device
- The ability to **bind** or **unbind** camera use cases (like Preview, Capture, Video)

Once the camera provider is ready, you can bind your use cases (preview, capture, etc.) to it.

### 🔹 What is Binding and Unbinding?

- **Binding**: Tells CameraX to start a camera session for a specific purpose (preview, capture).
- **Unbinding**: Releases all previously bound sessions (e.g., when switching camera).

We **unbind first** before rebinding, especially when switching between front and back cameras.

### 🔹 What is `PreviewView`?

- A traditional Android View to show the camera feed.
- It acts as the **output surface** where the preview is rendered.

Since Jetpack Compose doesn't natively support `PreviewView`, we embed it using `AndroidView`.

### 🔹 What is `ImageCapture`?

- A use case for **capturing high-quality images**.
- It handles flash, capture mode, JPEG compression, etc.

We use this to **capture and save the photo** on button click.

### 🔹 What is `CameraSelector`?

Allows you to choose **which lens to use**:

- `CameraSelector.LENS_FACING_BACK`
- `CameraSelector.LENS_FACING_FRONT`

We switch between them on button press and then rebind the camera session.

---

## 💡 Functions Explained

### `CameraView()`

Main composable that:

- Displays the camera preview (`PreviewView`)
- Uses `AndroidView` to bridge View-based `PreviewView` with Compose
- Renders two buttons:
    - 📸 Capture image
    - Flip front/back camera

### `startCamera()`

Reusable function that:

- Gets the camera provider
- Unbinds previous use cases
- Binds new preview and image capture use cases
- Returns `ImageCapture` reference so we can use it for taking photos

### `takePhoto()`

This function captures and saves the image to internal storage and shows a toast on success.

### `getOutputDirectory()`

Returns a folder where the image will be saved.

It tries:

- `externalMediaDirs/YourAppName`
- Fallback: internal storage (`filesDir`)

---

## 📂 Folder & File Structure

```
📁 app
 └── 📄 MainActivity.kt
 └── 📄 CameraView.kt
 └── 📄 Utils.kt
 └── 📄 AndroidManifest.xml
 └── 📄 strings.xml
```

---

## 🔁 Handling Camera Flip

On button click, we change the lens using `CameraSelector.LENS_FACING_BACK` or `FRONT`, and use `LaunchedEffect(lensFacing)` to rebind the camera.

---

## 🧪 Testing the App

- 📱 Run on a physical Android device
- Tap `📸` to capture a photo
- Tap `Flip Camera` to switch between front/back

Photos will be saved in internal storage.

---

## ✅ Summary

This demo covered the most fundamental camera features:

- Showing live camera feed
- Capturing and saving a photo
- Switching between lenses
- Managing camera lifecycle cleanly with Compose

---

## ⏭️ Coming Next

🔜 **Demo 2: QR Code / Barcode Scanner using CameraX + MLKit**