// swift-tools-version: 5.9
import PackageDescription

let package = Package(
    name: "CapawesomeTeamCapacitorSecurePreferences",
    platforms: [.iOS(.v15)],
    products: [
        .library(
            name: "CapawesomeTeamCapacitorSecurePreferences",
            targets: ["SecurePreferencesPlugin"])
    ],
    dependencies: [
        .package(url: "https://github.com/ionic-team/capacitor-swift-pm.git", from: "8.0.0"),
        .package(name: "KeychainSwift", url: "https://github.com/evgenyneu/keychain-swift.git", .upToNextMinor(from: "24.0.0"))
    ],
    targets: [
        .target(
            name: "SecurePreferencesPlugin",
            dependencies: [
                .product(name: "Capacitor", package: "capacitor-swift-pm"),
                .product(name: "Cordova", package: "capacitor-swift-pm"),
                .product(name: "KeychainSwift", package: "KeychainSwift")
            ],
            path: "ios/Plugin"),
        .testTarget(
            name: "SecurePreferencesPluginTests",
            dependencies: ["SecurePreferencesPlugin"],
            path: "ios/PluginTests")
    ]
)
