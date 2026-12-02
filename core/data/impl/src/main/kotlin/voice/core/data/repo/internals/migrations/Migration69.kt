package voice.core.data.repo.internals.migrations

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.binding

// Vocis shipped schema 69 before upstream added noEmbeddedCover to it, so that column may be
// missing. Otherwise the same as the auto migration this replaces.
@ContributesIntoSet(
  scope = AppScope::class,
  binding = binding<Migration>(),
)
public class Migration69 : IncrementalMigration(69) {

  override fun migrate(db: SupportSQLiteDatabase) {
    val hasNoEmbeddedCover =
      db.query("SELECT 1 FROM pragma_table_info('content2') WHERE name = 'noEmbeddedCover'").use {
        it.count > 0
      }
    if (!hasNoEmbeddedCover) {
      db.execSQL("ALTER TABLE `content2` ADD COLUMN `noEmbeddedCover` INTEGER NOT NULL DEFAULT 0")
    }
    db.execSQL("ALTER TABLE `content2` ADD COLUMN `serverLibraryId` TEXT DEFAULT NULL")
  }
}
