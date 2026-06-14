//
//  ChatViewModel.swift
//  Align
//

import Foundation
import Combine

class ChatViewModel: ObservableObject {
    @Published var conversations: [Profile] = []
    @Published var activeMessages: [Message] = []
    @Published var activePartner: Profile? = nil
    @Published var textInput = ""
    
    init() {
        loadConversations()
    }
    
    func loadConversations() {
        // Pre-generating premium conversation list
        self.conversations = [
            Profile(
                id: "target_1",
                name: "Maya Lin",
                email: "maya.l@align.careers",
                headline: "Payment Arch • ex-Razorpay",
                bio: "KMP developer",
                skills: [],
                interests: [],
                profilePhotoUrl: "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&q=80&w=300",
                matchStatus: 0
            ),
            Profile(
                id: "target_3",
                name: "Elena Rostova",
                email: "elena.r@align.careers",
                headline: "Senior Interactive Designer",
                bio: "SwiftUI Pro",
                skills: [],
                interests: [],
                profilePhotoUrl: "https://images.unsplash.com/photo-1573496359142-b8d87734a5a2?auto=format&fit=crop&q=80&w=300",
                matchStatus: 0
            )
        ]
    }
    
    func selectPartner(_ partner: Profile) {
        self.activePartner = partner
        loadActiveMessages()
    }
    
    func loadActiveMessages() {
        guard let partner = activePartner else { return }
        
        let pId = partner.id
        self.activeMessages = [
            Message(
                id: UUID().uuidString,
                senderId: pId,
                recipientId: FirebaseService.shared.currentUserId ?? "me",
                text: "Hey! Outstanding match score. What stack are you running on your mobile applications?",
                timestamp: Date().timeIntervalSince1970 * 1000 - 86400000,
                isSeen: true
            ),
            Message(
                id: UUID().uuidString,
                senderId: FirebaseService.shared.currentUserId ?? "me",
                recipientId: pId,
                text: "Hey Maya! We're building with SwiftUI and Kotlin Multiplatform in a clean reactive monorepo layout.",
                timestamp: Date().timeIntervalSince1970 * 1000 - 43200000,
                isSeen: true
            )
        ]
    }
    
    func sendMessage() {
        guard !textInput.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty,
              let partner = activePartner else { return }
        
        let sentMessage = Message(
            id: UUID().uuidString,
            senderId: FirebaseService.shared.currentUserId ?? "me",
            recipientId: partner.id,
            text: textInput,
            timestamp: Date().timeIntervalSince1970 * 1000,
            isSeen: false
        )
        
        activeMessages.append(sentMessage)
        let clearedText = textInput
        textInput = ""
        
        // Simulating matching real-time companion responses
        DispatchQueue.main.asyncAfter(deadline: .now() + 1.5) {
            let replyText: String
            switch partner.name {
            case "Maya Lin":
                replyText = "Excellent focus area. Scaled payment flows require strict ledger guarantees before you optimize latency. What kind of load metrics are you currently architecting for?"
            default:
                replyText = "That's deeply aligned with my current project scope. Let's huddle about terminal constraints soon!"
            }
            
            let receivedMessage = Message(
                id: UUID().uuidString,
                senderId: partner.id,
                recipientId: FirebaseService.shared.currentUserId ?? "me",
                text: replyText,
                timestamp: Date().timeIntervalSince1970 * 1000,
                isSeen: false
            )
            self.activeMessages.append(receivedMessage)
            
            // Mark all previous messages from sender as seen
            self.markAsSeen()
        }
    }
    
    func markAsSeen() {
        for index in 0..<activeMessages.count {
            if activeMessages[index].senderId != (FirebaseService.shared.currentUserId ?? "me") {
                activeMessages[index].isSeen = true
            }
        }
    }
}
