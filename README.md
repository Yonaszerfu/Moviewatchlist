# 🎬 Movie Watch List

An Android app that helps users discover movies and series and keep a personal list of what to watch. Users can browse by category, search for titles, view details, and save favorites, while an admin can add and manage movies.

![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)
![Language](https://img.shields.io/badge/Language-Java-ED8B00?logo=openjdk&logoColor=white)
![Database](https://img.shields.io/badge/Database-Room%20(SQLite)-blue)

## 📱 Screenshots

| Home | Movie Details | Favorites |
|------|---------------|-----------|
| ![Home](screenshots/home.png) | ![Details](screenshots/details.png) | ![Favorites](screenshots/favorites.png) |

## ✨ Features

- **Browse by category:** Animated, Comedy and more, shown in a clean streaming-style layout
- **Search:** find movies and series quickly by title
- **Movie details:** poster, description, rating and category
- **Favorites:** save movies to a personal watch list
- **Admin panel:** secure admin login to add, edit and update movies
- **Role selection:** separate experience for users and admins
- **Offline storage:** movies are saved locally with a Room database
- **Settings and Contact Us:** app preferences and a way to reach the developer

## 🛠️ Built With

- **Language:** Java
- **IDE:** Android Studio
- **Database:** Room (SQLite)
- **API:** Movie search service via Retrofit
- **UI:** XML layouts, Material Design components, RecyclerView, Bottom Navigation

## 🚀 Getting Started

1. Clone the repository
   ```bash
   git clone https://github.com/Yonaszerfu/Moviewatchlist.git
   ```
2. Open the project in **Android Studio**
3. Let Gradle sync finish
4. If the app uses a movie API, add your API key (see below)
5. Run the app on an emulator or a real Android device

### 🔑 API key

Add your key to `local.properties` (this file is not uploaded to GitHub):

```
MOVIE_API_KEY=your_key_here
```

## 📂 Project Structure

```
app/src/main/
├── java/com/example/moviewatchlist/
│   ├── MainActivity.java
│   ├── AddMovieActivity.java
│   ├── MovieDetailActivity.java
│   ├── FavoritesActivity.java
│   ├── SearchActivity.java
│   ├── AdminLoginActivity.java
│   └── AppDatabase.java
└── res/                 # layouts, drawables, menus, themes
```

## 🗺️ Future Improvements

- User accounts and cloud sync
- Trailers and reviews
- Dark and light theme toggle
- Notifications for new releases

## 👨‍💻 Author

**Yonas Zerfu**
Full Stack Developer and UI/UX Designer, Dire Dawa, Ethiopia

- 🌐 Portfolio: [yonaszerfu.pro.et](https://yonaszerfu.pro.et)
- 💻 GitHub: [@Yonaszerfu](https://github.com/Yonaszerfu)

## 📄 License

This project is for learning and portfolio purposes.
