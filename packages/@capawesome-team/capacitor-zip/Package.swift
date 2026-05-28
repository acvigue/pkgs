// swift-tools-version: 5.9
import PackageDescription

let package = Package(
    name: "CapawesomeTeamCapacitorZip",
    platforms: [.iOS(.v16)],
    products: [
        .library(
            name: "CapawesomeTeamCapacitorZip",
            targets: ["ZipPlugin"])
    ],
    dependencies: [
        .package(url: "https://github.com/ionic-team/capacitor-swift-pm.git", from: "8.0.0"),
        .package(url: "https://github.com/ZipArchive/ZipArchive.git", .upToNextMinor(from: "2.6.0"))
    ],
    targets: [
        .target(
            name: "ZipPlugin",
            dependencies: [
                .product(name: "Capacitor", package: "capacitor-swift-pm"),
                .product(name: "Cordova", package: "capacitor-swift-pm"),
                .product(name: "ZipArchive", package: "ZipArchive")
            ],
            path: "ios/Plugin"),
        .testTarget(
            name: "ZipPluginTests",
            dependencies: ["ZipPlugin"],
            path: "ios/PluginTests")
    ]
)
