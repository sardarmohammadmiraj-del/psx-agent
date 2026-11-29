# PSX 3-Factor Agent

Screens Pakistan Stock Exchange stocks with the 3-Factor Buy / Sell rules, adds a history-based proposal and broker ratings, and refreshes every 10 minutes. A screening aid, not investment advice.

## Install the Android app
Download `apk/psx-agent.apk` on your phone, open it, and allow "Install unknown apps" for your browser or Files app when asked.
The app fetches PSX data itself, so it does not need the proxy.

## Web version
`index.html` is published with GitHub Pages. Live PSX data there may be blocked by the browser; see `proxy/`.

## Rebuild the APK
See `android/build.sh`. Keep your signing key private and never commit it.
