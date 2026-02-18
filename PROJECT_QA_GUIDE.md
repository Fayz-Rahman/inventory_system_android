# InvSys - Project Q&A Guide
### Inventory Management System for Android

---

## 🎯 General Project Questions

### Q: What is this project about?
**A:** This is an Android mobile app for managing inventory. Think of it as a digital notebook for a small business owner to track what items they have in stock, record sales, and keep customer information. It's like a simple point-of-sale system on your phone.

---

### Q: What problem does this app solve?
**A:** Small businesses often struggle to keep track of their stock using pen and paper or messy spreadsheets. This app gives them:
- A quick way to see what's in stock
- Alerts when items are running low
- A way to record sales
- Customer tracking
- Simple revenue reports (daily, weekly, monthly)

---

### Q: Who is the target user?
**A:** Small business owners, shop keepers, or anyone who needs to track inventory on the go. The app is designed to be simple enough for non-technical users.

---

### Q: What are the main features of this app?
**A:** 
1. **Stock Management** - Add, edit, and delete inventory items with name, quantity, price, unit, and currency
2. **Sell Function** - Record sales and automatically update stock quantities
3. **Customer Management** - Keep track of customers with name, email, phone, and notes
4. **Low Stock Alerts** - Visual indicator when items fall below 10 units
5. **Analytics Dashboard** - View revenue for today, this week, and this month
6. **Search** - Find items or customers quickly

---

## 📱 App Structure Questions

### Q: How is the app organized (screens/navigation)?
**A:** The app uses a bottom navigation bar with three main tabs:
1. **Stock** - Shows all inventory items in a list, with a button to add new items
2. **Sell** - Shows items available for sale, tap an item to record a sale
3. **Customers** - Shows all customers, with a button to add new ones

There's also an Analytics button on each screen that opens a summary panel showing revenue numbers.

---

### Q: What does each screen do?

**Stock Screen:**
- Displays all items as cards showing name, quantity, and stock status
- Has a floating "+" button to add new items
- Each card has Edit and Delete buttons
- Shows green "In Stock" or red "Low Stock" based on quantity

**Sell Screen:**
- Shows items that can be sold
- Tap an item to open a sale dialog
- Enter quantity to sell, optionally assign a customer
- Validates you can't sell more than available

**Customers Screen:**
- Lists all saved customers
- Floating button to add new customers
- Shows customer details like email and phone

---

## 🔧 Technical Architecture Questions

### Q: What programming language is used?
**A:** The app is written in **Kotlin**, which is the modern recommended language for Android development. It's cleaner and safer than Java while still working with all Android features.

---

### Q: What is the overall architecture pattern?
**A:** The app follows **MVVM (Model-View-ViewModel)** architecture:

- **Model** = The data classes and database (Item, Customer, Sale, and the database)
- **View** = The screens users see (Activities and Fragments with their layouts)
- **ViewModel** = The middle layer that connects data to screens, handles business logic

This separation keeps code organized and makes it easier to maintain.

---

### Q: Why use MVVM?
**A:** 
- Separates concerns - each part has one job
- Survives screen rotations without losing data
- Makes testing easier
- Recommended by Google for Android apps

---

### Q: How does data flow through the app?
**A:** 
1. User taps something on screen (View)
2. View calls a function on ViewModel
3. ViewModel talks to the database
4. Database sends back updated data
5. ViewModel passes data to View
6. Screen updates automatically

The key is that data flows in one direction, making bugs easier to track.

---

## 💾 Database Questions

### Q: How does the app store data?
**A:** The app uses **Room Database**, which is Android's built-in way to save data permanently on the device. It's like having a small SQLite database but with helper tools that make it much easier to use.

---

### Q: What data is stored?
**A:** Three main types of records:

1. **Items** (inventory)
   - ID (auto-generated)
   - Name
   - Price
   - Quantity
   - Unit (like "pcs", "kg", "liters")
   - Currency (like "USD", "PHP")

2. **Customers**
   - ID (auto-generated)
   - Name
   - Email (optional)
   - Phone (optional)
   - Notes (optional)

3. **Sales**
   - ID (auto-generated)
   - Item ID (which item was sold)
   - Customer ID (optional - who bought it)
   - Quantity sold
   - Total amount
   - Timestamp (when the sale happened)

