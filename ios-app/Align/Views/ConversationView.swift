//
//  ConversationView.swift
//  Align
//

import SwiftUI

struct ConversationView: View {
    @ObservedObject var chatViewModel: ChatViewModel
    @Environment(\.presentationMode) var presentationMode
    
    let backgroundDark = Color(red: 10/255, green: 10/255, blue: 11/255)
    let surfaceDark = Color(red: 18/255, green: 18/255, blue: 20/255)
    let primaryNeon = Color(red: 195/255, green: 255/255, blue: 46/255)
    let textPrimary = Color(red: 244/255, green: 244/255, blue: 246/255)
    let textSecondary = Color(red: 160/255, green: 165/255, blue: 181/255)
    
    var body: some View {
        ZStack {
            backgroundDark.edgesIgnoringSafeArea(.all)
            
            VStack {
                // Partner Profile Bar header
                HStack(spacing: 16) {
                    Button(action: { presentationMode.wrappedValue.dismiss() }) {
                        Image(systemName: "chevron.left")
                            .font(.title3)
                            .foregroundColor(primaryNeon)
                    }
                    
                    if let partner = chatViewModel.activePartner {
                        if let photo = partner.profilePhotoUrl, let url = URL(string: photo) {
                            AsyncImage(url: url) { image in
                                image.resizable()
                                    .aspectRatio(contentMode: .fill)
                            } placeholder: {
                                Color.surfaceDarkMock
                            }
                            .frame(width: 38, height: 38)
                            .clipShape(Circle())
                        }
                        
                        VStack(alignment: .leading, spacing: 2) {
                            Text(partner.name)
                                .font(.system(size: 14, weight: .bold))
                                .foregroundColor(textPrimary)
                            Text(partner.headline)
                                .font(.system(size: 10))
                                .foregroundColor(textSecondary)
                                .lineLimit(1)
                        }
                    }
                    Spacer()
                }
                .padding(.horizontal, 20)
                .padding(.vertical, 12)
                .background(surfaceDark)
                
                // Active messages list output scroll
                ScrollView {
                    ScrollViewReader { sReader in
                        VStack(spacing: 16) {
                            ForEach(chatViewModel.activeMessages) { message in
                                let isMe = message.senderId == (FirebaseService.shared.currentUserId ?? "me")
                                
                                HStack {
                                    if isMe { Spacer() }
                                    
                                    VStack(alignment: isMe ? .trailing : .leading, spacing: 4) {
                                        Text(message.text)
                                            .font(.system(size: 13, weight: .medium))
                                            .padding(.horizontal, 14)
                                            .padding(.vertical, 10)
                                            .background(isMe ? primaryNeon : surfaceDark)
                                            .foregroundColor(isMe ? backgroundDark : textPrimary)
                                            .cornerRadius(12)
                                        
                                        // Message Status indicators
                                        HStack(spacing: 4) {
                                            Text(messageDateStr(message.timestamp))
                                                .font(.system(size: 9))
                                                .foregroundColor(textSecondary)
                                            if isMe {
                                                Text(message.isSeen ? "Seen" : "Sent")
                                                    .font(.system(size: 9, weight: .bold))
                                                    .foregroundColor(message.isSeen ? .green : textSecondary)
                                            }
                                        }
                                    }
                                    .id(message.id)
                                    
                                    if !isMe { Spacer() }
                                }
                            }
                        }
                        .padding(.horizontal, 16)
                        .padding(.top, 10)
                        .onAppear {
                            if let last = chatViewModel.activeMessages.last {
                                sReader.scrollTo(last.id, anchor: .bottom)
                            }
                        }
                    }
                }
                
                // Typing Input Row matching premium look
                HStack(spacing: 12) {
                    TextField("Write a dynamic response...", text: $chatViewModel.textInput)
                        .padding()
                        .background(backgroundDark)
                        .cornerRadius(10)
                        .foregroundColor(textPrimary)
                        .overlay(RoundedRectangle(cornerRadius: 10).stroke(Color.white.opacity(0.1), lineWidth: 1))
                    
                    Button(action: {
                        chatViewModel.sendMessage()
                    }) {
                        Image(systemName: "paperplane.fill")
                            .font(.title3)
                            .foregroundColor(backgroundDark)
                            .frame(width: 48, height: 48)
                            .background(primaryNeon)
                            .cornerRadius(10)
                    }
                }
                .padding()
                .background(surfaceDark)
            }
        }
        .navigationBarHidden(true)
        .onAppear {
            chatViewModel.markAsSeen()
        }
    }
    
    func messageDateStr(_ ts: Double) -> String {
        let formatter = DateFormatter()
        formatter.dateFormat = "HH:mm"
        return formatter.string(from: Date(timeIntervalSince1970: ts / 1000.0))
    }
}
