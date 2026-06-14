//
//  Profile.swift
//  Align
//

import Foundation

struct Profile: Identifiable, Codable, Equatable {
    var id: String
    var name: String
    var email: String
    var headline: String
    var bio: String
    var skills: [String]
    var interests: [String]
    var profilePhotoUrl: String?
    var resumeUrl: String?
    var resumeName: String?
    var matchStatus: Int // 0 = Connected/Matched, 1 = Skipped, 2 = None
    var fcmToken: String?
    
    enum CodingKeys: String, CodingKey {
        case id
        case name
        case email
        case headline
        case bio
        case skills
        case interests
        case profilePhotoUrl = "profilePhotoUrl"
        case resumeUrl = "resumeUrl"
        case resumeName = "resumeName"
        case matchStatus = "matchStatus"
        case fcmToken = "fcmToken"
    }
}
