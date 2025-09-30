package com.example.trpokyrsach

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log

class DbHelper(val context: Context, factory: SQLiteDatabase.CursorFactory?) :
    SQLiteOpenHelper(context, "app", factory, 41) {

    override fun onCreate(db: SQLiteDatabase?) {
        db?.execSQL(
            """
            CREATE TABLE IF NOT EXISTS shop (
                id_shop INTEGER PRIMARY KEY AUTOINCREMENT,
                detailImageResId TEXT,
                image TEXT,
                title TEXT,
                description TEXT,
                workSchedule TEXT,
                phone TEXT,
                socialLink TEXT
            )
            """
        )
        db?.execSQL("CREATE TABLE IF NOT EXISTS admin (id_admina INTEGER PRIMARY KEY AUTOINCREMENT, login TEXT, password TEXT)")

        db?.execSQL("INSERT INTO admin (login, password) VALUES ('admin', 'qweasd123')")

        db?.execSQL(
            """
            CREATE TABLE IF NOT EXISTS cafe (
                id_cafe INTEGER PRIMARY KEY AUTOINCREMENT,
                detailImageResId TEXT,
                image TEXT,
                title TEXT,
                description TEXT,
                workSchedule TEXT,
                phone TEXT,
                socialLink TEXT
            )
            """
        )
        db?.execSQL(
            """
            CREATE TABLE IF NOT EXISTS service (
                id_service INTEGER PRIMARY KEY AUTOINCREMENT,
                detailImageResId TEXT,
                image TEXT,
                title TEXT,
                description TEXT,
                workSchedule TEXT,
                phone TEXT,
                socialLink TEXT
            )
            """
        )
        db?.execSQL(
            """
            CREATE TABLE IF NOT EXISTS event (
                id_event INTEGER PRIMARY KEY AUTOINCREMENT,
                detailImageResId TEXT,
                image TEXT,
                title TEXT,
                description TEXT,
                date TEXT,
                phone TEXT,
                socialLink TEXT,
                category TEXT
            )
            """
        )
        db?.execSQL(
            """
            CREATE TABLE IF NOT EXISTS stock (
                id_stock INTEGER PRIMARY KEY AUTOINCREMENT,
                detailImageResId TEXT,
                image TEXT,
                title TEXT,
                description TEXT,
                workSchedule TEXT,
                phone TEXT,
                socialLink TEXT,
                category TEXT
            )
            """
        )
        db?.execSQL(
            """
            CREATE TABLE IF NOT EXISTS general_table (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                id_stock INTEGER,
                id_shop INTEGER,
                id_cafe INTEGER,
                id_service INTEGER,
                id_event INTEGER,
                FOREIGN KEY(id_stock) REFERENCES stock(id_stock),
                FOREIGN KEY(id_shop) REFERENCES shop(id_shop),
                FOREIGN KEY(id_cafe) REFERENCES cafe(id_cafe),
                FOREIGN KEY(id_service) REFERENCES service(id_service),
                FOREIGN KEY(id_event) REFERENCES event(id_event)
            )
            """
        )
    }
    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS general_table")
        db?.execSQL("DROP TABLE IF EXISTS stock")
        db?.execSQL("DROP TABLE IF EXISTS event")
        db?.execSQL("DROP TABLE IF EXISTS service")
        db?.execSQL("DROP TABLE IF EXISTS cafe")
        db?.execSQL("DROP TABLE IF EXISTS shop")
        db?.execSQL("DROP TABLE IF EXISTS admin")
        onCreate(db)
    }
    fun getUser(login: String, password: String): Boolean {
        val db = this.readableDatabase
        val query = "SELECT * FROM admin WHERE login = ? AND password = ?"
        val cursor = db.rawQuery(query, arrayOf(login, password))

        val userExists = cursor.count > 0
        cursor.close()
        db.close()
        return userExists
    }
    fun getAllShops(): List<ShopDate> {
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM shop", null)
        val shops = mutableListOf<ShopDate>()
        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow("id_shop"))
                val image = cursor.getString(cursor.getColumnIndexOrThrow("image"))
                val detailImage = cursor.getString(cursor.getColumnIndexOrThrow("detailImageResId"))
                val title = cursor.getString(cursor.getColumnIndexOrThrow("title"))
                val description = cursor.getString(cursor.getColumnIndexOrThrow("description"))
                val schedule = cursor.getString(cursor.getColumnIndexOrThrow("workSchedule"))
                val phone = cursor.getString(cursor.getColumnIndexOrThrow("phone"))
                val social = cursor.getString(cursor.getColumnIndexOrThrow("socialLink"))

                shops.add(
                    ShopDate(
                        id = id,
                        imageResId = image,
                        detailImageResId = detailImage,
                        title = title,
                        description = description,
                        workSchedule = schedule,
                        phone = phone,
                        socialLink = social
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return shops
    }
    fun insertInitialShopsIfNeeded() {
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT COUNT(*) FROM shop", null)
        cursor.moveToFirst()
        val count = cursor.getInt(0)
        cursor.close()

        if (count == 0) {
            val initialShops = listOf(
                ShopDate(
                    0,
                    "cun",
                    "infacun",
                    "СИН",
                    "Бренд одежды...",
                    "Пн-Пт: 10:00 - 20:00\nСб-Вс: 11:00 - 18:00",
                    "+7 (900) 123-45-67",
                    "https://vk.com/sin_shop"
                ),
                ShopDate(
                    0,
                    "kari",
                    "infakari",
                    "КАРИ",
                    "№1 по продажам обуви...",
                    "Ежедневно: 9:00 - 21:00",
                    "+7 (901) 234-56-78",
                    "https://instagram.com/kari_official"
                ),
                ShopDate(
                    0,
                    "befree",
                    "infabefree",
                    "BEFREE",
                    "Молодёжные тренды и база...",
                    "Пн-Сб: 10:00 - 22:00\nВс: 11:00 - 19:00",
                    "+7 (902) 345-67-89",
                    "https://facebook.com/befree"
                ),
                ShopDate(
                    0,
                    "sokolov",
                    "infasokolov",
                    "SOKOLOV",
                    "Украшения и статус...",
                    "Пн-Пт: 10:00 - 20:00\nСб: 10:00 - 18:00\nВс: выходной",
                    "+7 (903) 456-78-90",
                    "https://sokolov.ru"
                ),
                ShopDate(
                    0,
                    "zarina",
                    "infazarina",
                    "ZARINA",
                    "Женственные и модные образы...",
                    "Ежедневно: 9:00 - 22:00",
                    "+7 (904) 567-89-01",
                    "https://instagram.com/zarina_official"
                )
            )
            initialShops.forEach { shop ->
                addShop(
                    detailImageResId = shop.detailImageResId,
                    title = shop.title,
                    description = shop.description,
                    workSchedule = shop.workSchedule,
                    image = shop.imageResId,
                    phone = shop.phone,
                    socialLink = shop.socialLink
                )
            }
        }
        db.close()
    }
    fun getShopById(id: Int): ShopDate? {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM shop WHERE id_shop = ?", arrayOf(id.toString()))
        var shop: ShopDate? = null
        if (cursor.moveToFirst()) {
            shop = ShopDate(
                id = cursor.getInt(cursor.getColumnIndexOrThrow("id_shop")),
                imageResId = cursor.getString(cursor.getColumnIndexOrThrow("image")),
                detailImageResId = cursor.getString(cursor.getColumnIndexOrThrow("detailImageResId")),
                title = cursor.getString(cursor.getColumnIndexOrThrow("title")),
                description = cursor.getString(cursor.getColumnIndexOrThrow("description")),
                workSchedule = cursor.getString(cursor.getColumnIndexOrThrow("workSchedule")),
                phone = cursor.getString(cursor.getColumnIndexOrThrow("phone")),
                socialLink = cursor.getString(cursor.getColumnIndexOrThrow("socialLink"))
            )
        }
        cursor.close()
        db.close()
        return shop
    }
    fun addShop(
        detailImageResId: String,
        title: String,
        description: String,
        workSchedule: String,
        image: String,
        phone: String,
        socialLink: String
    ): Boolean {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put("detailImageResId", detailImageResId)
            put("title", title)
            put("description", description)
            put("workSchedule", workSchedule)
            put("image", image)
            put("phone", phone)
            put("socialLink", socialLink)
        }
        return try {
            val result = db.insert("shop", null, values)
            result != -1L
        } catch (e: Exception) {
            Log.e("DbHelper", "Ошибка при добавлении магазина: ${e.message}")
            false
        } finally {
            db.close()
        }
    }
    fun deleteShopById(id: Int): Boolean {
        val db = this.writableDatabase
        return try {
            val rowsDeleted = db.delete("shop", "id_shop = ?", arrayOf(id.toString()))
            rowsDeleted > 0
        } catch (e: Exception) {
            e.printStackTrace()
            false
        } finally {
            db.close()
        }
    }
    fun updateShop(shop: ShopDate): Boolean {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put("title", shop.title)
            put("description", shop.description)
            put("workSchedule", shop.workSchedule)
            put("image", shop.imageResId)
            put("detailImageResId", shop.detailImageResId)
            put("phone", shop.phone)
            put("socialLink", shop.socialLink)
        }
        val result = db.update("shop", values, "id_shop=?", arrayOf(shop.id.toString()))
        db.close()
        return result > 0
    }
    fun getAllCafes(): List<CafeData> {
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM cafe", null)
        val cafes = mutableListOf<CafeData>()

        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow("id_cafe"))
                val image = cursor.getString(cursor.getColumnIndexOrThrow("image"))
                val detailImage = cursor.getString(cursor.getColumnIndexOrThrow("detailImageResId"))
                val title = cursor.getString(cursor.getColumnIndexOrThrow("title"))
                val description = cursor.getString(cursor.getColumnIndexOrThrow("description"))
                val schedule = cursor.getString(cursor.getColumnIndexOrThrow("workSchedule"))
                val phone = cursor.getString(cursor.getColumnIndexOrThrow("phone"))
                val social = cursor.getString(cursor.getColumnIndexOrThrow("socialLink"))

                cafes.add(
                    CafeData(
                        id = id,
                        imageResId = image,
                        detailImageResId = detailImage,
                        title = title,
                        description = description,
                        workSchedule = schedule,
                        phone = phone,
                        socialLink = social
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return cafes
    }
    fun getCafeById(id: Int): CafeData? {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM cafe WHERE id_cafe = ?", arrayOf(id.toString()))
        var cafe: CafeData? = null

        if (cursor.moveToFirst()) {
            cafe = CafeData(
                id = cursor.getInt(cursor.getColumnIndexOrThrow("id_cafe")),
                imageResId = cursor.getString(cursor.getColumnIndexOrThrow("image")),
                detailImageResId = cursor.getString(cursor.getColumnIndexOrThrow("detailImageResId")),
                title = cursor.getString(cursor.getColumnIndexOrThrow("title")),
                description = cursor.getString(cursor.getColumnIndexOrThrow("description")),
                workSchedule = cursor.getString(cursor.getColumnIndexOrThrow("workSchedule")),
                phone = cursor.getString(cursor.getColumnIndexOrThrow("phone")),
                socialLink = cursor.getString(cursor.getColumnIndexOrThrow("socialLink"))
            )
        }
        cursor.close()
        db.close()
        return cafe
    }
    fun addCafe(
        detailImageResId: String,
        title: String,
        description: String,
        workSchedule: String,
        image: String,
        phone: String,
        socialLink: String
    ): Boolean {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put("detailImageResId", detailImageResId)
            put("title", title)
            put("description", description)
            put("workSchedule", workSchedule)
            put("image", image)
            put("phone", phone)
            put("socialLink", socialLink)
        }
        return try {
            val result = db.insert("cafe", null, values)
            result != -1L
        } catch (e: Exception) {
            Log.e("DbHelper", "Ошибка при добавлении кафе: ${e.message}")
            false
        } finally {
            db.close()
        }
    }
    fun insertInitialCafesIfNeeded() {
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT COUNT(*) FROM cafe", null)
        cursor.moveToFirst()
        val count = cursor.getInt(0)
        cursor.close()
        if (count == 0) {
            val initialCafes = listOf(
                CafeData(
                    0,
                    "infarostics",
                    "rostics",
                    "ROSTICS",
                    "Сочные куриные блюда и картофель с напитками.",
                    "Ежедневно: 10:00 – 22:00",
                    "+7 (900) 123-45-67",
                    "https://vk.com/rostics"
                ),
                CafeData(
                    0,
                    "infapiroga",
                    "piroga",
                    "Пирога",
                    "Пироги, чай и домашняя выпечка.",
                    "Пн-Пт: 9:00 – 21:00\nСб-Вс: 10:00 – 20:00",
                    "+7 (901) 234-56-78",
                    "https://instagram.com/piroga_cafe"
                ),
                CafeData(
                    0,
                    "infaelka",
                    "elka",
                    "Ёлка",
                    "Кафе с уютной атмосферой и русской кухней.",
                    "Ежедневно: 11:00 – 23:00",
                    "+7 (902) 345-67-89",
                    "https://t.me/elka_cafe"
                ),
                CafeData(
                    0,
                    "ingaproferma",
                    "proferma",
                    "PROFERMA",
                    "Фермерские продукты и блюда на гриле.",
                    "Пн-Пт: 10:00 – 22:00\nСб-Вс: 11:00 – 21:00",
                    "+7 (903) 456-78-90",
                    "https://proferma.ru"
                ),
                CafeData(
                    0,
                    "infaxikali",
                    "xinkali",
                    "ХИНКАЛИ ХО",
                    "Настоящие хинкали и грузинская кухня.",
                    "Ежедневно: 12:00 – 23:00",
                    "+7 (904) 567-89-01",
                    "https://instagram.com/hinkali_ho"
                )
            )
            initialCafes.forEach { cafe ->
                addCafe(
                    detailImageResId = cafe.detailImageResId,
                    title = cafe.title,
                    description = cafe.description,
                    workSchedule = cafe.workSchedule,
                    image = cafe.imageResId,
                    phone = cafe.phone,
                    socialLink = cafe.socialLink
                )
            }
        }
    }
    fun deleteCafeById(id: Int): Boolean {
        val db = this.writableDatabase
        return try {
            val rowsDeleted = db.delete("cafe", "id_cafe = ?", arrayOf(id.toString()))
            rowsDeleted > 0
        } catch (e: Exception) {
            e.printStackTrace()
            false
        } finally {
            db.close()
        }
    }
    fun updateCafe(cafe: CafeData): Boolean {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put("title", cafe.title)
            put("description", cafe.description)
            put("workSchedule", cafe.workSchedule)
            put("image", cafe.imageResId)
            put("detailImageResId", cafe.detailImageResId)
            put("phone", cafe.phone)
            put("socialLink", cafe.socialLink)
        }
        val result = db.update("cafe", values, "id_cafe=?", arrayOf(cafe.id.toString()))
        db.close()
        return result > 0
    }
    fun getAllStocks(): List<StockData> {
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM stock", null)
        val stocks = mutableListOf<StockData>()
        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow("id_stock"))
                val image = cursor.getString(cursor.getColumnIndexOrThrow("image"))
                val detailImage = cursor.getString(cursor.getColumnIndexOrThrow("detailImageResId"))
                val title = cursor.getString(cursor.getColumnIndexOrThrow("title"))
                val description = cursor.getString(cursor.getColumnIndexOrThrow("description"))
                val schedule = cursor.getString(cursor.getColumnIndexOrThrow("workSchedule"))
                val phone = cursor.getString(cursor.getColumnIndexOrThrow("phone"))
                val social = cursor.getString(cursor.getColumnIndexOrThrow("socialLink"))
                val category = cursor.getString(cursor.getColumnIndexOrThrow("category"))
                stocks.add(
                    StockData(
                        id = id,
                        imageResId = image,
                        detailImageResId = detailImage,
                        title = title,
                        description = description,
                        workSchedule = schedule,
                        phone = phone,
                        socialLink = social,
                        category = category
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return stocks
    }
    fun insertInitialStocksIfNeeded() {
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT COUNT(*) FROM stock", null)
        cursor.moveToFirst()
        val count = cursor.getInt(0)
        cursor.close()
        if (count == 0) {
            val initialStocks = listOf(
                StockData(
                    0,
                    "kari", "infakari",
                    "Скидка до 50%", "Только до конца месяца — распродажа обуви.",
                    "10:00 – 22:00", "+7 (999) 111-22-33", "https://example.com/sale",
                    "Распродажа"
                ),
                StockData(
                    0,
                    "zarina", "infazarina",
                    "Новая коллекция", "Весенние новинки уже в магазине!",
                    "10:00 – 22:00", "+7 (999) 222-33-44", "https://example.com/new",
                    "Новая коллекция"
                ),
                StockData(
                    0,
                    "cropp", "infacropp",
                    "Открытие нового магазина", "Теперь и у нас — бренд cropp!",
                    "10:00 – 22:00", "+7 (999) 333-44-55", "https://example.com/opening",
                    "Новости"
                ),
                StockData(
                    0,
                    "milavista", "infamilavista",
                    "Купи 1 — получи 2", "Спец.предложение в отделе белья.",
                    "10:00 – 22:00", "+7 (999) 444-55-66", "https://example.com/offer",
                    "Спец.предложения"
                )
            )
            initialStocks.forEach { stock ->
                addStock(
                    detailImageResId = stock.detailImageResId,
                    title = stock.title,
                    description = stock.description,
                    workSchedule = stock.workSchedule,
                    image = stock.imageResId,
                    phone = stock.phone,
                    socialLink = stock.socialLink,
                    category = stock.category
                )
            }
        }
        db.close()
    }
    fun addStock(
        detailImageResId: String,
        title: String,
        description: String,
        workSchedule: String,
        image: String,
        phone: String,
        socialLink: String,
        category: String
    ): Boolean {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put("detailImageResId", detailImageResId)
            put("title", title)
            put("description", description)
            put("workSchedule", workSchedule)
            put("image", image)
            put("phone", phone)
            put("socialLink", socialLink)
            put("category", category)
        }
        return try {
            val result = db.insert("stock", null, values)
            result != -1L
        } catch (e: Exception) {
            Log.e("DbHelper", "Ошибка при добавлении акции: ${e.message}")
            false
        } finally {
            db.close()
        }
    }
    fun deleteStockById(id: Int): Boolean {
        val db = this.writableDatabase
        return try {
            val rowsDeleted = db.delete("stock", "id_stock = ?", arrayOf(id.toString()))
            rowsDeleted > 0
        } catch (e: Exception) {
            e.printStackTrace()
            false
        } finally {
            db.close()
        }
    }
    fun updateStock(stock: StockData): Boolean {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put("title", stock.title)
            put("description", stock.description)
            put("workSchedule", stock.workSchedule)
            put("image", stock.imageResId)
            put("detailImageResId", stock.detailImageResId)
            put("phone", stock.phone)
            put("socialLink", stock.socialLink)
            put("category", stock.category)
        }
        val result = db.update("stock", values, "id_stock=?", arrayOf(stock.id.toString()))
        db.close()
        return result > 0
    }
    fun getAllEvent(): List<EventData> {
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM event", null)
        val events = mutableListOf<EventData>()

        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow("id_event"))
                val image = cursor.getString(cursor.getColumnIndexOrThrow("image"))
                val detailImage = cursor.getString(cursor.getColumnIndexOrThrow("detailImageResId"))
                val title = cursor.getString(cursor.getColumnIndexOrThrow("title"))
                val description = cursor.getString(cursor.getColumnIndexOrThrow("description"))
                val date = cursor.getString(cursor.getColumnIndexOrThrow("date"))
                val phone = cursor.getString(cursor.getColumnIndexOrThrow("phone"))
                val social = cursor.getString(cursor.getColumnIndexOrThrow("socialLink"))
                val category = cursor.getString(cursor.getColumnIndexOrThrow("category"))

                events.add(
                    EventData(
                        id = id,
                        imageResId = image,
                        detailImageResId = detailImage,
                        title = title,
                        description = description,
                        date = date,
                        phone = phone,
                        socialLink = social,
                        category = category
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return events
    }
    fun insertInitialEventsIfNeeded() {
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT COUNT(*) FROM event", null)
        cursor.moveToFirst()
        val count = cursor.getInt(0)
        cursor.close()

        if (count == 0) {
            val events = listOf(
                EventData(
                    0, "event", "infaevent",
                    "Фестиваль еды", "День угощений и дегустаций на фуд-корте",
                    "1 июня весь день!", "+7 (999) 555-11-22", "https://example.com/foodfest",
                    "Предстоящие"
                ),
                EventData(
                    0,
                    "event2",
                    "infaevent2",
                    "Танцевальный батл",
                    "Лучшие танцоры города сразятся в жарких батлах за титул чемпиона. Приходи поддержать участников и зарядиться энергией танца!",
                    "12 июня в 15:00",
                    "+7 (999) 888-77-66",
                    "https://example.com/dancebattle",
                    "Прошедшие"
                )
            )
            events.forEach { event ->
                addEvent(
                    image = event.imageResId,
                    detailImageResId = event.detailImageResId,
                    title = event.title,
                    description = event.description,
                    date = event.date,
                    phone = event.phone,
                    socialLink = event.socialLink,
                    category = event.category
                )
            }
        }
        db.close()
    }
    fun addEvent(
        image: String,
        detailImageResId: String,
        title: String,
        description: String,
        date: String,
        phone: String,
        socialLink: String,
        category: String
    ): Boolean {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put("image", image)
            put("detailImageResId", detailImageResId)
            put("title", title)
            put("description", description)
            put("date", date)
            put("phone", phone)
            put("socialLink", socialLink)
            put("category", category)
        }
        return try {
            val result = db.insert("event", null, values)
            result != -1L
        } catch (e: Exception) {
            Log.e("DbHelper", "Ошибка при добавлении мероприятия: ${e.message}")
            false
        } finally {
            db.close()
        }
    }
    fun deleteEventById(id: Int): Boolean {
        val db = this.writableDatabase
        return try {
            val rowsDeleted = db.delete("event", "id_event = ?", arrayOf(id.toString()))
            rowsDeleted > 0
        } catch (e: Exception) {
            e.printStackTrace()
            false
        } finally {
            db.close()
        }
    }
    fun updateEvent(event: EventData): Boolean {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put("image", event.imageResId)
            put("detailImageResId", event.detailImageResId)
            put("title", event.title)
            put("description", event.description)
            put("date", event.date)
            put("phone", event.phone)
            put("socialLink", event.socialLink)
            put("category", event.category)
        }
        val result = db.update("event", values, "id_event = ?", arrayOf(event.id.toString()))
        db.close()
        return result > 0
    }
    fun getAllServices(): List<ServiceData> {
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM service", null)
        val services = mutableListOf<ServiceData>()

        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow("id_service"))
                val image = cursor.getString(cursor.getColumnIndexOrThrow("image"))
                val detailImage = cursor.getString(cursor.getColumnIndexOrThrow("detailImageResId"))
                val title = cursor.getString(cursor.getColumnIndexOrThrow("title"))
                val description = cursor.getString(cursor.getColumnIndexOrThrow("description"))
                val schedule = cursor.getString(cursor.getColumnIndexOrThrow("workSchedule"))
                val phone = cursor.getString(cursor.getColumnIndexOrThrow("phone"))
                val social = cursor.getString(cursor.getColumnIndexOrThrow("socialLink"))
                services.add(
                    ServiceData(
                        id = id,
                        imageResId = image,
                        detailImageResId = detailImage,
                        title = title,
                        description = description,
                        workSchedule = schedule,
                        phone = phone,
                        socialLink = social
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return services
    }
    fun addService(
        detailImageResId: String,
        title: String,
        description: String,
        workSchedule: String,
        image: String,
        phone: String,
        socialLink: String
    ): Boolean {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put("detailImageResId", detailImageResId)
            put("title", title)
            put("description", description)
            put("workSchedule", workSchedule)
            put("image", image)
            put("phone", phone)
            put("socialLink", socialLink)
        }
        return try {
            val result = db.insert("service", null, values)
            result != -1L
        } catch (e: Exception) {
            Log.e("DbHelper", "Ошибка при добавлении услуги: ${e.message}")
            false
        } finally {
            db.close()
        }
    }
        fun insertInitialServicesIfNeeded() {
            val db = this.readableDatabase
            val cursor = db.rawQuery("SELECT COUNT(*) FROM service", null)
            cursor.moveToFirst()
            val count = cursor.getInt(0)
            cursor.close()
            if (count == 0) {
                val initialServices = listOf(
                    ServiceData(
                        0, "clining", "infaclining",
                        "Чистка одежды", "Профессиональная химчистка и стирка одежды.",
                        "Пн-Вс: 10:00 – 21:00",
                        "+7 (900) 111-22-33",
                        "https://vk.com/cleaning_service"
                    ),
                    ServiceData(
                        0, "remont", "infaremont",
                        "Ремонт обуви", "Быстрый и качественный ремонт обуви.",
                        "Пн-Пт: 9:00 – 20:00\nСб: 10:00 – 18:00",
                        "+7 (901) 222-33-44",
                        "https://instagram.com/shoe_repair"
                    ),
                    ServiceData(
                        0, "beauty", "infabeauty",
                        "Салон красоты", "Услуги парикмахера, маникюр, педикюр и косметология.",
                        "Ежедневно: 10:00 – 21:00",
                        "+7 (902) 333-44-55",
                        "https://vk.com/beauty_salon"
                    )
                )
                initialServices.forEach { service ->
                    addService(
                        detailImageResId = service.detailImageResId,
                        title = service.title,
                        description = service.description,
                        workSchedule = service.workSchedule,
                        image = service.imageResId.toString(),
                        phone = service.phone,
                        socialLink = service.socialLink
                    )
                }
            }
            db.close()
        }
        fun getServiceById(id: Int): ServiceData? {
            val db = readableDatabase
            val cursor =
                db.rawQuery("SELECT * FROM service WHERE id_service = ?", arrayOf(id.toString()))
            var service: ServiceData? = null
            if (cursor.moveToFirst()) {
                service = ServiceData(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow("id_service")),
                    imageResId = cursor.getString(cursor.getColumnIndexOrThrow("image")),
                    detailImageResId = cursor.getString(cursor.getColumnIndexOrThrow("detailImageResId")),
                    title = cursor.getString(cursor.getColumnIndexOrThrow("title")),
                    description = cursor.getString(cursor.getColumnIndexOrThrow("description")),
                    workSchedule = cursor.getString(cursor.getColumnIndexOrThrow("workSchedule")),
                    phone = cursor.getString(cursor.getColumnIndexOrThrow("phone")),
                    socialLink = cursor.getString(cursor.getColumnIndexOrThrow("socialLink"))
                )
            }
            cursor.close()
            db.close()
            return service
        }
        fun deleteServiceById(id: Int): Boolean {
            val db = this.writableDatabase
            return try {
                val rowsDeleted = db.delete("service", "id_service = ?", arrayOf(id.toString()))
                rowsDeleted > 0
            } catch (e: Exception) {
                e.printStackTrace()
                false
            } finally {
                db.close()
            }
        }
        fun updateService(service: ServiceData): Boolean {
            val db = this.writableDatabase
            val values = ContentValues().apply {
                put("title", service.title)
                put("description", service.description)
                put("workSchedule", service.workSchedule)
                put("image", service.imageResId)
                put("detailImageResId", service.detailImageResId)
                put("phone", service.phone)
                put("socialLink", service.socialLink)
            }
            val result =
                db.update("service", values, "id_service=?", arrayOf(service.id.toString()))
            db.close()
            return result > 0
        }
    }
