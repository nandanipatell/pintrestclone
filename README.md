# 📌 PinIt — Pinterest Clone (Redesigned UI)

A full Pinterest-like Android app with **Material Design 3** UI matching Pinterest's exact look.

---

## ✨ What's New vs Previous Version
| Feature | Old | New |
|---------|-----|-----|
| Theme | Generic red | Exact Pinterest palette |
| Buttons | Square | Fully rounded (pill-shape) |
| Input fields | Basic outlined | Rounded 16dp corners |
| Pin cards | Simple | Save button on image, user avatar, like |
| Home | Basic list | Collapsing toolbar + filter chips |
| Saved | Board list only | ViewPager2 with Boards + Pins tabs |
| Profile | Simple layout | Pinterest-exact with Created/Saved tabs |
| Search | Basic | Real-time text search + category chips |
| Add Pin | Basic form | Pinterest-exact create screen |
| Bottom Nav | Labels + icons | Icons only (exact Pinterest style) |
| Pin Detail | Simple | Full like/save/share/follow/comment bar |

---

## 🚀 Features
- ✅ Splash Screen (P logo on red)
- ✅ Login & Registration (rounded inputs, Pinterest style)
- ✅ Home Feed — Staggered grid + collapsible toolbar + filter chips
- ✅ Search — Real-time search bar + category chips
- ✅ Create Pin — Media picker + title/desc/tags/link fields
- ✅ Saved — ViewPager2 tabs: Boards | Pins
- ✅ Create Board — Material dialog
- ✅ Profile — Avatar, stats, Created/Saved tabs
- ✅ Pin Detail — Full screen, like/save/share/follow
- ✅ Board Detail — All saved pins grid
- ✅ Upload profile photo
- ✅ Like pins (toggles heart icon)
- ✅ Save pins to Firebase

---

## ⚙️ Setup (3 Steps)

### 1. Open in Android Studio Panda
`File → Open → select PinIt2 folder → wait for Gradle sync`

### 2. Add Firebase (REQUIRED)
1. Go to https://console.firebase.google.com
2. Create project → Add Android app → package: `com.yourname.pinit`
3. Download `google-services.json` → place in `app/` folder
4. Enable: **Auth** (Email/Password) · **Firestore** (test mode) · **Storage** (test mode)

### 3. Run
Connect Android phone or launch emulator → press ▶

---

## 🎨 UI Design Notes
- Color: Pinterest red `#E60023` throughout
- Buttons: Pill-shaped (cornerRadius 24dp)
- Cards: Rounded corners (16dp), zero elevation (flat like Pinterest)
- Bottom nav: Icons only, no labels, 60dp height
- Status bar: White with dark icons
- Typography: sans-serif / sans-serif-medium / sans-serif-black
- Search bar: Gray pill input (no outline box)

---

## 📁 Key Files
```
activities/   SplashActivity, LoginActivity, RegisterActivity
              MainActivity, PinDetailActivity, BoardDetailActivity
fragments/    HomeFragment, SearchFragment, AddPostFragment
              SavedFragment, ProfileFragment
              BoardsTabFragment, SavedPinsTabFragment, UserPinsTabFragment
adapters/     PinAdapter, BoardAdapter
models/       Pin, Board, User
res/layout/   13 XML layout files
res/drawable/ 32 vector icons + shape backgrounds
res/values/   colors.xml, themes.xml, styles.xml, strings.xml
```

---

## 🐛 Troubleshooting
| Error | Fix |
|-------|-----|
| `google-services.json not found` | Place in `app/` folder |
| Firestore permission denied | Enable test mode rules |
| Images not loading | Add INTERNET permission (already in Manifest) |
| Chips not styling correctly | Ensure Material 1.11.0 dependency synced |
| ViewPager2 crash | Add `implementation 'androidx.viewpager2:viewpager2:1.0.0'` |
