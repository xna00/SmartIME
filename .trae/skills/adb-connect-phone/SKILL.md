---
name: "adb-connect-phone"
description: "Connects to an Android device via ADB over TCP/IP. Invoke when user needs to connect to a specific Android device for debugging or testing."
---

# ADB Connect Phone

This skill connects to an Android device using ADB over TCP/IP.

## Usage Scenario

- When you need to connect to a specific Android device for debugging
- When you need to test the custom soft keyboard on a physical device
- When wireless debugging is required

## Prerequisites

- Android SDK platform-tools must be installed
- The Android device must be on the same network as the computer
- The device must have wireless debugging enabled

## Connection Command

```bash
# Connect to the specific device
adb connect 192.168.11.171:5555

# Verify connection
adb devices
```

## Troubleshooting

### Device not found
1. Ensure the device is on the same network
2. Verify the IP address is correct
3. Check if wireless debugging is enabled on the device
4. Restart ADB server if needed:
   ```bash
   adb kill-server
   adb start-server
   ```

### Connection refused
1. Ensure the device's IP address is correct
2. Check if the device is accepting connections on port 5555
3. Try restarting wireless debugging on the device

## Verification

After running the connect command, you should see output similar to:

```
connected to 192.168.11.171:5555
```

And `adb devices` should list the connected device:

```
List of devices attached
192.168.11.171:5555    device
```