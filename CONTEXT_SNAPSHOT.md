# Project Snapshot — 2025-11-21

## TL;DR
Inventory app with custom-styled add/edit dialogs is working; item list cards now have functional Edit/Delete buttons wired through `ItemAdapter` callbacks and `InventoryViewModel`. Latest `./gradlew build` succeeds after lint fixes.

## Recent Work
1. **Dialog polish**: `dialog_add_item.xml` redesigned (rounded card, dual quantity + cost/currency inputs) with transparent window background.
2. **Data model**: `Item` entity (+ Room DB version 2) now stores `currency`; ViewModel and dialogs accept it.
3. **Edit/Delete actions**: `ItemAdapter` exposes callbacks, `MainActivity` shows a populated edit dialog, and delete triggers `viewModel.deleteItem`.
4. **Lint compliance**: Autofill hints disabled where needed, locale-aware formatting added in edit dialog, unused strings removed.

## Key Files
- `app/src/main/java/com/ncorti/kotlin/template/app/MainActivity.kt`
  - Handles FAB add dialog, new edit dialog, adapter wiring, and transparent dialog background.
- `app/src/main/java/com/ncorti/kotlin/template/app/adapter/ItemAdapter.kt`
  - ListAdapter with low-stock styling plus edit/delete callbacks.
- `app/src/main/java/com/ncorti/kotlin/template/app/InventoryViewModel.kt`
  - Adds `addNewItem`, `updateItem`, `deleteItem`; uses DAO on `Dispatchers.IO`.
- `app/src/main/java/com/ncorti/kotlin/template/app/data/Item.kt`
  - Room entity fields: `id`, `name`, `price`, `quantity`, `unit`, `currency` (DB version bumped to 2; currently using `fallbackToDestructiveMigration()`).
- `app/src/main/res/layout/dialog_add_item.xml`
  - Custom layout reused for both add & edit dialogs.
- `app/src/main/res/values/strings.xml`
  - Includes new `action_save_item`, currency/unit hints.

## Outstanding / Nice-to-Have
- **Delete confirmation**: Currently deletes immediately; consider a confirmation dialog/snackbar.
- **Edit dialog title text**: Still shows "Add New Item" because the same layout is reused—update string dynamically if needed.
- **Room migration**: Because `fallbackToDestructiveMigration()` is enabled, existing data wipes on schema changes; add a proper migration to preserve data if that matters.
- **Currency display**: List cards still show only `quantity + unit`; consider showing price/currency in UI if required.
- **Stale lint baseline**: Build output notes 7 baseline issues no longer present; regenerate `lint-baseline.xml` when convenient.

## Build / Test Status
- Last verified command:
  ```bash
  ./gradlew build
  ```
  Result: **SUCCESS** (lint clean except for baseline entries).

## How to Resume After Reinstall
1. Restore the project files (including this snapshot) onto the new system.
2. Share this `CONTEXT_SNAPSHOT.md` with the assistant before asking new changes—mention any local edits since this snapshot.
3. Re-run `./gradlew build` to ensure the environment is healthy.
4. Pick an item from "Outstanding" above or continue with new requirements.

Having this file lets the assistant immediately understand the code state, recent history, and pending work.
