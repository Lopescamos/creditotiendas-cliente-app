# Estado — project-setup

Scaffold compartido por todas las features del cliente. No cubre
ninguna US directamente; es base técnica.

## Model (dejado por el agente model)

### DTOs (`model/beans/`)
Calcados 1:1 de `docs/contrato-api.md`, uno o varios por archivo:

- `Auth.kt` — `SignInRequest`, `SignInResponse`, `MeResponse`.
- `CreditProfile.kt` — `CreditProfileResponse`.
- `CreditSale.kt` — `CreditSaleResponse`, `PaymentPlanResponse`.
- `Installment.kt` — `InstallmentResponse` + enum/estado.
- `Payment.kt` — `PaymentDueResponse`, `PaymentResponse`,
  `RegisterPaymentRequest`.
- `Product.kt` — `ProductResponse`.
- `PurchaseRequest.kt` — `PurchaseRequestEligibilityResponse`,
  `CreatePurchaseRequest`, `SaleLineItem`, `PurchaseRequestResponse`.
- `AccountStatement.kt` — `AccountStatementResponse`.

### Cliente de red (`model/client/`)
- `RetrofitClient.kt` — singleton, `BASE_URL = BuildConfig.BASE_URL`
  (definido por build type, ver "Actualizaciones post-cierre" más
  abajo — ya no es una constante fija). Expone `create(context):
  WebService` y las claves de `SharedPreferences` (`ct_prefs`,
  `auth_token`, `user_id`, `user_email`, `user_name`).
- `AuthInterceptor.kt` — inyecta `Authorization: Bearer <token>` en
  cada request leyendo el token del `SharedPreferences`.

### Contrato Retrofit (`model/response/WebService.kt`)
Interfaz **completa** con todos los endpoints que la app consume
(decisión explícita: no se hace crecer por feature, igual que
`app.routes.ts` en el web). 16 métodos cubren IAM, Credit Management,
Store Management y Billing.

## View (dejado por el agente view — parcial, solo lo compartido)

### Componentes compartidos (`view/Components.kt`)
- `CtCard`, `CtBadge`, `CtPrimaryButton`, `CtSecondaryButton`,
  `CtTextField`, `CtSectionTitle`, `BottomTabBar`, `TopAppBarCt`.
- Se decidió mover `Components.kt` de `feature/navigation` a
  `feature/project-setup` para que las ramas intermedias
  (`feature/auth`, `feature/account`, …) compilen al introducir sus
  pantallas antes de que `feature/navigation` exista.

### Tema (`ui/theme/`)
- `Color.kt`, `Theme.kt`, `Type.kt` afinados — paleta y tipografía del
  producto ya definidas, no requieren más retoques por feature.

### Application class
- `CreditoTiendasApp.kt` — `android.app.Application` con singleton
  `instance`. Declarada en `AndroidManifest.xml` (`android:name`).

## Pendiente en la rama

Nada — todos los commits de scaffold entran en esta rama. Lo demás
(ViewModels, pantallas, Navigate, MainActivity wiring) corresponde a
sus features respectivas.

## Actualizaciones post-cierre

- **`BASE_URL` por build type**: ya no es una constante fija en
  `RetrofitClient.kt`, es `buildConfigField` en `app/build.gradle.kts`.
  Ambas variantes (`debug` y `release`) apuntan hoy a
  `https://credito-tiendas.onrender.com/` (backend ya desplegado, con
  datos reales) para correr/demostrar la app sin depender de Docker
  local — ver `README.md` para cómo volver a apuntar a un backend
  local si se necesita.
- **Timeouts**: `connectTimeout`/`readTimeout`/`writeTimeout` subidos
  a 30/60/60s en `RetrofitClient.kt` — Render (plan free) duerme la
  instancia y la primera petición que la despierta puede tardar
  varias decenas de segundos.
- **Suite de tests arreglada**: el JDK por defecto del entorno (26) es
  demasiado nuevo para el ByteBuddy que trae `mockito-core:5.11.0` —
  Mockito no podía mockear nada y 27 de 31 tests fallaban. Se fijó un
  Gradle toolchain (`tasks.withType<Test>` en `app/build.gradle.kts`)
  que corre las tareas `Test` en JDK 21, resuelto automáticamente por
  el plugin `foojay-resolver-convention` ya presente en
  `settings.gradle.kts` (no hace falta tener JDK 21 preinstalado).
  Esto expuso dos bugs aparte, ya corregidos: `doThrow(IOException)`
  sobre funciones `suspend` (Mockito lo rechaza por ser excepción
  checked no declarada — se cambió a `doAnswer { throw ... }` en los
  6 tests que lo usaban) y un filtro de reflexión en
  `PaymentViewModelTest` que no excluía el campo estático `$stable`
  que el compilador de Compose agrega a toda data class del módulo.
