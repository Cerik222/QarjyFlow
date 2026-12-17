# QarjyFlow

Мультивалютты жеке қаржы есебі (Android, Kotlin, Jetpack Compose).

- Кіріс пен шығысты кез келген валютада енгізу, барлығы Room-да сақталады.
- Валюта бағамы [open.er-api.com](https://open.er-api.com) API-інен алынады және Room-да кэштеледі.
- Баланс пен аналитика таңдалған негізгі валютада есептеледі (KZT, USD, EUR …).
- Санат бойынша шығыс аналитикасы (`groupingBy`), «Осы ай» / «Барлық уақыт» сүзгісі.
- Валюта конвертері және бағамды іздеу.
- Интернетсіз де жұмыс істейді: экран тек Room-нан оқиды (offline-first).
- Басты экран: жалпы баланс, «Осы айда келді / кетті», ең үлкен 3 шығыс санаты, күн бойынша операциялар, сырғытып жою.
- Аналитика: дөңгелек диаграмма (санаттар), соңғы 6 айдың графигі, өткен аймен салыстыру (▲/▼).
- Кеңестер: ең үлкен санат, өскен санат, шығыс кірістен асса ескерту, жинақ үлесі (50/30/20), ай соңына болжам.
- Алғаш ашқанда 3 айлық мысал деректер қосылады (мәзірден бір батырмамен өшіріледі).

Идеялар Kaspi.kz «Аналитика» бөлімінен (санаттар бойынша шығыс, айлық салыстыру) және CoinKeeper, Monefy сияқты
қолданбалардан (донат-диаграмма, жылдам қосу, кеңестер) алынды.

## Технологиялар

| Бөлім | Не қолданылды |
|---|---|
| UI | Jetpack Compose, Material 3, Navigation Compose |
| Архитектура | MVVM: ViewModel + StateFlow + Repository, sealed UiState |
| Асинхрондық | Kotlin Coroutines, Flow (`combine`, `debounce`, `stateIn`), SharedFlow |
| Желі | Retrofit, OkHttp (таймаут, кэш, HttpLoggingInterceptor) , Gson |
| Дерекқор | Room (Entity, DAO, TypeConverter, Migration 1→2) |
| Фондық жұмыс | WorkManager (`CoroutineWorker`, 12 сағат сайын, тек интернет болғанда) |
| DI | Қолмен `AppContainer` + `ViewModelProvider.Factory` |
| Сапа | JUnit, kotlinx-coroutines-test, LeakCanary, StrictMode, R8 |

## Құрылымы

```
kz.qarjyflow
├── QarjyApp.kt              – Application: AppContainer, StrictMode, WorkManager
├── MainActivity.kt          – жалғыз Activity
├── di/AppContainer.kt       – OkHttp, Retrofit, Room, репозиторийлер
├── domain/                  – таза Kotlin: модельдер, CurrencyConverter, Analytics
├── data/
│   ├── remote/              – RatesApi (Retrofit), DTO
│   ├── local/               – QarjyDatabase, DAO, Entity, Converters
│   ├── mapper/              – Dto → Entity → доменді модель
│   └── repository/          – Transaction/Rates/Settings репозиторийлері
├── worker/RatesSyncWorker   – фонда бағамды жаңарту
├── util/                    – кеңейту функциялары, retryWithBackoff
└── ui/                      – Compose экрандары мен ViewModel-дер
    ├── home/  add/  rates/  analytics/
    ├── components/          – Loading/Error/Empty күйлері, ашылмалы тізім
    ├── navigation/          – NavHost + төменгі навигация
    └── theme/
```

Деректер ағыны (offline-first):

```
API ──Retrofit──▶ RatesRepository ──upsert──▶ Room ──Flow──▶ ViewModel (StateFlow) ──▶ Compose
                         ▲                                        │
                         └──────────── refresh() ◀────────────────┘
```

## Іске қосу

1. Android Studio-да жобаны ашыңыз (File → Open → QarjyFlow папкасы).
2. Gradle Sync аяқталғанша күтіңіз.
3. Эмулятор не телефонды таңдап, ▶ Run басыңыз.

Тесттер: `./gradlew testDebugUnitTest` (не Android Studio-да `app/src/test` → Run Tests).

Release APK: Build → Generate Signed App Bundle / APK. Keystore файлын репозиторийге салмаңыз (`.gitignore`-да бар).

## Қателерді өңдеу

| Жағдай | Не болады |
|---|---|
| Интернет жоқ (`IOException`) | 3 рет backoff-пен қайталанады, кэш көрсетіледі, «Интернет жоқ» хабарламасы |
| Таймаут (`SocketTimeoutException`, `withTimeoutOrNull`) | «Сервер жауап бермеді» хабарламасы |
| Сервер қатесі (`HttpException`) | «Сервер қатесі» хабарламасы |
| Бос жауап | «Сервер бос жауап қайтарды» |
| Кэш бос және қате | Толық экранды қате + «Қайталау» батырмасы |
