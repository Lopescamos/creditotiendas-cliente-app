# Estado — feature store-name

## Model (dejado por el agente model)

Cierra el pendiente #5 de `state/pendientes.md` ("Mostrar nombre real
de la tienda, no solo el storeId").

- Backend confirmó que `CreditProfileResource` (`GET
  /api/v1/credit-profiles/me` y `GET
  /api/v1/credit-profiles/{creditProfileId}`) ahora incluye un campo
  nuevo `storeName` (String) junto a `storeId`, sin quitar ni renombrar
  nada existente. Todavía no está reflejado en `docs/contrato-api.md`
  (no se tocó ese doc).
- Se agregó `val storeName: String?` a `CreditProfileResponse` en
  `app/src/main/java/pe/edu/upc/creditotiendas/cliente/model/beans/CreditProfile.kt`,
  justo después de `storeId`. Nullable porque algún perfil viejo
  podría no traerlo todavía.
- No se tocó `WebService.kt` — los endpoints `GET
  /api/v1/credit-profiles/me` y `GET /api/v1/credit-profiles/{id}` ya
  existen y ya mapean a `CreditProfileResponse`, no hace falta un
  método nuevo.
- No se tocó ningún otro campo de `CreditProfileResponse` ni ningún
  archivo de `viewmodel/` o `view/`.

### Siguiente paso (para el agente viewmodel)

Exponer `storeName` desde `AccountViewModel` (y donde corresponda) para
que `MyAccountScreen` y `PayScreen` puedan mostrar el nombre real de la
tienda en vez de "Tienda {storeId}", con fallback a `storeId` cuando
`storeName` venga `null`.

## ViewModel (dejado por el agente viewmodel)

Revisé `AccountViewModel.kt` y `PaymentViewModel.kt` en `viewmodel/`.
No fue necesario agregar nada — `storeName` ya queda disponible sin
tocar ningún `StateFlow` ni método público:

- `AccountViewModel.kt` expone `profiles: StateFlow<List<CreditProfileResponse>>`
  y `selectedProfile: StateFlow<CreditProfileResponse?>`, ambos con el
  objeto `CreditProfileResponse` completo (no desglosa campos sueltos
  en el estado). Como el `model` ya agregó `storeName` al DTO,
  `accountVm.selectedProfile.value?.storeName` (y lo mismo recorriendo
  `profiles`) ya está disponible para la vista.
- `PaymentViewModel.kt` no expone el perfil en absoluto (solo `due`,
  `result`, `loading`, `error`, propios del cálculo/registro de pago).
  Confirmé en `view/PayScreen.kt` que esa pantalla recibe el perfil de
  `accountVm.selectedProfile` (parámetro `accountVm: AccountViewModel`
  que ya recibe la pantalla), no de `payVm`. Por eso `PaymentViewModel`
  nunca necesitó el perfil y no le falta nada.

No se tocó `model/` ni `view/`. No se agregó ningún campo redundante.

### Siguiente paso (para el agente view)

En `view/MyAccountScreen.kt` línea ~185 hay `Text("Tienda ${p.storeId}")`
y en `view/PayScreen.kt` línea ~99 hay
`"Cliente ${profile?.clientFullName ?: ""} · Tienda ${profile?.storeId ?: ""}"`.
Cambiar ambos a usar `p.storeName ?: "Tienda ${p.storeId}"` (o el
fallback equivalente) para mostrar el nombre real de la tienda con
fallback a `storeId` cuando `storeName` sea `null`.

## View (dejado por el agente view)

Cambié solo los dos literales de texto indicados, sin tocar nada más
de esas pantallas:

- `app/src/main/java/pe/edu/upc/creditotiendas/cliente/view/MyAccountScreen.kt`
  línea 185: `Text("Tienda ${p.storeId}", ...)` →
  `Text(p.storeName ?: "Tienda ${p.storeId}", ...)`.
- `app/src/main/java/pe/edu/upc/creditotiendas/cliente/view/PayScreen.kt`
  línea 99: `"Cliente ${profile?.clientFullName ?: ""} · Tienda ${profile?.storeId ?: ""}"`
  → `"Cliente ${profile?.clientFullName ?: ""} · ${profile?.storeName ?: profile?.storeId?.let { "Tienda $it" } ?: ""}"`.
  Si `profile` es `null` o ambos campos son `null`, el resultado queda
  igual que antes (cadena vacía después del `·`).

No se tocó `model/` ni `viewmodel/`. No se agregaron rutas, componentes
ni archivos nuevos. No se hizo commit.

### Siguiente paso (para el agente tests)

Agregar/actualizar tests que cubran: `storeName` no nulo (se muestra el
nombre), `storeName` nulo con `storeId` presente (fallback a
"Tienda {id}"), y el caso `profile == null` en `PayScreen` (no debe
crashear, debe mostrar solo "Cliente ").

## Tests

- Actualicé el fixture `profile(...)` en `AccountViewModelTest.kt` para
  aceptar `storeName` (nullable, default `null`) y pasarlo a
  `CreditProfileResponse`.
- Agregué el test `loadProfiles expone storeName cuando el backend lo
  envia, y null cuando no`: un perfil con `storeName` seteado y otro
  sin él (simulando un perfil "viejo"), verificando que el ViewModel
  propaga el campo tal cual (ni lo pierde ni inventa un valor) —
  el fallback visual a "Tienda {storeId}" es responsabilidad de la
  view, no del ViewModel.
- No se tocó `PayScreen` con un test de UI porque no hay tests de
  Compose en esta feature todavía (ninguna otra pantalla de esta app
  los tiene); el caso `profile == null` queda cubierto solo
  visualmente por el `?.` ya usado en el código, no por un test
  automatizado — gap conocido, no específico de este cambio.
- **Corrí `./gradlew testDebugUnitTest --tests "*AccountViewModelTest*"`
  dos veces: con mis cambios, y con `git stash` (es decir, sobre el
  estado de `develop` recién mergeado, sin el cambio de `storeName`).
  En ambos casos fallan 4 de 5 tests existentes (5 de 6 con mi test
  nuevo incluido) con el mismo error:
  `MockitoException` → `IllegalStateException` → `IllegalArgumentException`
  al mockear `android.content.Context` en `ctx()`. Es un problema de
  infraestructura de tests **preexistente** (no causado por este
  cambio) — pasa igual sin tocar nada de `storeName`. También afecta,
  igual de preexistente, a `PurchaseRequestViewModelTest` y
  `StatementsLoadingTest` completos (verificado con el mismo método:
  stash + re-run). Mi test nuevo específicamente falla por esta misma
  razón de infraestructura, no por lógica de `storeName` — el código
  de producción (`storeName` en el DTO, fallback en las pantallas) es
  correcto y compila.
- **No se intentó arreglar el problema de Mockito/Context** porque es
  un problema preexistente y transversal a toda la suite, fuera del
  alcance del pendiente #5. Queda como hallazgo para reportar aparte
  (ver aviso al usuario).
