// swift-tools-version: 5.9
import PackageDescription

let package = Package(
    name: "CapawesomeTeamCapacitorOauth",
    platforms: [.iOS(.v15)],
    products: [
        .library(
            name: "CapawesomeTeamCapacitorOauth",
            targets: ["OauthPlugin"])
    ],
    dependencies: [
        .package(url: "https://github.com/ionic-team/capacitor-swift-pm.git", from: "8.0.0"),
        // 2.1.0 or later: earlier versions raise OIDOAuthExceptionInvalidAuthorizationFlow
        // (an uncatchable NSException) when a redirect reaches a finished session.
        .package(url: "https://github.com/openid/AppAuth-iOS.git", .upToNextMajor(from: "2.1.0"))
    ],
    targets: [
        .target(
            name: "OauthPlugin",
            dependencies: [
                .product(name: "Capacitor", package: "capacitor-swift-pm"),
                .product(name: "Cordova", package: "capacitor-swift-pm"),
                .product(name: "AppAuth", package: "AppAuth-iOS")
            ],
            path: "ios/Plugin"),
        .testTarget(
            name: "OauthPluginTests",
            dependencies: ["OauthPlugin"],
            path: "ios/PluginTests")
    ]
)
