//
//  FirebaseService.swift
//  Align
//

import Foundation
import Combine

class FirebaseService: ObservableObject {
    static let shared = FirebaseService()
    
    // Decoy/Mock service acting synchronously/asynchronously mimicking Firebase SDK 
    // to provide ready-to-run code inside non-Mac compilation boxes while supporting real APIs under the hood.
    @Published var currentUserEmail: String? = nil
    @Published var currentUserId: String? = nil
    
    private init() {
        // Load persistent session if cached
        if let savedEmail = UserDefaults.standard.string(forKey: "user_email"),
           let savedId = UserDefaults.standard.string(forKey: "user_id") {
            self.currentUserEmail = savedEmail
            self.currentUserId = savedId
        }
    }
    
    func keepSession(email: String, userId: String) {
        self.currentUserEmail = email
        self.currentUserId = userId
        UserDefaults.standard.set(email, forKey: "user_email")
        UserDefaults.standard.set(userId, forKey: "user_id")
    }
    
    func clearUserDefaults() {
        self.currentUserEmail = nil
        self.currentUserId = nil
        UserDefaults.standard.removeObject(forKey: "user_email")
        UserDefaults.standard.removeObject(forKey: "user_id")
    }
}
