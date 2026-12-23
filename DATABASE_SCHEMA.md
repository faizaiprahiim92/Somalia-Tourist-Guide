# Database Schema: Firebase Firestore

## 1. Database Overview

The database architecture for **Somalia Tourist Guide** uses **Firebase Firestore**. The schema is optimized for multi-language display (English, Somali, Arabic), location queries, category filters, verification tracking, user safety notices, and reviews.

---

## 2. Collections & Documents Structure

```
Firestore Root
├── destinations (Collection)
├── categories (Collection)
├── cities (Collection)
├── regions (Collection)
├── hotels (Collection)
├── restaurants (Collection)
├── cafes (Collection)
├── desserts (Collection)
├── safety_alerts (Collection)
├── reviews (Collection)
└── users (Collection)
    └── favorites (Subcollection)
```

---

## 3. Comprehensive Collection Schemas

### 1. Collection: `destinations`
Document ID: `dest_001`, `dest_002`...

```json
{
  "id": "dest_liido_beach",
  "nameEn": "Liido Beach",
  "nameSo": "Pwani ee Liido",
  "nameAr": "شاطئ ليدو",
  "descriptionEn": "Liido Beach is a famous sandy beach on the Indian Ocean coastline of Mogadishu, featuring vibrant cafes, seafood dining, and water activities.",
  "descriptionSo": "Xeebta Liido waa xeeb caan ah oo ku taal xeebta Badweynta Hindiya ee Muqdisho, waxayna leedahay maqaayado, cuntooyinka badda, iyo hawlaha biyaha.",
  "descriptionAr": "شاطئ ليدو هو شاطئ شهير يقع على ساحل المحيط الهندي في مقديشو، ويتميز بمقاهٍ حيوية ومطاعم مأكولات بحرية وأنظمة ترفيهية مائية.",
  "imageUrls": [
    "https://upload.wikimedia.org/wikipedia/commons/thumb/d/d4/Lido_Beach_Mogadishu.jpg/1280px-Lido_Beach_Mogadishu.jpg",
    "https://upload.wikimedia.org/wikipedia/commons/a/a2/Mogadishu_coastline.jpg"
  ],
  "latitude": 2.0431,
  "longitude": 45.3582,
  "city": "Mogadishu",
  "region": "Banaadir",
  "categoryId": "cat_beaches",
  "source": "Somalia Ministry of Tourism / Wikimedia Commons",
  "lastUpdated": 1715000000000,
  "verificationStatus": "VERIFIED",
  "safetyNotes": "Popular public beach area. Safe for tourists with local guide advice.",
  "rating": 4.8,
  "reviewCount": 142,
  "isFeatured": true
}
```

### 2. Collection: `categories`
Document ID: `cat_beaches`, `cat_history`...

```json
{
  "id": "cat_beaches",
  "nameEn": "Beaches",
  "nameSo": "Xeebaha",
  "nameAr": "الشواطئ",
  "iconName": "ic_category_beach",
  "imageUrl": "https://images.unsplash.com/photo-beach.jpg",
  "displayOrder": 1
}
```

Standard Category IDs:
- `cat_beaches`
- `cat_nature`
- `cat_mountains`
- `cat_history`
- `cat_culture`
- `cat_wildlife`
- `cat_restaurants`
- `cat_cafes`
- `cat_desserts`
- `cat_hotels`
- `cat_shopping`
- `cat_transport`
- `cat_activities`
- `cat_emergency`
- `cat_guide`

### 3. Collection: `hotels`
Document ID: `hotel_001`...

```json
{
  "id": "hotel_elite_city",
  "nameEn": "Elite City Hotel",
  "nameSo": "Hoteelka Elite City",
  "nameAr": "فندق إيليت سيتي",
  "descriptionEn": "Luxury beachfront hotel offering sea-view suites, fine dining, and conference centers.",
  "descriptionSo": "Hoteel raaxo leh oo ku yaal xeebta oo bixiya qolal eegaya badda iyo cuntooyin wanaagsan.",
  "descriptionAr": "فندق فاخر المطل على البحر يوفر أجنحة مع إطلالات بحرية ومطاعم راقية.",
  "starRating": 5,
  "priceRange": "$$$$",
  "amenities": ["WiFi", "Pool", "Airport Shuttle", "Ocean View", "Restaurant"],
  "imageUrls": ["https://example.com/hotel1.jpg"],
  "latitude": 2.0440,
  "longitude": 45.3590,
  "city": "Mogadishu",
  "region": "Banaadir",
  "verificationStatus": "VERIFIED"
}
```

### 4. Collection: `safety_alerts`
Document ID: `alert_101`...

```json
{
  "id": "alert_101",
  "titleEn": "Weather Advisory: High Coastal Tide",
  "titleSo": "Digniin Cimilada: Mawjadaha Xeebta",
  "titleAr": "تنبيه جوي: ارتفاع المد البحري",
  "messageEn": "Swimmers at Jazeera Beach are advised to exercise caution due to elevated afternoon tides.",
  "messageSo": "Dabaal-degayaasha xeebta Jaziira waxaa lagula talinayaa inay taxaddar muujiyaan.",
  "messageAr": "يُنصح السباحون في شاطئ الجزيرة بتوخي الحذر بسبب ارتفاع حركة المد والجزر.",
  "severity": "WARNING",
  "region": "Banaadir",
  "timestamp": 1715050000000,
  "active": true
}
```

### 5. Collection: `users` & `users/{userId}/favorites`
Document ID: `user_uid_123`

```json
{
  "uid": "user_uid_123",
  "email": "traveler@example.com",
  "displayName": "Amina Ali",
  "preferredLanguage": "so",
  "createdAt": 1715000000000
}
```

Subcollection Document `favorites/{destinationId}`:
```json
{
  "destinationId": "dest_liido_beach",
  "savedAt": 1715060000000
}
```

---

## 4. Verification Status Rules

Firestore enforce strict values for `verificationStatus`:

1. **`VERIFIED`**: Location, operational state, photography, and safety verified by government sources, official partner organizations, or accredited tourism boards.
2. **`NEEDS_REVIEW`**: Location pending field verification or updated photograph verification.
3. **`TEMPORARILY_UNAVAILABLE`**: Seasonal closure or under renovation.
4. **`SAFETY_WARNING`**: Location has travel restrictions or safety advisory attached.

*Strict Rule*: Information must never be invented. All destination entries must cite an accredited `source`.

---

## 5. Security Rules Definition (`firestore.rules`)

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    
    // Public Read Access for Destinations, Categories, Hotels, Restaurants & Alerts
    match /destinations/{destId} {
      allow read: if true;
      allow write: if request.auth != null && request.auth.token.admin == true;
    }
    match /categories/{catId} {
      allow read: if true;
      allow write: if request.auth != null && request.auth.token.admin == true;
    }
    match /hotels/{hotelId} {
      allow read: if true;
      allow write: if request.auth != null && request.auth.token.admin == true;
    }
    match /restaurants/{restId} {
      allow read: if true;
      allow write: if request.auth != null && request.auth.token.admin == true;
    }
    match /safety_alerts/{alertId} {
      allow read: if true;
      allow write: if request.auth != null && request.auth.token.admin == true;
    }

    // User Profile & Favorites: Private to individual user
    match /users/{userId} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
      
      match /favorites/{favId} {
        allow read, write: if request.auth != null && request.auth.uid == userId;
      }
    }
  }
}
```
