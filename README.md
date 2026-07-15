# YouTube Explorer

An Android app that searches the YouTube Data API v3 and shows the results in two tabs:
a scrollable list of videos, and a details view for the selected one.

## Setup

The YouTube API key is not stored in the source code. It is read from `local.properties`,
which is excluded from version control by `.gitignore`.

To build the project, add your own key to `local.properties`:

```properties
youtube.api.key=YOUR_KEY_HERE
```

`app/build.gradle` reads that value at build time and exposes it to the code as
`BuildConfig.YOUTUBE_API_KEY`. If the key is missing the project still compiles, but every
API request fails with an error from the server.

Note: this keeps the key out of the repository, but it does not hide it from the compiled
APK — anyone can extract strings from an APK. For a real app the key would sit behind a
backend. For coursework, keeping it out of git is the point.

## Structure

| File | Role |
|------|------|
| `MainActivity` | Hosts the toolbar, the tabs, and the ViewPager2. Owns the search and refresh actions. |
| `VideoListFragment` | Tab 1 — lists the API results in a RecyclerView. |
| `VideoDetailFragment` | Tab 2 — shows details of the selected video. |
| `VideoViewModel` | Shared state for both tabs. |
| `VideoAdapter` | Binds video rows, and hosts the per-item popup menu. |
| `VideoItem` | Plain model for one video. |
| `FetchVideosTask` | Runs the API call off the main thread. |
| `YoutubeApi` | Builds the request and parses the JSON response. |
| `NotificationHelper` | Posts a notification when a fetch succeeds or fails. |
| `OnVideoSelectedListener` | Lets the list tab ask the Activity to switch tabs. |

## How the two tabs share data

This is the core of the design. `VideoViewModel` is scoped to the hosting Activity:

```java
viewModel = new ViewModelProvider(requireActivity()).get(VideoViewModel.class);
```

Because both fragments pass `requireActivity()` (and not `this`), they receive the **same**
ViewModel instance. Data — the loaded list, the selected video, the loading flag, the error
message — travels between the tabs through that shared instance, so neither fragment holds a
reference to the other.

Each piece of state is `LiveData`. A fragment observes what it cares about, and the UI updates
whenever the value changes:

- `VideoListFragment` observes `videos`, `loading`, and `errorMessage`.
- `VideoDetailFragment` observes `selectedVideo`.

`setVideos()` also picks a sensible default: whenever a new list arrives and nothing valid is
selected, Tab 2 falls back to the first item instead of showing an empty screen.

## Switching tabs after a selection

When a video is picked, the list fragment needs the ViewPager to move to Tab 2 — but the
fragment should not reach into the Activity's views. `OnVideoSelectedListener` solves this:
`MainActivity` implements it, the fragment grabs it in `onAttach()`, and calls
`onVideoSelected()`. The Activity decides what that means (`viewPager.setCurrentItem(1, true)`).

## Background work

`FetchVideosTask` extends `AsyncTask`: `doInBackground()` performs the network call,
`onPreExecute()` / `onPostExecute()` update the ViewModel on the main thread. Network calls
cannot run on the main thread, so `YoutubeApi.search()` must only ever be called from here.

The task holds the Context in a `WeakReference` (and uses the application Context) so that a
request still in flight during a screen rotation cannot leak the destroyed Activity.

## Menus

The app uses two menus:

- **Options menu** (`menu_main.xml`) — search and refresh in the toolbar. The search item uses
  `actionViewClass` with `androidx.appcompat.widget.SearchView`. The import in `MainActivity`
  must be the **androidx** SearchView; `android.widget.SearchView` is a different, unrelated
  class and casting to it throws `ClassCastException`.
- **Popup menu** (`menu_item_popup.xml`) — per-row actions ("view details" / "watch"), opened
  from the ⋮ button in `VideoAdapter`.

## Notifications

After each fetch, `NotificationHelper` posts a success or failure notification. A notification
channel is required from Android 8 (API 26), and `POST_NOTIFICATIONS` must be requested at
runtime from Android 13 (API 33) — `MainActivity` asks for it on startup, and
`NotificationHelper.show()` returns early if it was denied.

## Layouts

- `activity_main.xml` — CoordinatorLayout with an AppBarLayout (Toolbar + TabLayout) and the ViewPager2.
- `fragment_video_list.xml` — SwipeRefreshLayout wrapping the RecyclerView, plus a progress bar and message.
- `fragment_video_detail.xml` — scrollable details view.
- `item_video.xml` — one row: thumbnail, title, channel, date, overflow button.

All layouts declare the `app` namespace as `http://schemas.android.com/apk/res-auto`.

## Requirements

- Android Studio, JDK 17
- `minSdk` 26, `targetSdk` / `compileSdk` 34
- A YouTube Data API v3 key
