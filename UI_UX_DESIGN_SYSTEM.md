# UI/UX Design System: Luxury Travel

## 1. Visual Identity & Brand Philosophy

**Somalia Tourist Guide** adopts a high-end **"Luxury Travel"** design style. The interface avoids generic Android default components, emphasizing rich photography, refined typography, generous whitespace, subtle gold accents, and deep emerald surfaces that reflect Somalia's lush coastal greens and rich history.

---

## 2. Color Palette & Design Tokens

### Primary Palette
| Token Name | Hex Code | Purpose |
|---|---|---|
| `primary_emerald` | `#0A3B2C` | Deep Emerald Green - Primary branding, headers, toolbars |
| `primary_emerald_dark` | `#05241A` | Dark Emerald Green - System status bar, dark surfaces |
| `primary_emerald_light` | `#185843` | Active touch feedback, secondary highlights |
| `primary_emerald_container` | `#E2EFE9` | Subtle background container for selected items |

### Accent Palette
| Token Name | Hex Code | Purpose |
|---|---|---|
| `accent_gold` | `#D4AF37` | Elegant Gold - Highlighting, ratings, CTA buttons |
| `accent_gold_dark` | `#B38F23` | Pressed gold state |
| `accent_gold_light` | `#F3E8C8` | Gold background badges & subtle overlays |
| `accent_gold_muted` | `#C5A059` | Muted gold borders and dividers |

### Canvas & Surface Palette (Light & Dark Themes)
| Token Name | Light Hex | Dark Hex | Purpose |
|---|---|---|---|
| `background` | `#FDFBF7` (Warm Ivory) | `#121815` (Midnight Charcoal) | Main window background |
| `surface` | `#EFEAD8` (Soft Sand) | `#1C2520` (Dark Charcoal) | Secondary cards & search containers |
| `surface_card` | `#FFFFFF` (Pure White) | `#242E28` (Elevated Charcoal) | Floating elevation cards |
| `text_primary` | `#1C2520` (Dark Charcoal) | `#FDFBF7` (Warm Ivory) | Headings, titles, primary text |
| `text_secondary` | `#5C6560` (Muted Slate) | `#A8B5AE` (Soft Muted Green) | Subtitles, body copy, captions |

### Verification & Safety Badge Tokens
- **VERIFIED**: Text `#10B981`, Background `#E6F4EA`
- **NEEDS_REVIEW**: Text `#F59E0B`, Background `#FEF3C7`
- **TEMPORARILY_UNAVAILABLE**: Text `#6B7280`, Background `#F3F4F6`
- **SAFETY_WARNING**: Text `#EF4444`, Background `#FEE2E2`

---

## 3. Typography Scale

```
Display Medium (32sp Bold, -0.01 letter spacing)
  └── Hero headlines, Splash titles

Title Large (22sp Bold)
  └── Section titles, Destination names

Title Medium (16sp Medium)
  └── Subtitles, Category labels, Card titles

Body Medium (14sp Regular, 1.3x line height)
  └── Destination descriptions, Review body

Body Small / Caption (12sp Regular)
  └── Location tags, Last updated metadata, Verification labels
```

---

## 4. Component Specification & XML Components

### 1. Luxury Destination Card
- **Dimensions**: Width `260dp`, Height `220dp` (Horizontal Carousel) / `match_parent` (Grid).
- **Corner Radius**: `16dp`.
- **Elevation**: `4dp` subtle shadow.
- **Image**: High-definition Glide URL with gradient overlay scrim (`bg_gradient_scrim.xml`).
- **Overlays**:
  - Top-left: Verification Badge (`bg_badge_verified.xml`).
  - Top-right: Glassmorphism Bookmark Heart Button.
  - Bottom-left: Gold rating star + Location pin + Title in Warm Ivory (`#FDFBF7`).

### 2. Modern Search Bar
- **Height**: `56dp`, Corner Radius `24dp` (Pill shape).
- **Background**: Soft Sand Light (`#F7F4EB`) with 1dp border (`#EFEAD8`).
- **Icons**: Search loupe on start, Filter sliders icon on end.

### 3. Category Chip View
- **Size**: `100dp x 100dp` rounded card.
- **Icon**: Elegant 32dp vector drawable with Gold tint when active.
- **Label**: Bold caption under icon.

