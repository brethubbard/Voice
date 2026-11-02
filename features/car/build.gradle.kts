plugins {
  id("voice.library")
}

android {
  androidResources {
    enable = true
  }
}

dependencies {
  implementation(projects.core.common)
  implementation(projects.core.data.api)
  implementation(projects.core.history)
  implementation(projects.core.logging.api)
  implementation(projects.core.playback.api)
  implementation(projects.core.strings)
  implementation(projects.core.ui)

  implementation(libs.car.app)
  implementation(libs.car.app.projected)
  implementation(libs.androidxCore)
  implementation(libs.androidxMedia)
  implementation(libs.lifecycle)

  testImplementation(libs.car.app.testing)
}
