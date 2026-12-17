package victoria.bakhaeva.pathfindermarket.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        BookEntity::class,
        WeaponEntity::class,
        WeaponParentEntity::class,
        WeaponChildEntity::class,
        WeaponAbilityEntity::class,
    ],
    version = 5,
    exportSchema = false,
)
internal abstract class AppDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao
    abstract fun weaponDao(): WeaponDao
    abstract fun weaponAbilityDao(): WeaponAbilityDao
}

internal val weaponAbilityRangeMigration = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE weapon_abilities_new (
                alias TEXT NOT NULL, rangeType TEXT NOT NULL, name TEXT NOT NULL,
                engName TEXT NOT NULL, aura TEXT NOT NULL, cl INTEGER NOT NULL,
                bonusPrice INTEGER, moneyPrice INTEGER, description TEXT NOT NULL,
                constructionRequirements TEXT NOT NULL, bookAlias TEXT, bookName TEXT,
                bookOrder INTEGER, bookAbbreviation TEXT, PRIMARY KEY (alias, rangeType)
            )
            """.trimIndent(),
        )
        db.execSQL(
            """
            INSERT INTO weapon_abilities_new
            SELECT alias, rangeType, name, engName, aura, cl, bonusPrice, moneyPrice,
                description, constructionRequirements, bookAlias, bookName, bookOrder, bookAbbreviation
            FROM weapon_abilities
            """.trimIndent(),
        )

        // The old alias-only key kept just one row for these properties shared by both catalogs.
        val sharedAliases = arrayOf(
            "allying", "anarchic", "axiomatic", "bane", "brilliantEnergy", "conductive", "corrosive",
            "corrosiveBurst", "cunning", "flaming", "flamingBurst", "frost", "holy", "huntsman",
            "icyBurst", "jurist", "merciful", "shock", "shockingBurst", "speed", "thundering", "unholy",
        )
        val placeholders = sharedAliases.joinToString { "?" }
        db.execSQL(
            """
            INSERT INTO weapon_abilities_new
            SELECT alias, CASE rangeType WHEN 'melee' THEN 'ranged' ELSE 'melee' END,
                name, engName, aura, cl, bonusPrice, moneyPrice, description, constructionRequirements,
                bookAlias, bookName, bookOrder, bookAbbreviation
            FROM weapon_abilities
            WHERE rangeType IN ('melee', 'ranged') AND alias IN ($placeholders)
            """.trimIndent(),
            sharedAliases,
        )
        db.execSQL("UPDATE weapon_abilities_new SET bonusPrice = 2 WHERE alias = 'holy'")
        db.execSQL("DROP TABLE weapon_abilities")
        db.execSQL("ALTER TABLE weapon_abilities_new RENAME TO weapon_abilities")
        db.execSQL("CREATE INDEX index_weapon_abilities_rangeType ON weapon_abilities (rangeType)")
    }
}
