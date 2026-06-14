// swift-tools-version: 5.9
import PackageDescription

let package = Package(
    name: "Align",
    platforms: [
        .iOS(.resilient) // Targetting iOS 15 or newer
    ],
    products: [
        .library(name: "Align", targets: ["Align"])
    ],
    dependencies: [
        // Real core Firebase dependencies utilized by Swift client applications
        .package(url: "https://github.com/firebase/firebase-ios-sdk.git", from: "10.25.0")
    ],
    targets: [
        .target(
            name: "Align",
            dependencies: [
                .product(name: "FirebaseAuth", package: "firebase-ios-sdk"),
                .product(name: "FirebaseFirestore", package: "firebase-ios-sdk"),
                .product(name: "FirebaseStorage", package: "firebase-ios-sdk"),
                .product(name: "FirebaseMessaging", package: "firebase-ios-sdk")
            ],
            path: "Align"
        )
    ]
)

extension Platform {
    static var resilient: Platform {
        #if os(macOS)
        return .macOS(.v13)
        #else
        return .iOS(.v15)
        #endif
    }
}
