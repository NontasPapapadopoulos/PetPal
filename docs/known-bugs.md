# Known bugs

Found while writing the unit and UI tests (December 2026). None of them are fixed.
Line numbers are from the day this was written and may move.

**How sure**

- **Confirmed**: a temporary test on the emulator failed because of it.
- **From code**: found by reading the code, not reproduced yet.

| # | Bug | How sure | Tested manually |
|---|-----|----------|-----------------|
| 1 | Editing a medicine loses its pet | Confirmed | [ ] |
| 2 | Editing a finished medicine marks it as not done | Confirmed | [ ] |
| 3 | A failed login shows no error | Confirmed | [ ] |
| 4 | Notifications are in the wrong order | Confirmed | [ ] |
| 5 | Settings are not deleted with the account | From code | [ ] |
| 6 | Possible crash when signed out | From code | [ ] |
| 7 | Settings errors look like a reset | From code | [ ] |
| 8 | Failed actions show no message | From code | [ ] |
| 9 | Home is empty if only one request fails | From code | [ ] |
| 10 | A long medicine list can't be scrolled | From code | [ ] |
| 11 | The old login error stays in the state | From code | [ ] |

## Confirmed

### 1. Editing a medicine loses its pet

- **Where:** `ui/screen/MedicineScreen.kt:138`
- **Cause:** `selectedPetId` uses `remember()` without a key, so it keeps the empty pet id from before the medicine loaded. The update is then sent with `petId = ""`.
- **To test:** open an existing medicine, change its name and save.
- **Expected:** the change is saved and the screen closes.
- **Probably happens:** Firestore rejects the empty id, nothing is saved, and no error is shown (see bug 8). The test only confirmed the empty pet id, not the Firestore part.
- **Possible fix:** `remember(content.medicine.petId)`, like the other fields.

### 2. Editing a finished medicine marks it as not done

- **Where:** `ui/screen/MedicineScreen.kt:284`
- **Cause:** a new `Medicine` is built on save without `done`, so it goes back to `false`. `ownerId` is also cleared.
- **To test:** mark a medicine as done, open it from the History tab, change something and save. Bug 1 may block the save, so fix that one first.
- **Expected:** it stays in History.
- **Possible fix:** build it with `content.medicine.copy(...)`.

### 3. A failed login shows no error

- **Where:** `ui/screen/LoginScreen.kt`, `presentation/LoginViewModel.kt:43`
- **Cause:** the ViewModel puts the error in `state.error`, but the screen never displays it.
- **To test:** sign in with a wrong password.
- **Expected:** an error message.

### 4. Notifications are in the wrong order

- **Where:** `ui/screen/NotificationsScreen.kt:97`
- **Cause:** dates are sorted as `dd/MM/yyyy` text, so 05/01/2027 comes before 28/12/2026.
- **To test:** give one pet two medicines, dated 28/12/2026 and 05/01/2027, and open Notifications.
- **Expected:** the December one is first.

## From code

### 5. Settings are not deleted with the account

- **Where:** `data/UserDataRepository.kt`, `deleteAccount`
- **Cause:** it deletes the medicines, pets and profile, but not the user's document in the `settings` collection.
- **To test:** change a setting with a throwaway account, delete the account, then look in the Firebase console under Firestore > `settings`.
- **Expected:** no document with that user's id.
- **Before fixing:** check that the Firestore security rules let users delete their own `settings` document. Otherwise account deletion could stop halfway.

### 6. Possible crash when signed out

- **Where:** `data/PetDataRepository.kt:25`, `data/UserDataRepository.kt:24`
- **Cause:** "not authenticated" is thrown before the flow starts, so `FlowUseCase` can't turn it into a `Result.failure`. `HomeViewModel`, `MedicineViewModel` and `SettingsViewModel` make these calls while they are being created.
- **To test:** hard to trigger by hand, because the app checks for a signed-in user at startup. It needs one of these screens to open after the session has ended, for example if the account was disabled or deleted in the Firebase console.
- **Expected:** no crash.

### 7. Settings errors look like a reset

- **Where:** `data/SettingsDataRepository.kt:30`
- **Cause:** any error while reading the settings returns the default settings.
- **To test:** hard to trigger by hand; it needs a read error, such as security rules that block `settings`.
- **Expected:** an error, not default values that look like the user's own.
- **Risk:** changing one setting while the defaults are showing would save the other defaults too.

### 8. Failed actions show no message

- **Where:** these have an empty `onFailure`:
  - `presentation/MedicineViewModel.kt:83` and `:93` (add and update medicine)
  - `presentation/PetViewModel.kt:55` and `:65` (add and update pet)
  - `presentation/SettingsViewModel.kt:106` and `:136` (change a setting, sign out)
  - `presentation/RegisterViewModel.kt:63` (register with Google)
- **To test:** needs an action that fails. Bug 1 is probably the easiest example.
- **Expected:** a message, as when deleting a medicine fails.

### 9. Home is empty if only one request fails

- **Where:** `presentation/HomeViewModel.kt:43`
- **Cause:** `combine` waits for both the user and the pets, and errors are ignored. If one fails, neither is shown.
- **To test:** hard to trigger by hand. One way is a test account without a document in the `User` collection.
- **Expected:** the pets are still shown, or an error.
- **Note:** `HomeViewModelTest` checks the current behaviour, so it needs updating if this changes.

### 10. A long medicine list can't be scrolled

- **Where:** `ui/screen/PetDetailsScreen.kt:254`
- **Cause:** the medicines are in a plain `Column`, with no `verticalScroll` or `LazyColumn`.
- **To test:** add about 10 medicines to one pet and open the pet.
- **Expected:** you can scroll to the last one.

### 11. The old login error stays in the state

- **Where:** `presentation/LoginViewModel.kt:35`
- **Cause:** `error` is not cleared when a new login starts, or when it succeeds.
- **To test:** not visible today because of bug 3. Check it once that is fixed: fail a login, then try again.
- **Expected:** the old error disappears on the new attempt.

## Unused code (not bugs)

- `presentation/PetPalViewModel.kt`: no class extends it.
- `navigationFlow` in `presentation/ForgotPasswordViewmodel.kt`: it never emits anything.
