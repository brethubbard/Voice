package voice.app

import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlin.test.Test
import kotlin.test.assertNotNull
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivityTest {

  // Android creates the activity before it has a context
  @Test
  fun `the activity can be created without a context`() {
    assertNotNull(MainActivity())
  }
}
