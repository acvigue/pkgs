// swift-tools-version: 6.1
import PackageDescription

let package = Package(
    name: "CapawesomeTeamCapacitorSqlite",
    platforms: [.iOS(.v15)],
    products: [
        .library(
            name: "CapawesomeTeamCapacitorSqlite",
            targets: ["SqlitePlugin"])
    ],
    traits: [
        .default(enabledTraits: ["SQLite"]),
        .trait(
            name: "SQLite",
            description: "Uses the system-provided SQLite."
        ),
        .trait(
            name: "SQLCipher",
            description: "Enables SQLCipher encryption support."
        )
    ],
    dependencies: [
        .package(url: "https://github.com/ionic-team/capacitor-swift-pm.git", from: "8.0.0"),
        .package(
            url: "https://github.com/stephencelis/SQLite.swift.git",
            from: "0.15.5",
            traits: [
                .init(
                    name: "SQLCipher",
                    condition: .when(traits: ["SQLCipher"])
                )
            ]
        ),
        .package(url: "https://github.com/sqlcipher/SQLCipher.swift", from: "4.11.0")
    ],
    targets: [
        .target(
            name: "SqlitePlugin",
            dependencies: [
                .product(name: "Capacitor", package: "capacitor-swift-pm"),
                .product(name: "Cordova", package: "capacitor-swift-pm"),
                .product(name: "SQLite", package: "SQLite.swift"),
                .product(name: "SQLCipher", package: "SQLCipher.swift",
                         condition: .when(traits: ["SQLCipher"]))
            ],
            path: "ios/Plugin",
            swiftSettings: [
                .define("CAPAWESOME_INCLUDE_SQLCIPHER", .when(traits: ["SQLCipher"]))
            ]),
        .testTarget(
            name: "SqlitePluginTests",
            dependencies: ["SqlitePlugin"],
            path: "ios/PluginTests")
    ],
    swiftLanguageModes: [.v5]
)
