# MovieMatch

You know that thing where you and your friends sit down for movie night, open Netflix, and somehow spend 45 minutes scrolling without picking anything? 

We built **MovieMatch** to fix that. Think **Kahoot meets Tinder**, but for movies. One person starts a room, everyone joins with a 5-letter code, and you all swipe through the same stack of movies. The second everyone in the room swipes right on the same one, it's a match and movie night actually starts.

## How it works

1. **Create or join a room:** Pick how many people are playing, generate a 5-letter code, and text it to the group using Android's share sheet.
2. **Wait in the lobby:** Watch everyone pop in live. Once at least two people are in, the host hits Start and everyone's screen jumps into swiping together.
3. **Swipe:** Everyone gets the exact same movie list from TMDB (and if your group is picky enough to burn through the first 20, it automatically loads the next page).
4. **Match:** Votes sync in real time. As soon as every active person in the room likes the same movie, the match screen pops up for everyone at once.

You can also hop into **Settings** to set your display name and toggle what shows up on the movie cards (genres, descriptions, release dates, ratings) if you want a cleaner look.

## Built with

- **Kotlin** (Android SDK)
- **Firebase Auth & Cloud Firestore** for anonymous sign-in (no accounts or passwords to deal with) and real-time lobby/vote syncing
- **TMDB API** for the movie catalog and posters (fetched on background threads)
- **SharedPreferences** for saving local user settings
- **Google AdMob** for a small banner ad in the lobby

## Code structure

We kept things organized with a straightforward MVC layout:

```text
app/src/main/java/com/example/moviematch/
├── controller/
│   ├── RoomController.kt     # Room creation, join validation, lobby state
│   └── VoteController.kt     # Movie loading, saving votes, match detection
├── model/
│   ├── Models.kt             # Room, Member, Movie, Vote data classes
│   ├── MovieAPI.kt           # TMDB API calls & JSON parsing
│   ├── PosterTask.kt         # Background thread image loader
│   ├── Preferences.kt        # SharedPreferences helper
│   ├── RoomRepository.kt     # Firestore queries for rooms & members
│   └── VoteRepository.kt     # Firestore writes & live listener for votes
└── view/
    ├── HomeActivity.kt       # Create / join screen
    ├── RoomActivity.kt       # Live lobby
    ├── SwipeActivity.kt      # Swiping & pagination
    ├── MatchActivity.kt      # Winning movie screen
    └── SettingsActivity.kt   # Name & card toggles