### 4. Bottom Navigation Bar
- **Background**: Deep Emerald Green (`#0A3B2C`).
- **Selected Item**: Gold tint (`#D4AF37`) with indicator pill.
- **Unselected Item**: Muted Sand Green (`#A8B5AE`).

---

## 5. Screen Layout Wireframes & Visual Specifications

### 1. Home Screen Layout Mockup
```
┌────────────────────────────────────────────────────────┐
│ [≡] SOMALIA TOURIST GUIDE              [Lang: EN ▼] [🔔]│
├────────────────────────────────────────────────────────┤
│ [🔍 Search destinations, beaches, hotels...        [⚙]]│
├────────────────────────────────────────────────────────┤
│ HERO FEATURED CAROUSEL (ViewPager2)                   │
│ ┌────────────────────────────────────────────────────┐ │
│ │ [Image: Liido Beach, Mogadishu]                    │ │
│ │ [✔ VERIFIED]                          [♥ Favorite]  │ │
│ │                                                    │ │
│ │ Liido Beach Coastal Resort                         │ │
│ │ 📍 Mogadishu, Banaadir • ★ 4.9 (128 reviews)       │ │
│ └────────────────────────────────────────────────────┘ │
│  o   •   o   o                                         │
├────────────────────────────────────────────────────────┤
│ POPULAR CATEGORIES                       View All >    │
│ ┌─────────┐ ┌─────────┐ ┌─────────┐ ┌─────────┐        │
│ │ 🏖️     │ │ ⛰️     │ │ 🏰     │ │ 🐪     │        │
│ │ Beaches │ │ Nature  │ │ History │ │ Culture │        │
│ └─────────┘ └─────────┘ └─────────┘ └─────────┘        │
├────────────────────────────────────────────────────────┤
│ FEATURED DESTINATIONS                                  │
│ ┌──────────────────────┐ ┌──────────────────────┐     │
│ │ [Image: Laas Geel]   │ │ [Image: Cal Madow]   │     │
│ │ Laas Geel Cave Art   │ │ Cal Madow Waterfalls │     │
│ │ 📍 Hargeisa          │ │ 📍 Sanaag            │     │
│ └──────────────────────┘ └──────────────────────┘     │
├────────────────────────────────────────────────────────┤
│ [ 🏠 Home  │  🌐 Explore  │  🗺️ Map  │  🗓️ Planner ]  │
└────────────────────────────────────────────────────────┘
```

### 2. Destination Details Screen Layout Mockup
```
┌────────────────────────────────────────────────────────┐
│ [< Back]                                   [♥] [Share] │
├────────────────────────────────────────────────────────┤
│ COLLAPSING TOOLBAR GALLERY                             │
│ ┌────────────────────────────────────────────────────┐ │
│ │ [Large Photograph: Cal Madow Waterfalls]           │ │
│ │ 📸 1/6 Photos                                       │ │
│ └────────────────────────────────────────────────────┘ │
├────────────────────────────────────────────────────────┤
│ Cal Madow Waterfalls & Mountain Reserve               │
│ 📍 Erigavo, Sanaag Region, Somalia                     │
│ [✔ VERIFIED]  [★ 4.8 (94 reviews)]  [Source: Official]│
├────────────────────────────────────────────────────────┤
│ TAB NAVIGATION: [ About ] [ Location ] [ Reviews ]     │
│                                                        │
│ Cal Madow is a mountain range in northern Somalia      │
│ famous for its dense evergreen forests, spectacular   │
│ waterfalls, endemic wildlife, and frankincense trees. │
├────────────────────────────────────────────────────────┤
│ SAFETY STATUS: [✔ SAFE FOR TOURISM]                    │
│ "Guided eco-tours recommended with local guides."      │
├────────────────────────────────────────────────────────┤
│ [📍 GET DIRECTIONS]        [🗓️ ADD TO TRAVEL PLANNER]  │
└────────────────────────────────────────────────────────┘
```

---

## 6. Motion & Touch Feedback

- **Ripple Effect**: Custom Gold/Emerald ripples on all clickable cards and buttons.
- **Card Press Scale**: Subtle 0.98x scale animation on touch down using ObjectAnimator.
- **Loading Skeletons**: Shimmer placeholder cards during Firestore async fetch.
- **Screen Transitions**: Smooth slide-in-right and fade transitions between activities.
