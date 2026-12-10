/*
 * Copyright 2026 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.maps.flutter.navigation

import android.view.View
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.GoogleMapOptions
import io.mockk.mockk
import io.mockk.verify
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

/** Minimal concrete view so the base-class dispose path can be driven directly. */
internal class DisposeProbeMapView :
  GoogleMapsBaseMapView(
    1,
    MapOptions(GoogleMapOptions(), null),
    null,
    mockk<ImageRegistry>(relaxed = true),
  ) {
  private val view: View = View(RuntimeEnvironment.getApplication())

  override fun getView(): View = view

  fun deliver(map: GoogleMap) = setMap(map)

  fun dispose() = onDispose()
}

/** Regression tests for https://github.com/googlemaps/flutter-navigation-sdk/issues/759. */
@RunWith(RobolectricTestRunner::class)
internal class GoogleMapsBaseMapViewDisposeTest {
  @Test
  fun disposeBeforeMapIsDeliveredDoesNotThrow() {
    // getMapAsync has not answered yet, e.g. the view is closed right after it opens.
    val probe = DisposeProbeMapView()
    probe.dispose()
  }

  @Test
  fun disposeAfterMapIsDeliveredClearsListeners() {
    val map = mockk<GoogleMap>(relaxed = true)
    val probe = DisposeProbeMapView()
    probe.deliver(map)
    probe.dispose()
    verify { map.setOnMapClickListener(null) }
    verify { map.setOnCameraIdleListener(null) }
  }
}