---

### Q: What are DAOs?
**A:** DAO stands for **Data Access Object**. It's like a helper that knows how to read and write specific data. For example:
- `ItemDao` knows how to add, update, delete, and fetch items
- `CustomerDao` handles customer records
- `SaleDao` handles sales records and revenue calculations

Think of DAOs as specialized clerks - each one handles their own type of paperwork.

---

### Q: How does the app handle database changes (migrations)?
**A:** Currently, the app uses `fallbackToDestructiveMigration()` which means if the database structure changes, old data gets wiped and a fresh database is created. This is fine for development but in a real production app, you'd write proper migrations to preserve user data.

---

## 🔄 Data Flow & Reactive Programming

### Q: What is Flow and why is it used?
**A:** **Flow** is a way to observe data that might change over time. Instead of asking "what's in the database right now?", you say "tell me whenever the database changes."

For example, when you add a new item, the item list automatically refreshes. You don't need to manually reload - Flow takes care of it.

---

### Q: What is a ViewModel and what does it do here?
**A:** The `InventoryViewModel` is the "brain" of the app. It:
- Holds all the app's data (items, customers, sales analytics)
- Provides functions to add/edit/delete items
- Handles selling items (reducing quantity, recording sales)
- Calculates revenue analytics
- Survives when you rotate your phone

---

### Q: What are Coroutines?
**A:** **Coroutines** are a way to do slow operations (like database reads/writes) without freezing the app. When you add an item, the ViewModel uses a coroutine to save it in the background while the screen stays responsive.

---

## 🎨 UI/UX Questions

### Q: What UI components are used?
**A:** 
- **RecyclerView** - Efficiently displays scrolling lists of items/customers
- **Fragments** - Each tab is a separate fragment for modularity
- **Bottom Navigation** - The tab bar at the bottom
- **Material Design Components** - Modern Android buttons, cards, dialogs
- **Bottom Sheet** - The analytics panel that slides up from the bottom
- **Custom Dialogs** - For adding/editing items and recording sales

---

### Q: What is View Binding?
**A:** **View Binding** generates helper code so you can reference UI elements safely. Instead of using `findViewById()` (which can crash if you make a typo), you get auto-generated code that's checked at compile time. Fewer crashes, less typing.

---

### Q: How does the low stock indicator work?
**A:** Items with quantity ≤ 10 are considered "low stock". The app shows:
- A red dot instead of green
- Text saying "Low Stock" instead of "In Stock"
- A different colored quantity tag

This is a simple visual cue so business owners can quickly spot items that need restocking.

---

### Q: How does search work?
**A:** Each screen has a search bar at the top. As you type:
1. The app filters the current list in memory
2. It checks if the search text appears in the item name, unit, or currency
3. The list updates instantly to show only matching results

No database query is needed - it filters what's already loaded.

---

## 📊 Analytics Questions

### Q: How are revenue analytics calculated?
**A:** The app calculates three revenue numbers:
1. **Daily** - Sum of all sales in the last 24 hours
2. **Weekly** - Sum of all sales in the last 7 days
3. **Monthly** - Sum of all sales in the last 30 days

This happens automatically by querying the Sales table and summing the `total_amount` field for records within each time range.

---

### Q: Where can users see analytics?
**A:** There's an analytics button (usually a chart icon) on each screen header. Tapping it opens a bottom sheet showing the three revenue numbers formatted as currency.

---

## 🔐 Data Integrity Questions

### Q: How does the app prevent selling more than available?
**A:** The sell dialog:
1. Shows how many units are available
2. Validates the entered quantity
3. Shows an error if you try to sell more than in stock
4. Only processes the sale if validation passes

---

### Q: What happens when you sell an item?
**A:** Two things happen in one operation:
1. The item's quantity is reduced by the sold amount
2. A new Sale record is created with the item, quantity, total price, and timestamp

This ensures inventory and sales history stay in sync.

---

## 🛠️ Build & Development Questions

### Q: What tools are needed to build this project?
**A:** 
- Android Studio (the IDE)
- JDK 17 (Java Development Kit)
- Gradle (build system - included)
- An Android device or emulator to test

---

### Q: What are the minimum Android requirements?
**A:** 
- Minimum SDK: 23 (Android 6.0 Marshmallow)
- Target SDK: 36 (Latest Android)

