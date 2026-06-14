# ReqBeacon

ReqBeacon is an Android API status checker app. It helps users save API endpoints, choose an HTTP method, optionally send JSON data, run status checks, and see whether each API is reachable or failing.

The project is written in Kotlin and uses Android XML layouts, Room for local storage, RecyclerView for endpoint lists, and OkHttp for API checks.

## Main Features

- Save an API endpoint name, full URL, HTTP method, optional headers JSON, and optional body JSON.
- Choose request methods such as `GET`, `POST`, `PUT`, `DELETE`, `PATCH`, and `HEAD`.
- Display saved APIs in a `RecyclerView`.
- Add a new API endpoint.
- Tap a saved endpoint to view its details.
- Edit an endpoint using the same screen/layout as the add endpoint flow.
- Swipe an endpoint left to confirm and delete it.
- Check API status using OkHttp and show the latest result clearly.
- Store the latest status, status code, response time, checked time, and error message.
- Run checks automatically while the main screen is active.
- Includes a worker class for periodic background checks.

## Tech Stack

- Kotlin
- Android XML layouts
- View Binding
- RecyclerView
- Room database
- OkHttp
- WorkManager
- Material Components
- AppCompat
- ConstraintLayout

> Note: Retrofit is not currently used in this project. API checks are performed directly with OkHttp.

## How To Use The App

1. Open ReqBeacon.
2. Go to the API list screen.
3. Tap the add button.
4. Enter an endpoint name.
5. Enter the full API URL, including `http://` or `https://`.
6. Select the HTTP method.
7. Add raw JSON body data if the method needs a request body.
8. Optionally add headers as JSON.
9. Save the endpoint.
10. Tap an endpoint to view its details.
11. Check the latest status result from the main screen or endpoint detail screen after checks run.
12. Swipe left on an endpoint in the list to delete it.

### Request Body Example

```json
{
  "username": "demo",
  "password": "demo123"
}
```

### Headers JSON Example

```json
{
  "Accept": "application/json",
  "Content-Type": "application/json"
}
```

## Status Results

ReqBeacon maps HTTP responses into simple status labels:

- `UP`: HTTP `2xx`
- `REDIRECT`: HTTP `3xx`
- `UNAUTHORIZED`: HTTP `401` or `403`
- `CLIENT_ERROR`: other HTTP `4xx`
- `DOWN`: HTTP `5xx`
- `TIMEOUT`: request timeout
- `NETWORK_ERROR`: host not found or no network connection
- `ERROR`: another request error occurred

The app also saves the latest HTTP status code, response time, checked timestamp, and error message when available.

## Development Setup

1. Clone the repository.

```bash
git clone <repository-url>
```

2. Open the project in Android Studio.
3. Sync Gradle.
4. Run the app on an Android emulator or physical device.

The app requires internet access because it sends HTTP/HTTPS requests to the saved API endpoints.

## Project Structure

```text
app/src/main/java/com/tripsdoc/apistatuschecker/
+-- MainActivity.kt
+-- ApiStatusChecker.kt
+-- adapter/
|   +-- APIStatusAdapter.kt
+-- data/db/
|   +-- ApiDao.kt
|   +-- ApiEndpointEntity.kt
|   +-- ApiCheckHistoryEntity.kt
|   +-- AppDatabase.kt
+-- network/
|   +-- ApiStatusChecker.kt
|   +-- ApiCheckResult.kt
+-- repository/
|   +-- ApiRepository.kt
+-- ui/
|   +-- AddActivity.kt
|   +-- ApiDetailActivity.kt
|   +-- ListActivity.kt
+-- worker/
    +-- ApiCheckWorker.kt
```

## Warning And Known Development Issues

### Global Cleartext HTTP Is Enabled

The project currently uses this network security config:

```xml
<base-config cleartextTrafficPermitted="true" />
```

This allows cleartext HTTP traffic globally. It is useful during development when testing local APIs or development APIs that still use `http://`, but it is not recommended for production because it permits unencrypted HTTP traffic for every domain.

Before release, replace this with a safer domain-specific `network_security_config.xml`. For example, allow cleartext only for `localhost`, the Android emulator host IP `10.0.2.2`, or a specific development domain.

Production APIs should use HTTPS.

### Background Worker May Not Be Registered

The project includes an `Application` class named `ApiStatusChecker` that schedules a periodic WorkManager check every 15 minutes. However, the manifest currently does not declare this class with `android:name`.

If periodic background checks are expected, register the application class in `AndroidManifest.xml`.

### Manual Check Button Is Not Currently Wired

The code currently checks APIs automatically while the main screen is active. A dedicated manual check/run button is not clearly wired in the current activity code. If the app should let users manually check a single endpoint on demand, add that action to the detail screen or list item UI.

### Dependency Notes

- `release` currently has `minifyEnabled false`. For production, consider enabling shrinking/obfuscation and testing the release build carefully.

### Other Security And Maintenance Notes

- No hardcoded production base URL was found in the inspected source code.
- No hardcoded real token or password was found in the inspected source code. There is only an example token string in a code comment.
- No obvious sensitive request/response logging was found.
- Basic network error handling exists for timeout, unknown host, and general exceptions.
- `data_extraction_rules.xml` still contains a generated TODO comment about backup include/exclude rules. Review backup behavior before release.

## Security Notes

- Do not store real tokens, passwords, API keys, or private credentials in the app during development.
- Do not commit secrets to GitHub.
- Avoid logging sensitive request body, response body, headers, tokens, or passwords.
- Use HTTPS for production APIs.
- Be careful when saving request bodies locally, because they may contain private test data.
- Use domain-specific cleartext rules only for development hosts if HTTP is required during testing.

## Future Improvements

- Manual check/run button for a single endpoint.
- Request history screen.
- Response time charts or trend view.
- Clear status badge and color legend.
- Import/export endpoint list.
- Environment support such as Dev, Staging, and Production.
- Headers editor with key/value inputs.
- Better JSON validation before saving.
- Better error messages for invalid URLs and invalid headers/body JSON.
- Optional authentication helpers for common API auth patterns.
- Release-ready network security configuration.

## Planned Features

These ideas are not guaranteed to be fully implemented in the current project yet:

- Full request history browsing.
- Manual one-tap endpoint checks from the detail screen.
- Import/export support.
- Environment switching.
- Advanced header editing.
