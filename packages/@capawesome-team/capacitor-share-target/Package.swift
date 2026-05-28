// swift-tools-version: 5.9
import PackageDescription

let package = Package(
    name: "CapawesomeTeamCapacitorShareTarget",
    platforms: [.iOS(.v15)],
    products: [
        .library(
            name: "CapawesomeTeamCapacitorShareTarget",
            targets: ["ShareTargetPlugin"])
    ],
    dependencies: [
        .package(url: "https://github.com/ionic-team/capacitor-swift-pm.git", from: "8.0.0")
    ],
    targets: [
        .target(
            name: "ShareTargetPlugin",
            dependencies: [
                .product(name: "Capacitor", package: "capacitor-swift-pm"),
                .product(name: "Cordova", package: "capacitor-swift-pm")
            ],
            path: "ios/Plugin"),
        .testTarget(
            name: "ShareTargetPluginTests",
            dependencies: ["ShareTargetPlugin"],
            path: "ios/PluginTests")
    ]
)
