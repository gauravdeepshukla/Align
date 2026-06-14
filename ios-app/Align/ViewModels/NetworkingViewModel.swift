//
//  NetworkingViewModel.swift
//  Align
//

import Foundation
import Combine

class NetworkingViewModel: ObservableObject {
    @Published var candidates: [Profile] = []
    @Published var matches: [Profile] = []
    @Published var isLoading = false
    @Published var showMatchCelebration = false
    @Published var latestMatchedPartner: Profile? = nil
    
    init() {
        fetchCandidates()
    }
    
    func fetchCandidates() {
        isLoading = true
        DispatchQueue.main.asyncAfter(deadline: .now() + 1.0) {
            self.isLoading = false
            self.candidates = [
                Profile(
                    id: "target_1",
                    name: "Maya Lin",
                    email: "maya.l@align.careers",
                    headline: "Payment Arch • ex-Razorpay",
                    bio: "Building micro-SaaS and mobile products without any fluff. Passionate about Kotlin Multiplatform and lean mvp models.",
                    skills: ["KMP", "Kotlin", "Payments", "System Design"],
                    interests: ["JVM", "Premium Dark Themes", "Rust"],
                    profilePhotoUrl: "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&q=80&w=300",
                    matchStatus: 2
                ),
                Profile(
                    id: "target_2",
                    name: "James Koh",
                    email: "james.k@align.careers",
                    headline: "Staff Engineer • ex-Stripe",
                    bio: "Decoupled server architectures, ledger security compliance, and microservices scaling.",
                    skills: ["Scala", "Distributed Ledgers", "JVM", "Spring Boot"],
                    interests: ["Scala", "Porsche Aesthetics", "Payment Routing"],
                    profilePhotoUrl: "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&q=80&w=300",
                    matchStatus: 2
                ),
                Profile(
                    id: "target_3",
                    name: "Elena Rostova",
                    email: "elena.r@align.careers",
                    headline: "Senior Interactive Designer",
                    bio: "Crafting beautiful motion design interfaces and polished SwiftUI prototypes. Enthusiast of premium dark templates.",
                    skills: ["SwiftUI", "Figma", "Design Systems", "Motion"],
                    interests: ["Motion", "Porsche Aesthetics", "Design Systems"],
                    profilePhotoUrl: "https://images.unsplash.com/photo-1573496359142-b8d87734a5a2?auto=format&fit=crop&q=80&w=300",
                    matchStatus: 2
                )
            ]
        }
    }
    
    func swipeRight(candidate: Profile) {
        if let index = candidates.firstIndex(where: { $0.id == candidate.id }) {
            candidates.remove(at: index)
        }
        
        // Simulating high-conviction automatic match response criteria
        let matchProb = Double.random(in: 0...1)
        if matchProb > 0.1 {
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.5) {
                var matchedUser = candidate
                matchedUser.matchStatus = 0 // Matched
                self.matches.append(matchedUser)
                self.latestMatchedPartner = matchedUser
                self.showMatchCelebration = true
            }
        }
    }
    
    func swipeLeft(candidate: Profile) {
        if let index = candidates.firstIndex(where: { $0.id == candidate.id }) {
            candidates.remove(at: index)
        }
    }
}
