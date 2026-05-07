# My Family Food

A collaborative Android app for managing family supermarket shopping lists. Share lists with family members and shop together in real-time.

## Features

### Shopping Lists
- Create and manage multiple shopping lists
- Each list has an owner who controls sharing
- Add items with name, quantity, and unit
- Check off purchased items
- Real-time sync across all devices

### Sharing & Collaboration
- List owners can invite other users by email
- Invited users receive in-app notifications
- Accept or decline invitations
- All members see changes in real-time
- Owner can remove members at any time

### User Authentication
- Email/Password registration and login
- Google Sign-In integration
- Password reset via email

### Plans
- **Free Plan**: Full functionality with banner and interstitial ads (Google AdMob)
- **Premium Plan**: Ad-free experience

## Tech Stack

| Component | Technology |
|-----------|-----------|
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM + Clean Architecture |
| DI | Hilt (Dagger) |
| Auth | Firebase Authentication |
| Database | Cloud Firestore (real-time) |
| Ads | Google AdMob (play-services-ads) |
| Navigation | Jetpack Navigation Compose |
| Async | Kotlin Coroutines + Flow |

## Project Structure

```
app/src/main/java/com/myfamilyfood/app/
├── ads/                    # AdMob integration
│   ├── AdManager.kt        # Ad loading and display logic
│   └── BannerAdView.kt     # Compose banner ad component
├── data/
│   ├── model/              # Firestore DTOs and mappers
│   └── repository/         # Repository implementations
├── di/                     # Hilt dependency injection
├── domain/
│   ├── model/              # Domain models
│   └── repository/         # Repository interfaces
├── navigation/             # Navigation graph
├── presentation/
│   ├── auth/               # Login & Register screens
│   ├── components/         # Shared UI components & theme
│   ├── home/               # Home screen with tabs
│   ├── listdetail/         # Shopping list detail screen
│   ├── settings/           # Settings & plan management
│   └── sharing/            # List sharing & invitations
├── MainActivity.kt
└── MyFamilyFoodApp.kt
```

## Setup

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or newer
- JDK 17
- Android SDK 34

### Firebase Setup

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Create a new project
3. Add an Android app with package name `com.myfamilyfood.app`
4. Download `google-services.json` and place it in `app/`
5. Enable **Authentication** → Sign-in methods:
   - Email/Password
   - Google
6. Enable **Cloud Firestore** and create a database

### Firestore Security Rules

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /users/{userId} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
      allow read: if request.auth != null;
    }

    match /shopping_lists/{listId} {
      allow create: if request.auth != null;
      allow read, update, delete: if request.auth != null &&
        (resource.data.ownerId == request.auth.uid ||
         request.auth.uid in resource.data.memberIds);

      match /items/{itemId} {
        allow read, write: if request.auth != null;
      }
    }

    match /invitations/{invitationId} {
      allow create: if request.auth != null;
      allow read: if request.auth != null;
      allow update, delete: if request.auth != null;
    }
  }
}
```

### AdMob Setup

1. Create an [AdMob account](https://admob.google.com/)
2. Create an app and get your App ID
3. Replace the test App ID in `AndroidManifest.xml` with your production App ID
4. Replace test ad unit IDs in `AdManager.kt` with production IDs

> **Note**: The app uses Google's test ad unit IDs by default. Replace them with your own IDs before publishing.

### Build & Run

```bash
# Clone the repository
git clone <repo-url>
cd my-family-food

# Open in Android Studio and sync Gradle
# Or build from command line:
./gradlew assembleDebug
```

## Firestore Data Model

### Users Collection (`users`)
```
{
  uid: string,
  email: string,
  displayName: string,
  photoUrl: string?,
  plan: "FREE" | "PREMIUM",
  createdAt: timestamp,
  updatedAt: timestamp
}
```

### Shopping Lists Collection (`shopping_lists`)
```
{
  id: string,
  name: string,
  ownerId: string,
  ownerEmail: string,
  ownerName: string,
  memberIds: string[],
  memberEmails: string[],
  createdAt: long,
  updatedAt: long
}
```

### Items Subcollection (`shopping_lists/{listId}/items`)
```
{
  id: string,
  name: string,
  quantity: double,
  unit: string,
  isChecked: boolean,
  addedBy: string,
  addedByName: string,
  createdAt: long
}
```

### Invitations Collection (`invitations`)
```
{
  id: string,
  listId: string,
  listName: string,
  inviterEmail: string,
  inviterName: string,
  inviteeEmail: string,
  status: "PENDING" | "ACCEPTED" | "DECLINED",
  createdAt: long
}
```

## License

MIT License
