# Photos App

[![CI](https://github.com/halilozel1903/PhotosApp/actions/workflows/ci.yml/badge.svg)](https://github.com/halilozel1903/PhotosApp/actions/workflows/ci.yml)

![Flickr](docs/flickr.jpg)

An Android app in Java that shows the latest photos uploaded to Flickr. It loads more as you scroll, opens a photo in full size, and keeps a list of favorites on the device.

## Screenshots

| Photos | More photos | Detail | Detail |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/home.jpeg" width="200" alt="Photo grid"> | <img src="docs/screenshots/home1.jpeg" width="200" alt="Photo grid, scrolled"> | <img src="docs/screenshots/detail.jpeg" width="200" alt="Photo detail"> | <img src="docs/screenshots/detail1.jpeg" width="200" alt="Another photo detail"> |

These were taken with an earlier version of the app.

## Features

- Latest photos in a grid, 20 at a time, with pull to refresh
- Photo detail with share and favorite buttons
- Favorites that stay on the device
- English and Turkish

## Set up the API key

1. Create a key in the [Flickr App Garden](https://www.flickr.com/services/apps/create/).
2. Add it to `local.properties` in the root of the project. Git ignores this file, so the key stays on your computer:

   ```properties
   FLICKR_API_KEY=your_key
   ```

An environment variable with the same name works too.

## Run it

Open the project in a current Android Studio and run the `app` configuration, or build it from the command line with JDK 21:

```bash
git clone https://github.com/halilozel1903/PhotosApp.git
cd PhotosApp
./gradlew installDebug
```

The app needs Android 7.0 (API 24) or newer.

## How it is built

MVVM with one activity and three fragments:

```
java/com/halil/ozel/photosapp/
├── api/          Retrofit service for flickr.photos.getRecent
├── data/         Models, and the favorites in SharedPreferences
├── di/           Hilt modules
├── repository/   Loads a page of photos
├── ui/           Activity, fragments and adapters
├── utils/        Constants and image loading with Glide
└── viewmodel/    Pages, loading state and errors
```

Versions are in [`gradle/libs.versions.toml`](gradle/libs.versions.toml). Changes are in the [changelog](CHANGELOG.md).

## Support

If this project helps you, you can give me a cup of coffee

[!["Buy Me A Coffee"](https://www.buymeacoffee.com/assets/img/custom_images/orange_img.png)](https://www.buymeacoffee.com/halilozel1903)

## License

[MIT](LICENSE)
