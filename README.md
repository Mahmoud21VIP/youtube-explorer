# YouTube Explorer

An Android app that searches YouTube using the YouTube Data API v3 and shows the results
in two tabs: a list of videos, and the details of the selected one. Built for Mobile App
Development 2.

## Features

- Search from the toolbar, or refresh the last search.
- Tab 1 lists the results: thumbnail, title, channel and publish date.
- Tab 2 shows the selected video with its description and a "watch" button.
- Popup menu on each row to view details or open the video in YouTube.
- Pull to refresh, loading indicator, and a notification when a search finishes.
- Handles empty input, network errors and "no results".

## Tech used

- Java
- `HttpURLConnection` for the network request (runs on a background thread via `AsyncTask`)
- `org.json` for parsing the JSON response
- ViewPager2 + TabLayout for the tabs
- ViewModel + LiveData to share data between the two tabs
- RecyclerView + CardView for the list
- Glide for loading the thumbnails

## How to run

1. Open the project in Android Studio.
2. Add your YouTube API key to `local.properties`:

   ```properties
   youtube.api.key=YOUR_KEY_HERE
   ```

3. Let Gradle sync and download the dependencies.
4. Run the app on an emulator or a real device (needs an internet connection).

The key is not stored in the code. `app/build.gradle` reads it from `local.properties`
(which git ignores) and passes it to the app as `BuildConfig.YOUTUBE_API_KEY`. Get your
own key from the Google Cloud Console.

## How it works

**The two tabs share one ViewModel.** Both fragments ask for it with
`new ViewModelProvider(requireActivity())` - because they pass the Activity and not
themselves, they get the same instance. The loaded list, the selected video, the loading
flag and the error message all live there, so neither tab needs a reference to the other.
Each value is LiveData, so the UI updates on its own when the value changes.

**Switching tabs after a selection.** The list fragment should not touch the Activity's
ViewPager directly, so it calls `OnVideoSelectedListener` instead. MainActivity implements
it and decides what happens (move to tab 2).

**Background work.** Network calls cannot run on the main thread, so `FetchVideosTask`
does the request in `doInBackground()` and updates the ViewModel in `onPostExecute()`.
It keeps the Context in a `WeakReference` so a request still running during a screen
rotation cannot leak the old Activity.

**Two menus.** The toolbar menu (`menu_main.xml`) has search and refresh. The search item
uses `actionViewClass` with `androidx.appcompat.widget.SearchView` - the import in
MainActivity must be the androidx one, since `android.widget.SearchView` is a different
class and casting to it crashes. The popup menu (`menu_item_popup.xml`) opens from the
button on each row.

**Notifications.** A notification channel is needed from Android 8, and the
`POST_NOTIFICATIONS` permission is requested at runtime from Android 13.

## Project structure

```
app/src/main/java/com/example/youtubeexplorer/
    MainActivity.java            - toolbar, tabs, search and refresh
    VideoListFragment.java       - tab 1, the list
    VideoDetailFragment.java     - tab 2, the details
    VideoViewModel.java          - shared data for both tabs
    VideoPagerAdapter.java       - supplies the two tabs to the ViewPager
    VideoAdapter.java            - RecyclerView adapter + popup menu
    VideoItem.java               - data for one video
    FetchVideosTask.java         - runs the API call off the main thread
    YoutubeApi.java              - builds the URL, calls the API, parses JSON
    NotificationHelper.java      - notification channel and notifications
    OnVideoSelectedListener.java - lets tab 1 ask the Activity to switch tabs

app/src/main/res/layout/
    activity_main.xml            - toolbar, tabs, ViewPager2
    fragment_video_list.xml      - swipe refresh, list, progress bar
    fragment_video_detail.xml    - the details view
    item_video.xml               - one row in the list

app/src/main/res/menu/
    menu_main.xml                - search and refresh
    menu_item_popup.xml          - per-row actions
```
