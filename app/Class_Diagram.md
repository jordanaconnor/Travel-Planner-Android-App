+---------------------+                 +--------------------+               +--------------------+
|        User         |<--------------->|       userDAO      |<------------->|    AppDatabase     |
|-------------------- |    (Entity)     |--------------------|   (Room)      |--------------------|
| - id: long          |                 | + insert(User):long|               | + userDAO():userDAO|
| - username: String  |                 | + findByUsername(  |               | + vacationDAO():   |
| - passwordHash:Str  |                 |     u: String):User|               |     vacationDAO    |
| - salt: String      |                 | + update(User):void|               | + excursionDAO():  |
| - failedAttempts:int|                 +--------------------+               |     excursionDAO   |
| - lockedUntil: long |                                                      +--------------------+
+---------------------+                                                         ^
                                                                                |
                                            +---------------------------+--------------------------+
                                            |               AppDatabaseSingleton                   |
                                            |------------------------------------------------------|
                                            | + get(ctx: Context): AppDatabase                     |
                                            +------------------------------------------------------+

                                         (Repository uses DAOs for data operations)
+--------------------+                 +----------------------+         +--------------------------+
|     vacations      |<--------------->|    vacationDAO       |<------- |        Repository        |
|--------------------|    (Entity)     |----------------------|         |--------------------------|
| - vacationsID: int |                 | + insert(v): long    |         | + getAllVacations():List |
| - title: String    |                 | + update(v): void    |         | + addVacation(v):void    |
| - notes: String    |                 | + delete(v): void    |         | + updateVacation(v)      |
| - lodging: String  |                 | + getAll(): List     |         | + deleteVacation(v)      |
| - price: double    |                 | + getById(id): v     |         | + getExcursionsFor(vId)  |
| - startDate: String|                 | + searchByTitle(...) |         | + addExcursion(e)        |
| - endDate: String  |                 | + searchByKeyword(..)|         | ...                      |
+--------------------+                 +----------------------+         +--------------------------+
1  | has many                                                                            ^
   v                                                                                     |
+--------------------+                 +--------------------+                            |
|     excursions     |<--------------->|    excursionDAO    |----------------------------+
|--------------------|    (Entity)     |--------------------|
| - excursionsID:int |                 | + insert(e): long  |
| - vacationsID: int |                 | + update(e): void  |
| - excursionTitle:  |                 | + delete(e): void  |
|     String         |                 | + getAll(): List   |
| - excursionDate:   |                 | + getById(id): e   |
|     String         |                 | + getForVacation(  |
+--------------------+                 |     vId): List     |
                                       +--------------------+























