This means the app can run on ~95% of Android devices in use today.

---

### Q: What external libraries are used?
**A:** 
- **Room** - Database management
- **Lifecycle components** - ViewModel, LiveData
- **Material Components** - Modern UI elements
- **Coroutines** - Background operations
- **RecyclerView** - Efficient lists

All are from Google's official Android libraries (AndroidX).

---

### Q: How to build and run the project?
**A:** 
1. Open the project in Android Studio
2. Wait for Gradle to sync (download dependencies)
3. Connect a device or start an emulator
4. Click the green "Run" button

Or via command line: `./gradlew build`

---

## 🎓 Software Engineering Concepts

### Q: What design patterns are used?

1. **MVVM** - Overall architecture
2. **Repository Pattern** (partial) - ViewModel acts as data source for UI
3. **Observer Pattern** - Flow/LiveData for reactive updates
4. **Singleton** - Database instance is shared across app
5. **Factory Pattern** - ViewModelFactory creates ViewModels with dependencies
6. **Adapter Pattern** - RecyclerView adapters convert data to visual items

---

### Q: What is separation of concerns and how is it applied?
**A:** Each component has one job:
- **Data classes** (Item, Customer, Sale) - Just hold data, no logic
- **DAOs** - Only handle database operations
- **ViewModel** - Only handles business logic and data transformation
- **Fragments** - Only handle user interface
- **Adapters** - Only handle displaying lists

This makes code easier to understand, test, and modify.

---

### Q: How does the app handle configuration changes (like screen rotation)?
**A:** The ViewModel survives screen rotations. When you rotate:
1. The Fragment/Activity is destroyed and recreated
2. The ViewModel stays alive with all its data
3. The new Fragment reconnects to the same ViewModel
4. User doesn't lose any data or state

---

## ❓ Potential Improvement Questions

### Q: What features could be added in the future?
**A:** 
- Export reports to PDF/Excel
- Barcode scanning to add items
- Multiple user accounts
- Cloud sync/backup
- Product categories
- Purchase order tracking
- Profit margin calculations
- Charts and graphs for analytics
- Print receipts

---

### Q: What are current limitations?
**A:** 
- Data only stored locally (no backup)
- No user authentication
- Delete is immediate (no confirmation dialog)
- No undo for deleted items
- Analytics are basic (just revenue totals)
- Single currency assumption for analytics

---

### Q: Why is there no delete confirmation?
**A:** This was noted as a future improvement. Currently, tapping delete removes the item immediately. A better experience would show "Are you sure?" or offer an Undo option.

---

## 📝 Code Organization Questions

### Q: What is the folder structure?
**A:**
```
app/src/main/java/com/example/invsys/
├── MainActivity.kt          # Main screen with navigation
├── InventoryApplication.kt  # App startup, creates database
├── InventoryViewModel.kt    # Business logic and data handling
├── adapter/                 # List adapters for RecyclerView
│   ├── ItemAdapter.kt
│   ├── CustomerAdapter.kt
│   └── SellItemAdapter.kt
├── data/                    # Database related
│   ├── Item.kt              # Item data class
│   ├── Customer.kt          # Customer data class
│   ├── Sale.kt              # Sale data class
│   ├── ItemDao.kt           # Item database operations
│   ├── CustomerDao.kt       # Customer database operations
│   ├── SaleDao.kt           # Sale database operations
│   └── InventoryDatabase.kt # Database setup
└── ui/                      # Screens/Fragments
    ├── StockFragment.kt
    ├── SellFragment.kt
    ├── CustomersFragment.kt
    └── AnalyticsBottomSheetFragment.kt
```

---

### Q: Why use Fragments instead of Activities?
**A:** Fragments are more flexible:
- Multiple fragments can exist in one activity
- Easier to implement navigation patterns (like bottom tabs)
- Better for tablets where you might show multiple panels
- Reusable across different parts of the app

---

## 🎯 Summary

This inventory management app demonstrates:
- Modern Android development with Kotlin
- Clean MVVM architecture
- Local database storage with Room
- Reactive programming with Flow
- Material Design UI components
- Proper separation of concerns

It's a practical, real-world application that solves a genuine business problem while showcasing important software development principles.

---

*Document created for software development course submission - December 2025*
