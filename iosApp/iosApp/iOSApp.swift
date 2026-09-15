import SwiftUI
import ComposeApp
import GoogleMaps
import GoogleMobileAds

@main
struct iOSApp: App {
    init() {
        GoogleMobileAds.MobileAds.shared.start()
        GMSServices.provideAPIKey(apiKey)
        KoinKt.doInitKoin()
    }
    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}
