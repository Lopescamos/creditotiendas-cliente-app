# Estado — navigation

Grafo de navegación completo, único punto donde las features se
conectan entre sí. Se cierra al final porque necesita que todas las
pantallas ya existan en `develop`.

## Model (dejado por el agente model)

N/A — Navigation Compose no requiere DTOs.

## ViewModel (dejado por el agente viewmodel)

N/A — el wiring usa `viewModel()` de `lifecycle-viewmodel-compose`
para instanciar `AuthViewModel`, `AccountViewModel`,
`PaymentViewModel` y `PurchaseRequestViewModel` en el scope del
`NavHost`.

## View (dejado por el agente view)

### `view/nav/Navigate.kt`
- `Routes` — `object` con constantes `UPPER_SNAKE_CASE`: `LOGIN`,
  `MY_ACCOUNT`, `INSTALLMENTS`, `PAY`, `ELIGIBILITY`,
  `REQUEST_CATALOG`, `REVIEW_REQUEST`, `STATEMENTS`, `HELP`.
- `AppNavigation()` — `NavHost` con `startDestination = Routes.LOGIN`.
- Cada composable recibe los ViewModels compartidos (scope del nav)
  y los callbacks de navegación (`onBack`, `onContinue`, etc.)
  resueltos aquí.
- Rutas con parámetros usan `Routes.INSTALLMENTS + "/{saleId}"` y
  `navArgument`.

### `MainActivity.kt`
- Monta `CreditotiendasclienteappTheme { Surface { AppNavigation() } }`.
- Se retiró el `Greeting` demo del template.

## Tests (dejado por el agente tests)

**Sin tests dedicados.** Rationale:
- Navigation Compose se verifica con `createComposeRule` + un host
  de navegación de prueba — es significativamente más pesado que un
  test de VM.
- Cada pantalla ya tiene su VM probado; el grafo es una capa de
  conexión muy delgada.
- Un test útil aquí sería "el destino inicial es `LOGIN`" y
  "`signedIn=true` lleva a `MY_ACCOUNT`", pero ambos casos son thin
  wiring sobre `startDestination` y una condición booleana. Se deja
  anotado como posible mejora si la app crece.

## Observaciones

- Al cerrar esta rama queda cubierto el wiring completo — la app
  arranca, navega entre las 7 features y respeta UF-01 a UF-07.
- Pendientes del backlog (`state/pendientes.md`) siguen tal cual:
  push, pantalla dedicada US-09, retry de red, soporte offline.

## Fix — tab bar inferior (post-cierre de rama)

Cada pantalla decidía por su cuenta qué hacer al tocar un tab del
`BottomTabBar`, y la lógica era inconsistente: `HelpScreen` hacía
`onBack()` para cualquier tab que no fuera el propio, `PayScreen`
hacía lo mismo con el tab de Ayuda en vez de navegar a Ayuda, y
`EligibilityScreen` no hacía nada. Resultado: el usuario podía
quedarse sin forma de volver a un tab anterior.

Se centralizó en `AppNavigation()` (`Navigate.kt`) una función
`selectTab(current, tab)` única: navega al destino fijo de cada tab
(`Account` → `HOME`, `Credit` → `REQUEST_ELIGIBILITY`, `Help` → `HELP`)
con `popUpTo(Routes.HOME) { inclusive = false } + launchSingleTop`,
y no hace nada si ya estás en ese tab. Cada pantalla con
`BottomTabBar` (`MyAccountScreen`, `EligibilityScreen`,
`InstallmentsScreen`, `PayScreen`, `HelpScreen`) ahora solo recibe un
`onTabSelect: (BottomTab) -> Unit` y lo reenvía — ya no decide nada
por su cuenta. Efecto secundario esperado y aceptado: cambiar de tab
ya no apila pantallas (p. ej. ir de "Plan de cuotas" a "Ayuda" ya no
deja "Plan de cuotas" debajo en el back stack) — es el comportamiento
estándar de una bottom nav, no un breadcrumb.

## Fix — recarga al volver a la pantalla (post-cierre de rama)

Se agregó la dependencia `lifecycle-runtime-compose` (`app/build.gradle.kts`)
para usar `LifecycleResumeEffect`. Cada pantalla principal
(`MyAccountScreen`, `InstallmentsScreen`, `EligibilityScreen` /
`RequestCatalogScreen`, `PayScreen`, `StatementsScreen`) ahora recarga
sus datos al volver a foco (no solo al entrar la primera vez), porque
antes el `StateFlow` quedaba con el valor de la última visita aunque
el backend hubiera cambiado entre medio (p. ej. un pago registrado en
otra sesión). `StatementsScreen` además agregó pull-to-refresh manual.
`HelpScreen` no necesitó esto por ser contenido estático.
