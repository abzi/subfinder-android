# Visual Guide - Subdomain Finder Android App

## App Flow Diagram

```
┌─────────────────────────────────────┐
│         APP LAUNCH                  │
│  "Subdomain Finder"                 │
└────────────┬────────────────────────┘
             │
             ▼
┌─────────────────────────────────────┐
│      MAIN SCREEN                    │
│  ┌───────────────────────────────┐  │
│  │ Subdomain Finder              │  │
│  │ Find subdomains using passive │  │
│  │ enumeration                    │  │
│  │                                │  │
│  │ ┌─────────────────────────┐   │  │
│  │ │ example.com             │   │  │ ← User enters domain
│  │ └─────────────────────────┘   │  │
│  │                                │  │
│  │ [    START SCAN    ]           │  │ ← User taps button
│  └───────────────────────────────┘  │
└────────────┬────────────────────────┘
             │
             ▼
┌─────────────────────────────────────┐
│      SCANNING STATE                 │
│  ┌───────────────────────────────┐  │
│  │ ▓▓▓▓▓▓▓▓▓░░░░░░░░░░░░░       │  │ ← Progress bar
│  │ Querying crt.sh...             │  │ ← Status updates
│  └───────────────────────────────┘  │
│                                     │
│  ┌───────────────────────────────┐  │
│  │ Results (0)        Export Clear│  │
│  │ ─────────────────────────────  │  │
│  │                                │  │ ← Results appear here
│  └───────────────────────────────┘  │
└────────────┬────────────────────────┘
             │
             ▼
┌─────────────────────────────────────┐
│      RESULTS DISPLAYED              │
│  Scan complete! Found 87 subdomains │
│  in 15.3 seconds                    │
│                                     │
│  ┌───────────────────────────────┐  │
│  │ Results (87)   Export  Clear   │  │
│  │ ─────────────────────────────  │  │
│  │ ┌─────────────────────────┐   │  │
│  │ │ www.example.com          │   │  │
│  │ └─────────────────────────┘   │  │
│  │ ┌─────────────────────────┐   │  │
│  │ │ api.example.com          │   │  │
│  │ └─────────────────────────┘   │  │
│  │ ┌─────────────────────────┐   │  │
│  │ │ blog.example.com         │   │  │
│  │ └─────────────────────────┘   │  │
│  │        ... (scrollable)       │  │
│  └───────────────────────────────┘  │
└─────────────────────────────────────┘
```

## Code Architecture

```
┌──────────────────────────────────────────────────────┐
│                    MainActivity                       │
│  - Handles UI events                                 │
│  - Displays results                                  │
│  - Exports data                                      │
└────────────────┬─────────────────────────────────────┘
                 │ calls
                 ▼
┌──────────────────────────────────────────────────────┐
│                  SubdomainFinder                      │
│  - Orchestrates scanning process                     │
│  - Manages parallel execution                        │
│  - Aggregates results                                │
└────────────────┬─────────────────────────────────────┘
                 │ uses (in parallel)
     ┌───────────┼───────────┬───────────┬─────────────┐
     ▼           ▼           ▼           ▼             ▼
┌─────────┐ ┌─────────┐ ┌─────────┐ ┌─────────┐ ┌─────────┐
│ CrtSh   │ │Hacker   │ │Threat   │ │Alien    │ │ Rapid   │
│ Source  │ │Target   │ │Crowd    │ │Vault    │ │ DNS     │
│         │ │Source   │ │Source   │ │Source   │ │Source   │
└────┬────┘ └────┬────┘ └────┬────┘ └────┬────┘ └────┬────┘
     │           │           │           │           │
     └───────────┴───────────┴───────────┴───────────┘
                 │ HTTP/HTTPS requests
                 ▼
        ┌────────────────────┐
        │   Public APIs       │
        │  - crt.sh           │
        │  - hackertarget.com │
        │  - threatcrowd.org  │
        │  - alienvault.com   │
        │  - rapiddns.io      │
        └────────────────────┘
```

## Data Flow

