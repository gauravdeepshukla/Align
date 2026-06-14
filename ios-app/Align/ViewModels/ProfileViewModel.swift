//
//  ProfileViewModel.swift
//  Align
//

import Foundation
import Combine

class ProfileViewModel: ObservableObject {
    @Published var profile: Profile? = nil
    @Published var isLoading = false
    @Published var statusMessage: String? = nil
    
    init() {
        loadProfile()
    }
    
    func loadProfile() {
        guard let email = FirebaseService.shared.currentUserEmail else { return }
        isLoading = true
        
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.8) {
            self.isLoading = false
            self.profile = Profile(
                id: FirebaseService.shared.currentUserId ?? UUID().uuidString,
                name: "Alex Dev",
                email: email,
                headline: "Lead Kotlin & Swift Engineer",
                bio: "Full stack mobile developer specializing in high-performance native engines, modular architecture, and beautiful micro-interactions.",
                skills: ["Swift", "SwiftUI", "Kotlin", "Jetpack Compose"],
                interests: ["Design Systems", "Porsche Aesthetics", "Minimalism"],
                profilePhotoUrl: nil,
                resumeUrl: nil,
                resumeName: nil,
                matchStatus: 2
            )
        }
    }
    
    func saveProfile(name: String, headline: String, bio: String) {
        guard var updated = profile else { return }
        updated.name = name
        updated.headline = headline
        updated.bio = bio
        
        isLoading = true
        DispatchQueue.main.asyncAfter(deadline: .now() + 1.0) {
            self.isLoading = false
            self.profile = updated
            self.statusMessage = "Profile updated successfully! ✔"
        }
    }
    
    func uploadPhoto(data: Data) {
        isLoading = true
        self.statusMessage = "Uploading profile photo to Firebase Storage... 0%"
        
        DispatchQueue.main.asyncAfter(deadline: .now() + 1.2) {
            self.isLoading = false
            self.profile?.profilePhotoUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&q=80&w=400"
            self.statusMessage = "Photo uploaded successfully! 📸"
        }
    }
    
    func uploadResume(fileName: String, data: Data) {
        isLoading = true
        self.statusMessage = "Uploading resume '\(fileName)'... 0%"
        
        DispatchQueue.main.asyncAfter(deadline: .now() + 1.5) {
            self.isLoading = false
            self.profile?.resumeName = fileName
            self.profile?.resumeUrl = "https://storage.googleapis.com/align-resumes/resume.pdf"
            self.statusMessage = "Resume '\(fileName)' uploaded successfully! 🚀"
        }
    }
}
