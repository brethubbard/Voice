plugins {
  id("voice.library")
  id("voice.compose")
}

dependencies {
  implementation(projects.core.common)
  implementation(projects.core.strings)
  implementation(projects.core.ui)
  api(projects.core.data.api)
}