```
User Input: "example.com"
      │
      ▼
┌─────────────────────────────┐
│   SubdomainFinder           │
│   .findSubdomains()         │
└──┬──────────────────────────┘
   │
   │ Launch 5 parallel coroutines
   │
   ├─► CrtShSource.getSubdomains() ────────► crt.sh API
   │                                              │
   ├─► HackerTarget.getSubdomains() ───────► hackertarget.com
   │                                              │
   ├─► ThreatCrowd.getSubdomains() ────────► threatcrowd.org
   │                                              │
   ├─► AlienVault.getSubdomains() ─────────► alienvault.com
   │                                              │
   └─► RapidDns.getSubdomains() ───────────► rapiddns.io
                                                  │
   ┌──────────────────────────────────────────────┘
   │ All responses return
   │
   ▼
Set<String> {
  "www.example.com",
  "api.example.com",      ◄─── Deduplicated
  "blog.example.com",          using Set
  ...
}
   │
   ▼
MainActivity.displayResults()
   │
   ▼
RecyclerView (sorted list displayed to user)
```

## File Organization

```
subfinder-android/
│
├── 📱 App Configuration
│   ├── build.gradle.kts              ← Project dependencies
│   ├── settings.gradle.kts           ← Project settings
│   ├── gradle.properties             ← Gradle config
│   └── gradle/wrapper/
│       └── gradle-wrapper.properties ← Gradle version
│
├── 📁 app/
│   ├── build.gradle.kts              ← App dependencies
│   ├── proguard-rules.pro            ← Code minification rules
│   │
│   └── src/main/
│       │
│       ├── 🎨 UI (XML Layouts)
│       │   ├── res/layout/
│       │   │   ├── activity_main.xml      ← Main screen
│       │   │   └── item_subdomain.xml     ← List item
│       │   │
│       │   ├── res/values/
│       │   │   ├── strings.xml            ← Text strings
│       │   │   └── themes.xml             ← App colors
│       │   │
│       │   └── res/xml/
│       │       └── file_paths.xml         ← Export config
│       │
│       ├── 💻 Logic (Kotlin Code)
│       │   └── kotlin/com/subdomainfinder/
│       │       ├── MainActivity.kt         ← UI Controller
│       │       ├── SubdomainFinder.kt      ← Main Engine
│       │       ├── SubdomainSource.kt      ← API Sources
│       │       └── SubdomainAdapter.kt     ← List Display
│       │
│       └── AndroidManifest.xml             ← App permissions
│
└── 📖 Documentation
    ├── README.md                     ← Full documentation
    ├── BUILD_INSTRUCTIONS.md         ← Detailed build guide
    ├── QUICK_START.md                ← Quick reference
    ├── PROJECT_SUMMARY.md            ← Technical summary
    └── VISUAL_GUIDE.md               ← This file
```

## Technology Stack

```
┌─────────────────────────────────────┐
│         Android App                 │
├─────────────────────────────────────┤
│  Kotlin (Programming Language)      │
│  - Coroutines for async/parallel    │
│  - Extension functions              │
│  - Null safety                      │
├─────────────────────────────────────┤
│  Android SDK 24+ (Android 7.0+)     │
│  - RecyclerView for lists           │
│  - Material Design 3 components     │
│  - FileProvider for sharing         │
├─────────────────────────────────────┤
│  Libraries                          │
│  - OkHttp 4 (HTTP client)           │
│  - org.json (JSON parsing)          │
│  - AndroidX (Jetpack libraries)     │
└─────────────────────────────────────┘
```

## Scanning Process Timeline

```
Time: 0s
│
│  User taps "START SCAN"
│
▼──────────────────────────────────────
│  Initialize SubdomainFinder
│  Create empty result set
│  Start timer
│
├─ Launch 5 parallel coroutines ────┐
│                                    │
│  Time: 0.1s - 5s                   │
│  ┌─────────────────────────────┐  │
│  │ Source 1: Connecting...      │  │
│  │ Source 2: Downloading...     │  │
│  │ Source 3: Parsing...         │  │
│  │ Source 4: Extracting...      │  │
│  │ Source 5: Processing...      │  │
│  └─────────────────────────────┘  │
│                                    │
│  Time: 5s - 30s                    │
│  ┌─────────────────────────────┐  │
│  │ Results arriving...          │  │
│  │ ✓ Source 1: 45 subdomains    │  │
│  │ ✓ Source 2: 12 subdomains    │  │
│  │ ○ Source 3: Still waiting    │  │
│  │ ✓ Source 4: 28 subdomains    │  │
│  │ ✓ Source 5: 31 subdomains    │  │
│  └─────────────────────────────┘  │
│                                    │
▼────────────────────────────────────┘
│  All sources complete
│  Deduplicate: 116 → 87 unique
│  Sort alphabetically
│  Stop timer: 15.3 seconds
│
▼──────────────────────────────────────
   Display results in UI
   Show "Export" and "Clear" buttons
```

