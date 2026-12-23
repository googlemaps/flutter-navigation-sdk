# Google Navigation for Flutter (Beta)

**European Economic Area (EEA) developers**

If your billing address is in the European Economic Area, effective on 8 July 2025, the [Google Maps Platform EEA Terms of Service](https://cloud.google.com/terms/maps-platform/eea) will apply to your use of the Services. Functionality varies by region. [Learn more](https://developers.google.com/maps/comms/eea/faq).

## Description

This repository contains a Flutter plugin that provides a [Google Navigation](https://developers.google.com/maps/documentation/navigation) widget to Flutter apps targeting Android and iOS.

> [!NOTE]
> This package is in Beta until it reaches version 1.0. According to [semantic versioning](https://semver.org/#spec-item-4), breaking changes may be introduced before 1.0.

## Requirements

|                                 | Android       | iOS       |
| ------------------------------- | ------------- | --------- |
| **Minimum mobile OS supported** | API level 24+ | iOS 17.0+ |

* Flutter 3.44 or later
* A Google Cloud project
  *  If you are a Mobility Services developer, you must contact Sales as described in [Mobility services documentation](https://developers.google.com/maps/documentation/transportation-logistics/mobility).
  *  If you are not a Mobility Services developer, refer to [Setup Google Cloud Project](https://developers.google.com/maps/documentation/navigation/android-sdk/cloud-setup) for instructions.
* An [API key](https://console.cloud.google.com/google/maps-apis/credentials) from the project above
  * The API key must be configured for both Android and iOS. Refer to [Android Using Api Keys](https://developers.google.com/maps/documentation/navigation/android-sdk/get-api-key) and [iOS Using Api Keys](https://developers.google.com/maps/documentation/navigation/ios-sdk/get-api-key) respectively for instructions.
* If targeting Android, [Google Play Services](https://developers.google.com/android/guides/overview) installed and enabled, Kotlin 2.3.0 or later, Android Gradle Plugin (AGP) 9.0.1 or later, Gradle 9.1.0 or later, JDK 17 or later, and `compileSdk` 36 or later
* [Attributions and licensing text](https://developers.google.com/maps/documentation/navigation/android-sdk/set-up-project#include_the_required_attributions_in_your_app) added to your app

> [!IMPORTANT]
> [Apply API restrictions](https://developers.google.com/maps/api-security-best-practices#api-restriction) to the API key to limit usage to "Navigation SDK, "Maps SDK for Android", and "Maps SDK for iOS" for enhanced security and cost management. This helps guard against unauthorized use of your API key.

## Installation

To add the Google Navigation for Flutter package to your project, use the command:
```
flutter pub add google_navigation_flutter
```

Upgrading an existing app? See the [migration guide](MIGRATING.md).

### Android

This plugin uses Navigation SDK for Android 8.2.0. Flutter 3.44 to 3.46 support
AGP 9 only with built-in Kotlin disabled, so configure these settings in
`android/gradle.properties`:

```properties
android.builtInKotlin=false
android.newDsl=false
```

Set `compileSdk` and `minSdk` in `android/app/build.gradle`:

```groovy
android {
    compileSdk 36
    defaultConfig {
        minSdk 24
    }
}
```

Navigation SDK 8.2.0 requires core library desugaring. Enable it in your app's
`android/app/build.gradle`:
```groovy
android {
    ...
    compileOptions {
        coreLibraryDesugaringEnabled true
        ...
    }
}

dependencies {
    coreLibraryDesugaring 'com.android.tools:desugar_jdk_libs_nio:2.1.5'
}
```

Navigation SDK for Android merges the `BLUETOOTH_SCAN`, `BLUETOOTH`, and
`BLUETOOTH_ADMIN` permissions into your app's manifest for
[Bluetooth location snapping](https://developers.google.com/maps/documentation/navigation/android-sdk/bluetooth-location-snapping),
which is on by default and uses Bluetooth Low Energy beacons to keep the
location accurate in tunnels. On Android 12 and later, a navigation view asks
for the **Nearby devices** permission when an active route passes tunnel beacons.

To turn off the scanning and the permission prompt, set
`bluetoothLocationSnappingEnabled` to `false` when you initialize the session:

```dart
await GoogleMapsNavigator.initializeNavigationSession(
  bluetoothLocationSnappingEnabled: false,
);
```

The permissions stay in the merged manifest. To also leave `BLUETOOTH_SCAN` out
of your app, remove it in `android/app/src/main/AndroidManifest.xml`:

```xml
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools">
    <uses-permission
        android:name="android.permission.BLUETOOTH_SCAN"
        tools:node="remove" />
</manifest>
```

### iOS

This plugin requires Swift Package Manager on iOS; CocoaPods is not supported. See Flutter's [Swift Package Manager guide for app developers](https://docs.flutter.dev/packages-and-plugins/swift-package-manager/for-app-developers) to enable SwiftPM support in your app.

1. Open `ios/Runner.xcodeproj` in Xcode.
2. Set the `Runner` target's iOS deployment target to 17.0.
3. In Xcode, open the Info.plist file and add `App registers for location updates` to the list of `Required background modes`.
4. Add `NSMotionUsageDescription` to Info.plist with a user-facing explanation of how your app uses motion data for navigation. See the [Navigation SDK for iOS release notes](https://developers.google.com/maps/documentation/navigation/ios-sdk/release-notes#August_06_2026) for details.

### Set Google Maps API Key

Add your API key to the Flutter project using [these instructions for the corresponding Android (build.gradle) and iOS (AppDelegate.swift) files](https://developers.google.com/maps/flutter-package/config#step_4_add_your_api_key_to_the_project). The instructions for this step in the google_maps_flutter package documentation apply to the google_navigation_flutter package as well.

See the example configuration for Secrets Gradle Plugin in the example app's [build.gradle.kts](./example/android/app/build.gradle.kts) file. To securely load your API key, use the [Secrets Gradle Plugin](https://developers.google.com/maps/documentation/android-sdk/secrets-gradle-plugin). This plugin helps manage API keys without exposing them in your app's source code.

For more details, see [Google Navigation SDK Documentation](https://developers.google.com/maps/documentation/navigation).

## Usage

You can now add a `GoogleMapsNavigationView` widget to your widget tree.

The view can be controlled with the `GoogleNavigationViewController` that is passed to via `onViewCreated` callback.

The `GoogleMapsNavigationView` widget should be used within a widget with a bounded size. Using it
in an unbounded widget will cause the application to throw a Flutter exception.

You can also add a bare GoogleMapsMapView that works as a normal map view without navigation functionality.

### Add a navigation view and start a navigation session

```dart
import 'package:flutter/material.dart';
import 'package:google_navigation_flutter/google_navigation_flutter.dart';

class NavigationSample extends StatefulWidget {
  const NavigationSample({super.key});

  @override
  State<NavigationSample> createState() => _NavigationSampleState();
}

class _NavigationSampleState extends State<NavigationSample> {
  GoogleNavigationViewController? _navigationViewController;
  bool _navigationSessionInitialized = false;

  @override
  void initState() {
    super.initState();
    _initializeNavigationSession();
  }

  Future<void> _initializeNavigationSession() async {
    if (!await GoogleMapsNavigator.areTermsAccepted()) {
      await GoogleMapsNavigator.showTermsAndConditionsDialog(
        'Example title',
        'Example company',
      );
    }
    // Note: make sure user has also granted location permissions before starting navigation session.
    await GoogleMapsNavigator.initializeNavigationSession(taskRemovedBehavior: TaskRemovedBehavior.continueService);
    setState(() {
      _navigationSessionInitialized = true;
    });
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Google Maps Navigation Sample')),
      body: _navigationSessionInitialized
          ? GoogleMapsNavigationView(
              onViewCreated: _onViewCreated,
              initialNavigationUIEnabledPreference: NavigationUIEnabledPreference.disabled,
              // Other view initialization settings
            )
          : const Center(child: CircularProgressIndicator()),
    );
  }

  void _onViewCreated(GoogleNavigationViewController controller) {
    _navigationViewController = controller;
    controller.setMyLocationEnabled(true);
    // Additional setup can be added here.
  }

  @override
  void dispose() {
    if (_navigationSessionInitialized) {
      GoogleMapsNavigator.cleanup();
    }
    super.dispose();
  }
}
```

> [!NOTE]
> Route calculation is only available after the Navigation SDK has successfully acquired the user's location. If the location is not yet available when trying to set a destination, the SDK will return a NavigationRouteStatus.locationUnavailable status.
>
> To avoid this, ensure that the SDK has provided a valid user location before calling the setDestinations function. You can do this by subscribing to the RoadSnappedLocationUpdatedEvent and waiting for the first valid location update.

#### Set destinations with a route token

After initializing navigation and acquiring the user's location, pass a route
token from the Routes API or Route Optimization API:

```dart
final NavigationRouteStatus status =
    await GoogleMapsNavigator.setDestinationsWithToken(
  DestinationsWithToken(
    routeToken: routeToken,
    travelMode: NavigationTravelMode.driving,
    displayOptions: NavigationDisplayOptions(showDestinationMarkers: false),
  ),
);
```

On Android and iOS, the token supplies the destinations and routing parameters,
including the actual route's travel mode. Do not pass a waypoint list.
The optional `travelMode` selects a supported client mode, not the token's mode:
only `NavigationTravelMode.driving` and `NavigationTravelMode.twoWheeler` are
supported. Any other explicit mode returns
`NavigationRouteStatus.travelModeUnsupported` without changing the current route
or display settings, even if the token is invalid.

When `travelMode` is omitted, iOS preserves the session's current mode. If that
mode is walking, cycling, or taxi, the request returns
`NavigationRouteStatus.travelModeUnsupported`; select driving or two-wheeler
explicitly before using a token. Android uses the token-derived mode when the
client mode is omitted. `displayOptions` is optional and destination markers
are visible by default.

Check the returned `NavigationRouteStatus` for route failures, including
unsupported modes. Missing route statuses and other native-call errors can
still throw; session and terms-of-service errors retain precedence over mode
validation. A successful status means a route was found;
traffic, road conditions, or a different starting location can still change the
planned route. Request a fresh token for each new route.

Continue using `setDestinations` for waypoint-based routing.
`Destinations.routeTokenOptions` is deprecated; use
`setDestinationsWithToken` for route tokens. See the
[migration guide](MIGRATING.md#migrate-route-token-requests) for moving off
`routeTokenOptions`.

The example requests intermediate waypoints as stopovers, not pass-through
points, so token routes retain the continue-to-next-destination flow. Arrival
handling does not depend on the SDK preserving local waypoint labels.

#### Task Removed Behavior

The `taskRemovedBehavior` parameter of navigation session initialization defines how the navigation should behave when a task is removed from the recent apps list on Android. It can either:

 - `TaskRemovedBehavior.continueService`: Continue running in the background. (default)
 - `TaskRemovedBehavior.quitService`: Shut down immediately.

This parameter has only an effect on Android.

#### Android navigation notification

Configure the built-in Android navigation notification when creating the first
navigation session. The options are ignored on iOS.

```dart
await GoogleMapsNavigator.initializeNavigationSession(
  notificationOptions: const NavigationNotificationOptions(
    notificationId: 1234,
    defaultMessage: 'Navigation is active',
    resumeAppOnTap: true,
  ),
);
```

`resumeAppOnTap` makes a notification tap launch or resume the application.

`notificationId` optionally sets the Android notification ID. Set it when the
application needs the navigation notification to use a known ID or to avoid
colliding with IDs used by its other notifications; otherwise, the Navigation
SDK default is used.

`defaultMessage` optionally sets the text displayed while the SDK is not
actively navigating. The Navigation SDK default is used when it is omitted.

These options retain the Navigation SDK's turn-by-turn notification content;
custom notification layouts are not supported.

### Add a map view

```dart
@override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Google Maps Navigation Sample')),
      body: _navigationSessionInitialized
          ? GoogleMapsMapView(
              onViewCreated: _onViewCreated,
              initialCameraPosition: CameraPosition(
                // Initialize map to user location.
                target: _userLocation!,
                zoom: 15,
              ),
              // Other view initialization settings
            )
          : const Center(child: CircularProgressIndicator()),
    );
  }

```

### Using Map IDs
You can configure your map by providing a `mapId` parameter during map initialization. Map IDs are created in the [Google Cloud Console](https://console.cloud.google.com/google/maps-apis/studio/maps) and allow you to [enable various Google Maps Platform features](https://developers.google.com/maps/documentation/android-sdk/map-ids/mapid-over#features-available), such as cloud-based map styling.

> [!NOTE]
> The `mapId` can only be set once during map initialization and cannot be changed afterwards. Both `GoogleMapsMapView` and `GoogleMapsNavigationView` support the `mapId` parameter.

For `GoogleMapsMapView`:

```dart
GoogleMapsMapView(
  mapId: 'YOUR_MAP_ID', // Can only be set during initialization
  ...
)
```

For `GoogleMapsNavigationView`:

```dart
GoogleMapsNavigationView(
  mapId: 'YOUR_MAP_ID', // Can only be set during initialization
  ...
)
```

For more information about map IDs and how to create them, see the [Google Maps Platform documentation](https://developers.google.com/maps/documentation/get-map-id).

See the [example](./example) directory for a complete navigation sample app.

### Requesting and handling permissions

The Google Navigation SDK Flutter plugin offers functionalities that necessitate specific permissions from the mobile operating system. These include, but are not limited to, location services, background execution, and receiving background location updates.

> [!NOTE]
> The management of these permissions falls outside the scope of the Navigation SDKs for Android and iOS. As a developer integrating these SDKs into your applications, you are responsible for requesting and obtaining the necessary permissions from the users of your app.

You can see example of handling permissions in the [main.dart](./example/lib/main.dart) file of the example application:

```dart
PermissionStatus _locationPermissionStatus = PermissionStatus.denied;

// ...

/// Request permission for accessing the device's location.
///
/// Android: Fine and Coarse Location
/// iOS: CoreLocation (Always and WhenInUse)
Future<void> _requestLocationPermission() async {
  final PermissionStatus status = await Permission.location.request();

  setState(() {
    _locationPermissionStatus = status;
  });
}

// ...

@override
Widget build(BuildContext context) {
  _requestLocationPermission();
  ...
}
```

### Controlling Light and Dark Mode

The SDK provides two different settings to control the appearance of maps and navigation UI: `mapColorScheme` and `forceNightMode`. Which setting to use depends on whether navigation UI is enabled or disabled.

These settings can be configured both during initialization and dynamically changed after initialization using the view controllers.

#### For Navigation Views (GoogleMapsNavigationView)

**When navigation UI is enabled:**
- Use `forceNightMode` (or `initialForceNightMode` during initialization) to control both the navigation UI elements and the map tile colors.
- The `mapColorScheme` setting is ignored when navigation UI is enabled.

> [!TIP]
> When navigation guidance is running, it's recommended to use `NavigationForceNightMode.auto` (the default). This allows the Navigation SDK to automatically determine the appropriate day or night mode based on the user's location and local time, which may differ from the device's system settings.

```dart
GoogleMapsNavigationView(
  initialForceNightMode: NavigationForceNightMode.auto,
  initialMapColorScheme: MapColorScheme.dark, // IGNORED when navigation UI is enabled
)
```

To manually force a specific mode:
```dart
GoogleMapsNavigationView(
  initialForceNightMode: NavigationForceNightMode.forceNight,
)
```

You can also change the setting dynamically after initialization:

```dart
// Change after initialization when navigation UI is enabled
await navigationViewController.setForceNightMode(NavigationForceNightMode.forceNight);
```

**When navigation UI is disabled:**
- Use `mapColorScheme` (or `initialMapColorScheme` during initialization) to control the map tile colors.
- The `forceNightMode` setting has no effect when navigation UI is disabled.

```dart
GoogleMapsNavigationView(
  initialNavigationUIEnabledPreference: NavigationUIEnabledPreference.disabled,
  initialMapColorScheme: MapColorScheme.dark, 
  initialForceNightMode: NavigationForceNightMode.forceDay // IGNORED when navigation UI is disabled
)
```

You can also change the setting dynamically after initialization:

```dart
// Change after initialization when navigation UI is disabled
await navigationViewController.setMapColorScheme(MapColorScheme.dark);
```

#### For Map Views (GoogleMapsMapView)

Map views only support `mapColorScheme` to control the map tile colors:

```dart
GoogleMapsMapView(
  initialMapColorScheme: MapColorScheme.dark,
)
```

You can also change the setting dynamically after initialization:

```dart
// Change after initialization
await mapViewController.setMapColorScheme(MapColorScheme.dark);
```

#### Available Options

- `NavigationForceNightMode`: 
  - `auto` (default and recommended) - SDK determines day/night mode based on user's location and local time
  - `forceDay` - Force day mode regardless of time or location
  - `forceNight` - Force night mode regardless of time or location
- `MapColorScheme`: 
  - `followSystem` (default) - Follow device system settings
  - `light` - Force light color scheme
  - `dark` - Force dark color scheme

### Turn-by-Turn Navigation with Step Images

The SDK can generate maneuver icons and lane guidance images for navigation steps. Enable step image generation when setting up the navigation info listener:

```dart
GoogleMapsNavigator.setNavInfoListener(
  _onNavInfoEvent,
  numNextStepsToPreview: 100,
  stepImageGenerationOptions: const StepImageGenerationOptions(
    generateManeuverImages: true,  // Enable maneuver icons
    generateLaneImages: true,       // Enable lane guidance
  ),
);
```

#### Accessing Step Images

Maneuver and lane images are available in the `StepInfo` objects:

```dart
void _onNavInfoEvent(NavInfoEvent event) {
  final currentStep = event.navInfo.currentStep;
  final maneuverImage = currentStep?.maneuverImage;  // Turn icons
  final lanesImage = currentStep?.lanesImage;          // Lane guidance
}
```

#### Displaying Images

Retrieve and display images directly from the image registry:

```dart
// Returns an Image widget ready to display
final image = await getRegisteredImage(step.maneuverImage!);

// Use in your widget tree
if (image != null) {
  SizedBox(
    width: 50,
    height: 50,
    child: image,
  );
}
```

#### Clearing Images

Clear registered images by type when needed:

```dart
// Clear maneuver and lane images when stopping navigation
await clearRegisteredImages(filter: RegisteredImageType.maneuver);
await clearRegisteredImages(filter: RegisteredImageType.lanes);
```

See the example app's [turn_by_turn.dart](./example/lib/pages/turn_by_turn.dart) and [custom_navigation_ui.dart](./example/lib/widgets/custom_navigation_ui.dart) for a complete implementation.

## Support for Android Auto and Apple CarPlay
This plugin is compatible with both Android Auto and Apple CarPlay infotainment systems. For more details, please refer to the respective platform documentation:

- [Android Auto documentation](./doc/android-auto.md)
- [CarPlay documentation](./doc/carplay.md)

## Known issues

### Compatibility with other libraries

This package uses the Google Maps [Navigation SDK](https://mapsplatform.google.com/maps-products/navigation-sdk/) for Android and iOS, which includes a dependency on the `Google Maps SDK`. If your project includes other flutter libraries with `Google Maps SDK` dependencies, you may encounter build errors due to version conflicts. To avoid this, it's recommended to avoid using multiple packages with Google Maps dependencies.

> [!NOTE]
> This package provides a `GoogleMapsMapView` widget, which can be used as a classic Google Maps view without navigation. See [Add a map view](#add-a-map-view) for details.

### Flutter overlays and gesture propagation on iOS

The map is rendered as a native platform view. Flutter widgets placed on top of the map (custom controls, panels, buttons, etc.) do not automatically stop touches from reaching the native map view, so taps on your overlay can also be interpreted as map gestures. Flutter's `HitTestBehavior` and opaque widgets do not prevent this.

To stop gestures from propagating to the map underneath, wrap your interactive overlays with the [`pointer_interceptor`](https://pub.dev/packages/pointer_interceptor) package, which inserts a native view that absorbs the touches. See the example app for usage.

## Contributing

See the [Contributing guide](https://github.com/googlemaps/flutter-navigation-sdk/blob/main/CONTRIBUTING.md).

## Terms of Service

This library uses Google Maps Platform services. Use of Google Maps Platform services through this library is subject to the [Google Maps Platform Terms of Service](https://cloud.google.com/maps-platform/terms).

This library is not a Google Maps Platform Core Service. Therefore, the Google Maps Platform Terms of Service (e.g. Technical Support Services, Service Level Agreements, and Deprecation Policy) do not apply to the code in this library.

## Support

This package is offered via an open source license. It is not governed by the Google Maps Platform Support [Technical Support Services Guidelines](https://cloud.google.com/maps-platform/terms/tssg), the [SLA](https://cloud.google.com/maps-platform/terms/sla), or the [Deprecation Policy](https://cloud.google.com/maps-platform/terms) (however, any Google Maps Platform services used by the library remain subject to the Google Maps Platform Terms of Service).

This package adheres to [semantic versioning](https://semver.org/) to indicate when backwards-incompatible changes are introduced. Accordingly, while the library is in version 0.x, backwards-incompatible changes may be introduced at any time.

If you find a bug, or have a feature request, please [file an issue](https://github.com/googlemaps/flutter-navigation-sdk/issues) on GitHub. If you would like to get answers to technical questions from other Google Maps Platform developers, ask through one of our [developer community channels](https://developers.google.com/maps/developer-community). If you'd like to contribute, please check the [Contributing guide](https://github.com/googlemaps/flutter-navigation-sdk/blob/main/CONTRIBUTING.md).
