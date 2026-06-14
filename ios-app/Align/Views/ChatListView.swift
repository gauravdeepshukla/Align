//
//  ChatListView.swift
//  Align
//

import SwiftUI

struct ChatListView: View {
    @ObservedObject var chatViewModel: ChatViewModel
    @State private var selectedConversation: Profile? = nil
    
    let backgroundDark = Color(red: 10/255, green: 10/255, blue: 11/255)
    let surfaceDark = Color(red: 18/255, green: 18/255, blue: 20/255)
    let primaryNeon = Color(red: 195/255, green: 255/255, blue: 46/255)
    let textPrimary = Color(red: 244/255, green: 244/255, blue: 246/255)
    let textSecondary = Color(red: 160/255, green: 165/255, blue: 181/255)
    
    var body: some View {
        NavigationView {
            ZStack {
                backgroundDark.edgesIgnoringSafeArea(.all)
                
                VStack(alignment: .leading, spacing: 16) {
                    // Header Bar
                    VStack(alignment: .leading, spacing: 2) {
                        Text("COMMUNICATIONS")
                            .font(.system(size: 14, weight: .black, design: .monospaced))
                            .foregroundColor(primaryNeon)
                        Text("MUTUALLY SUPPORTED WORKSPACE THREADS")
                            .font(.system(size: 8, weight: .bold))
                            .foregroundColor(textSecondary)
                    }
                    .padding(.horizontal, 24)
                    .padding(.top, 16)
                    
                    ScrollView {
                        VStack(spacing: 12) {
                            if chatViewModel.conversations.isEmpty {
                                VStack(spacing: 12) {
                                    Spacer()
                                    Image(systemName: "bubble.left.and.bubble.right.fill")
                                        .font(.system(size: 32))
                                        .foregroundColor(textSecondary)
                                    Text("No messages yet")
                                        .font(.system(size: 14, weight: .bold))
                                        .foregroundColor(textPrimary)
                                    Text("Express symmetric support cards in Align Direct to initialize real-time conversations.")
                                        .font(.system(size: 11))
                                        .foregroundColor(textSecondary)
                                        .multilineTextAlignment(.center)
                                        .padding(.horizontal, 40)
                                }
                                .padding(.top, 100)
                            } else {
                                ForEach(chatViewModel.conversations) { item in
                                    Button(action: {
                                        chatViewModel.selectPartner(item)
                                        selectedConversation = item
                                    }) {
                                        HStack(spacing: 16) {
                                            if let photoUrl = item.profilePhotoUrl, let url = URL(string: photoUrl) {
                                                AsyncImage(url: url) { image in
                                                    image.resizable()
                                                        .aspectRatio(contentMode: .fill)
                                                } placeholder: {
                                                    Color.surfaceDarkMock
                                                }
                                                .frame(width: 50, height: 50)
                                                .clipShape(Circle())
                                            } else {
                                                Color.surfaceDarkMock
                                                    .frame(width: 50, height: 50)
                                                    .clipShape(Circle())
                                            }
                                            
                                            VStack(alignment: .leading, spacing: 4) {
                                                HStack {
                                                    Text(item.name)
                                                        .font(.system(size: 15, weight: .bold))
                                                        .foregroundColor(textPrimary)
                                                    Spacer()
                                                    Text("Online")
                                                        .font(.system(size: 10, weight: .bold, design: .monospaced))
                                                        .foregroundColor(primaryNeon)
                                                }
                                                
                                                Text(item.headline)
                                                    .font(.system(size: 12))
                                                    .foregroundColor(textSecondary)
                                                    .lineLimit(1)
                                            }
                                        }
                                        .padding()
                                        .background(surfaceDark)
                                        .cornerRadius(12)
                                        .overlay(RoundedRectangle(cornerRadius: 12).stroke(Color.white.opacity(0.05), lineWidth: 1))
                                    }
                                }
                            }
                        }
                        .padding(.horizontal, 24)
                    }
                    
                    // Invisible navigation logic backer sheet
                    NavigationLink(
                        destination: ConversationView(chatViewModel: chatViewModel),
                        isActive: Binding(
                            get: { selectedConversation != nil },
                            set: { if !$0 { selectedConversation = nil } }
                        )
                    ) {
                        EmptyView()
                    }
                }
            }
            .navigationBarHidden(true)
        }
    }
}