## Network Communication

```
Android App                        Internet APIs
    │                                    │
    │  GET crt.sh/?q=%.example.com       │
    ├────────────────────────────────────►
    │                                    │
    │  JSON Array [{id, name_value}]     │
    ◄────────────────────────────────────┤
    │                                    │
    │  GET hackertarget.com/hostsearch   │
    ├────────────────────────────────────►
    │                                    │
    │  Text: subdomain,ip\n...           │
    ◄────────────────────────────────────┤
    │                                    │
    │  GET threatcrowd.org/searchApi     │
    ├────────────────────────────────────►
    │                                    │
    │  JSON {subdomains: [...]}          │
    ◄────────────────────────────────────┤
    │                                    │
    │  GET alienvault.com/api/passive_dns│
    ├────────────────────────────────────►
    │                                    │
    │  JSON {passive_dns: [...]}         │
    ◄────────────────────────────────────┤
    │                                    │
    │  GET rapiddns.io/subdomain/...     │
    ├────────────────────────────────────►
    │                                    │
    │  HTML (scraped for subdomains)     │
    ◄────────────────────────────────────┤
    │                                    │
```

## UI Components Breakdown

```
MainActivity (Java class)
│
├── Input Section
│   ├── TextInputLayout
│   │   └── TextInputEditText (domain input)
│   └── MaterialButton (scan button)
│
├── Progress Section
│   ├── LinearProgressIndicator (progress bar)
│   └── TextView (status text)
│
└── Results Section
    ├── TextView (results title)
    ├── MaterialButton (export)
    ├── MaterialButton (clear)
    └── RecyclerView
        └── SubdomainAdapter
            └── Multiple ViewHolders
                └── TextView (subdomain)
```

## Comparison with Original Subfinder

```
┌──────────────────────┬────────────────────┬──────────────────┐
│      Feature         │  Original Subfinder│  Android App     │
├──────────────────────┼────────────────────┼──────────────────┤
│ Platform             │  CLI (Go)          │  Android (Kotlin)│
│ Sources              │  40+               │  5               │
│ Parallel Execution   │  Goroutines        │  Coroutines      │
│ UI                   │  Terminal          │  Material Design │
│ Input                │  Flags/Args        │  Text Field      │
│ Output               │  STDOUT/File       │  RecyclerView    │
│ Export               │  -o flag           │  Share Dialog    │
│ DNS Resolution       │  Yes               │  No              │
│ API Keys             │  Supported         │  Not needed      │
│ Speed                │  Very Fast         │  Fast            │
│ Size                 │  ~10 MB binary     │  ~5 MB APK       │
└──────────────────────┴────────────────────┴──────────────────┘
```

## Build Output

```
After successful build:

app/build/outputs/apk/debug/
└── app-debug.apk  ◄── Your installable Android app!
    │
    ├── Size: ~5-7 MB
    ├── Signed: Debug keystore
    ├── Min Android: 7.0
    └── Contains:
        ├── Kotlin code (compiled to DEX)
        ├── Resources (layouts, strings)
        ├── Libraries (OkHttp, AndroidX)
        └── Manifest (permissions, activities)
```

---

## Next Steps

1. **Build**: Follow `QUICK_START.md`
2. **Install**: Transfer APK to phone
3. **Test**: Scan `hackerone.com`
4. **Customize**: Edit Kotlin files
5. **Enjoy**: Use for subdomain discovery!

---

**Visual representation complete!**
All diagrams show the app's structure, flow, and architecture.
