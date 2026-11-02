package voice.core.playback

import android.net.Uri
import voice.core.data.Book

/** A uri for a cover that the system's media surfaces and the car are allowed to read. */
interface CoverUriProvider {

  fun uri(book: Book): Uri?
}
